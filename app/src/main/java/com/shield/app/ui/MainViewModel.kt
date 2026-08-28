package com.shield.app.ui

import android.app.Application
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shield.app.ShieldApplication
import com.shield.app.admin.ShieldDeviceAdminReceiver
import com.shield.app.lock.LockManager
import com.shield.app.lock.SettingsRepository
import com.shield.app.pin.PinManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val context = app.applicationContext
    private val pinManager = PinManager(context)
    private val lockManager = LockManager(context)
    private val settingsRepository = SettingsRepository(context)
    private val statsRepository = (app as ShieldApplication).statsRepository

    val settings = settingsRepository.settings.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), com.shield.app.lock.ShieldSettings()
    )
    val stats = statsRepository.stats().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000),
        com.shield.app.stats.StatsSnapshot(0, 0, 0, emptyList())
    )
    private val _pinVerified = MutableStateFlow(false)
    val pinVerified: StateFlow<Boolean> = _pinVerified

    private val _locked = MutableStateFlow(lockManager.isLocked())
    val locked: StateFlow<Boolean> = _locked
    private val _remaining = MutableStateFlow(lockManager.remainingMillis())
    val remaining: StateFlow<Long> = _remaining

    init {
        viewModelScope.launch {
            while (true) {
                _locked.value = lockManager.isLocked()
                _remaining.value = lockManager.remainingMillis()
                delay(1_000)
            }
        }
    }

    fun hasPin(): Boolean = pinManager.isSet()

    fun setPin(pin: String, confirm: String): Boolean {
        if (pin != confirm) return false
        return pinManager.setPin(pin)
    }

    fun verifyPin(pin: String): Boolean {
        val ok = pinManager.verify(pin)
        if (ok) _pinVerified.value = true
        return ok
    }

    fun backoffMillis(): Long = pinManager.remainingBackoffMillis()

    fun activateLock(days: Int): Boolean {
        if (days !in 1..365) return false
        lockManager.activate(days)
        _locked.value = true
        _remaining.value = lockManager.remainingMillis()
        return true
    }

    fun setPornBlocking(value: Boolean) {
        if (_locked.value) return
        viewModelScope.launch { settingsRepository.setPornBlocking(value) }
    }
    fun setShorts(value: Boolean) {
        if (_locked.value) return
        viewModelScope.launch { settingsRepository.setYoutubeShorts(value) }
    }
    fun setReels(value: Boolean) {
        if (_locked.value) return
        viewModelScope.launch { settingsRepository.setInstagramReels(value) }
    }
    fun setAdminProtection(value: Boolean) {
        if (_locked.value) return
        viewModelScope.launch { settingsRepository.setAdminProtection(value) }
    }

    fun isAccessibilityEnabled(): Boolean {
        val expected = ComponentName(context, com.shield.app.accessibility.ShieldAccessibilityService::class.java)
        val enabled = Settings.Secure.getString(
            context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.split(':').any { ComponentName.unflattenFromString(it) == expected }
    }

    fun isAdminEnabled(): Boolean {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        return dpm.isAdminActive(ComponentName(context, ShieldDeviceAdminReceiver::class.java))
    }

    fun protectionActive(): Boolean = settings.value.pornBlocking && isAccessibilityEnabled()

    fun blocklistSize(): Int =
        com.shield.app.blocklist.BlockedDomains.get(context).size()
}
