package com.shield.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.app.ActivityManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.app.NotificationCompat
import com.shield.app.R
import com.shield.app.ShieldApplication
import com.shield.app.blocklist.BlockedDomains
import com.shield.app.blocklist.UrlExtractor
import com.shield.app.lock.LockManager
import com.shield.app.lock.SettingsRepository
import com.shield.app.quote.DailyQuoteProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel
import java.util.concurrent.atomic.AtomicLong

class ShieldAccessibilityService : AccessibilityService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mainHandler = Handler(Looper.getMainLooper())
    private lateinit var domains: BlockedDomains
    private lateinit var lockManager: LockManager
    private lateinit var settingsRepository: SettingsRepository
    private val lastBlockedAt = AtomicLong(0L)
    @Volatile private var lastUrl: String? = null
    @Volatile private var settingsCache = com.shield.app.lock.ShieldSettings()

    override fun onServiceConnected() {
        super.onServiceConnected()
        domains = BlockedDomains.get(this)
        lockManager = LockManager(this)
        settingsRepository = SettingsRepository(this)
        getSharedPreferences("shield_state", MODE_PRIVATE)
            .edit().putBoolean("service_was_running", true).apply()

        scope.launch {
            settingsRepository.settings.collect { settingsCache = it }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName) return

        if (pkg == "com.android.settings") {
            handleSettings(event)
            return
        }
        if (pkg == "com.google.android.youtube" && settingsCache.youtubeShorts) {
            if (isShorts(event)) {
                goHome()
                return
            }
        }
        if (pkg == "com.instagram.android" && settingsCache.instagramReels) {
            if (isReels(event)) {
                goHome()
                return
            }
        }
        if (pkg !in BrowserPackageList.packages || !settingsCache.pornBlocking) return

        val relevant = event.eventType == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED ||
            event.eventType == AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED ||
            event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        if (!relevant) return

        scope.launch {
            val root = rootInActiveWindow ?: return@launch
            val candidate = findUrlCandidate(root)
            if (candidate == null && isIncognitoBrowser(root, pkg)) {
                mainHandler.post { goHome() }
                return@launch
            }
            val domain = UrlExtractor.extractDomain(candidate) ?: return@launch
            if (domain == lastUrl && System.currentTimeMillis() - lastBlockedAt.get() < 500) return@launch
            if (!domains.isBlocked(domain)) return@launch
            lastUrl = domain
            val now = System.currentTimeMillis()
            lastBlockedAt.set(now)
            scope.launch {
                (application as ShieldApplication).statsRepository.record(domain, now)
            }
            mainHandler.post { blockBrowser(pkg, domain) }
        }
    }

    private fun handleSettings(event: AccessibilityEvent) {
        val className = event.className?.toString().orEmpty()
        val locked = lockManager.isLocked()
        if (!locked || !settingsCache.adminScreenProtection) return
        val adminActivity = className.contains("DeviceAdmin", true) ||
            className.contains("device_admin", true) ||
            className.contains("deviceadmin", true)
        if (adminActivity) {
            goHome()
            return
        }
        val root = rootInActiveWindow ?: return
        if (containsDisableAction(root)) goHome()
    }

    private fun containsDisableAction(node: AccessibilityNodeInfo): Boolean {
        val text = node.text?.toString()?.trim().orEmpty()
        val desc = node.contentDescription?.toString()?.trim().orEmpty()
        val candidates = setOf("Disable", "Deactivate", "إيقاف", "تعطيل", "إلغاء التفعيل")
        if (node.isClickable && (text in candidates || desc in candidates)) return true
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let {
                val found = containsDisableAction(it)
                it.recycle()
                if (found) return true
            }
        }
        return false
    }

    private fun isShorts(event: AccessibilityEvent): Boolean {
        val cls = event.className?.toString().orEmpty()
        if (cls == "com.google.android.youtube.app.ShortsActivity" ||
            cls == "com.google.android.youtube.ReelsActivity" ||
            cls == "com.google.android.youtube.app.ShortsActivity") return true
        val root = rootInActiveWindow ?: return false
        return hasClickableText(root, setOf("Shorts", "Shorts"))
    }

    private fun isReels(event: AccessibilityEvent): Boolean {
        val cls = event.className?.toString().orEmpty()
        if (cls == "com.instagram.android.activity.ReelActivity" ||
            cls == "com.instagram.android.reels.ui.ReelActivity") return true
        val root = rootInActiveWindow ?: return false
        return hasClickableText(root, setOf("Reels", "الريلز"))
    }

    private fun hasClickableText(node: AccessibilityNodeInfo, texts: Set<String>): Boolean {
        if (node.isClickable && (node.text?.toString() in texts ||
                    node.contentDescription?.toString() in texts)) return true
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let {
                val found = hasClickableText(it, texts)
                it.recycle()
                if (found) return true
            }
        }
        return false
    }

    private fun findUrlCandidate(root: AccessibilityNodeInfo): String? {
        val edit = findFirstEditText(root)
        val text = edit?.text?.toString()
        if (UrlExtractor.looksLikeUrl(text)) return text
        val description = edit?.contentDescription?.toString()
        if (UrlExtractor.looksLikeUrl(description)) return description

        // Some Chrome builds expose the URL field as a non-EditText node.
        return findAnyUrlText(root)
    }

    private fun findFirstEditText(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.className == "android.widget.EditText") return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findFirstEditText(child)
            if (found != null) return found
            child.recycle()
        }
        return null
    }

    private fun isIncognitoBrowser(root: AccessibilityNodeInfo, pkg: String): Boolean {
        if (pkg != "com.android.chrome" && pkg != "com.chrome.beta" &&
            pkg != "com.chrome.dev" && pkg != "com.chrome.canary") return false
        return containsIncognitoDescription(root)
    }

    private fun containsIncognitoDescription(node: AccessibilityNodeInfo): Boolean {
        val value = node.contentDescription?.toString()?.lowercase().orEmpty()
        val text = node.text?.toString()?.lowercase().orEmpty()
        if (value.contains("incognito") || value.contains("private browsing") ||
            text.contains("incognito") || text.contains("التصفح المتخفي")) return true
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = containsIncognitoDescription(child)
            child.recycle()
            if (found) return true
        }
        return false
    }

    private fun findAnyUrlText(node: AccessibilityNodeInfo): String? {
        val text = node.text?.toString()
        if (UrlExtractor.looksLikeUrl(text)) return text
        val desc = node.contentDescription?.toString()
        if (UrlExtractor.looksLikeUrl(desc)) return desc
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findAnyUrlText(child)
            child.recycle()
            if (found != null) return found
        }
        return null
    }

    private fun blockBrowser(pkg: String, host: String) {
        goHome()
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        activityManager.killBackgroundProcesses(pkg)

        val quote = DailyQuoteProvider.next()
        val notification = NotificationCompat.Builder(this, ShieldApplication.BLOCK_CHANNEL)
            .setSmallIcon(R.drawable.ic_shield)
            .setContentTitle(getString(R.string.block_notification_title))
            .setContentText(quote)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()

        if (Build.VERSION.SDK_INT < 33 ||
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED) {
            (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .notify(host.hashCode(), notification)
        }
    }

    private fun goHome() {
        performGlobalAction(GLOBAL_ACTION_HOME)
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        getSharedPreferences("shield_state", MODE_PRIVATE)
            .edit().putBoolean("service_was_running", false).apply()
        scope.cancel()
        super.onDestroy()
    }
}
