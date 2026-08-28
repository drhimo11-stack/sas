package com.shield.app.blocklist

import java.net.URI

object UrlExtractor {
    private val fullUrl = Regex("^https?://[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}.*$", RegexOption.IGNORE_CASE)
    private val wwwUrl = Regex("^www\\.[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}.*$", RegexOption.IGNORE_CASE)
    private val bareDomain = Regex("^[a-zA-Z0-9-]+(?:\\.[a-zA-Z0-9-]+)+\\.[a-zA-Z]{2,}$", RegexOption.IGNORE_CASE)

    fun extractDomain(text: CharSequence?): String? {
        val raw = text?.toString()?.trim()?.trimEnd('.', '/', ' ')
            ?: return null
        if (raw.isEmpty() || raw.startsWith("chrome://", true) ||
            raw.startsWith("about:", true) || raw.startsWith("moz-extension:", true) ||
            raw.startsWith("edge://", true)) return null
        if (!(fullUrl.matches(raw) || wwwUrl.matches(raw) || bareDomain.matches(raw))) return null

        val normalized = if (raw.startsWith("www.", true)) "https://$raw" else
            if (raw.startsWith("http", true)) raw else "https://$raw"
        return try {
            URI(normalized).host?.lowercase()?.removePrefix("www.")?.trim('.')
        } catch (_: Exception) {
            null
        }
    }

    fun looksLikeUrl(text: CharSequence?): Boolean {
        val s = text?.toString()?.trim() ?: return false
        return fullUrl.matches(s) || wwwUrl.matches(s) || bareDomain.matches(s)
    }
}
