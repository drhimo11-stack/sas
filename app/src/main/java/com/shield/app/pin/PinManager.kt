package com.shield.app.pin

import android.content.Context
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class PinManager(private val context: Context) {
    private val prefs = context.getSharedPreferences("shield_pin", Context.MODE_PRIVATE)
    private val random = SecureRandom()

    fun isSet(): Boolean = prefs.contains("hash") && prefs.contains("salt")

    fun setPin(pin: String): Boolean {
        if (!pin.matches(Regex("\\d{4,8}"))) return false
        val salt = ByteArray(16).also(random::nextBytes)
        val hash = hash(pin, salt)
        prefs.edit()
            .putString("salt", salt.toHex())
            .putString("hash", hash.toHex())
            .putInt("wrong_attempts", 0)
            .putLong("backoff_until", 0L)
            .apply()
        return true
    }

    fun verify(pin: String): Boolean {
        val now = System.currentTimeMillis()
        val until = prefs.getLong("backoff_until", 0L)
        if (now < until) return false
        val salt = prefs.getString("salt", null)?.hexToBytes() ?: return false
        val expected = prefs.getString("hash", null)?.hexToBytes() ?: return false
        val actual = hash(pin, salt)
        val ok = MessageDigest.isEqual(expected, actual)
        if (ok) {
            prefs.edit().putInt("wrong_attempts", 0).putLong("backoff_until", 0L).apply()
            return true
        }
        val attempts = prefs.getInt("wrong_attempts", 0) + 1
        val exponent = (attempts - 5).coerceAtLeast(0).coerceAtMost(6)
        val minutes = if (attempts < 5) 0 else listOf(1, 2, 4, 8, 15, 30, 60)[exponent]
        prefs.edit()
            .putInt("wrong_attempts", attempts)
            .putLong("backoff_until", now + minutes * 60_000L)
            .apply()
        return false
    }

    fun remainingBackoffMillis(): Long =
        (prefs.getLong("backoff_until", 0L) - System.currentTimeMillis()).coerceAtLeast(0L)

    private fun hash(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, 100_000, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
    private fun String.hexToBytes(): ByteArray =
        chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
