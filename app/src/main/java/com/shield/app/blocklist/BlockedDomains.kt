package com.shield.app.blocklist

import android.content.Context
import com.shield.app.R
import java.io.File

class BlockedDomains private constructor(private val domains: Set<String>) {
    fun isBlocked(host: String): Boolean {
        val normalized = host.lowercase().trim('.').removePrefix("www.")
        if (normalized.isEmpty()) return false
        var current = normalized
        while (true) {
            if (domains.contains(current)) return true
            val dot = current.indexOf('.')
            if (dot < 0) return false
            current = current.substring(dot + 1)
        }
    }

    fun size(): Int = domains.size

    companion object {
        @Volatile private var instance: BlockedDomains? = null

        fun get(context: Context): BlockedDomains =
            instance ?: synchronized(this) {
                instance ?: load(context.applicationContext).also { instance = it }
            }

        private fun load(context: Context): BlockedDomains {
            val set = HashSet<String>()
            context.resources.openRawResource(R.raw.blocked_domains).bufferedReader().useLines { lines ->
                lines.map { it.trim().lowercase() }
                    .filter { it.isNotEmpty() && !it.startsWith("#") }
                    .forEach { set.add(it.removePrefix(".").removePrefix("www.")) }
            }
            val extra = File(context.filesDir, "extra_domains.txt")
            if (extra.exists()) {
                extra.bufferedReader().useLines { lines ->
                    lines.map { it.trim().lowercase() }
                        .filter { it.isNotEmpty() && !it.startsWith("#") }
                        .forEach { set.add(it.removePrefix(".").removePrefix("www.")) }
                }
            }
            return BlockedDomains(set)
        }

        fun reload(context: Context) {
            synchronized(this) { instance = load(context.applicationContext) }
        }
    }
}
