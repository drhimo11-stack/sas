package com.shield.app.lock

import android.content.Context
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class LockManager(private val context: Context) {
    private val prefs = context.getSharedPreferences("shield_lock", Context.MODE_PRIVATE)
    private val state = context.getSharedPreferences("shield_state", Context.MODE_PRIVATE)

    private fun ensureSalt(): ByteArray {
        val existing = prefs.getString("salt", null)
        if (existing != null) return existing.hexToBytes()
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        prefs.edit().putString("salt", salt.toHex()).apply()
        return salt
    }

    private fun key(): CharArray = ("Shield-" + context.packageName).toCharArray()

    private fun encrypt(value: Long): String {
        // Requested compatibility format: PBEWithMD5AndDES with an install salt.
        // The lock timestamp is not exposed in plaintext in SharedPreferences.
        val factory = SecretKeyFactory.getInstance("PBEWithMD5AndDES")
        val spec = PBEKeySpec(key(), ensureSalt(), 10_000)
        val secret = factory.generateSecret(spec)
        val cipher = javax.crypto.Cipher.getInstance("PBEWithMD5AndDES")
        cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, secret)
        return cipher.doFinal(value.toString().toByteArray(Charsets.UTF_8)).toHex()
    }

    private fun decrypt(value: String): Long? = try {
        val factory = SecretKeyFactory.getInstance("PBEWithMD5AndDES")
        val spec = PBEKeySpec(key(), ensureSalt(), 10_000)
        val secret = factory.generateSecret(spec)
        val cipher = javax.crypto.Cipher.getInstance("PBEWithMD5AndDES")
        cipher.init(javax.crypto.Cipher.DECRYPT_MODE, secret)
        cipher.doFinal(value.hexToBytes()).toString(Charsets.UTF_8).toLong()
    } catch (_: Exception) { null }

    fun activate(days: Int) {
        require(days in 1..365)
        val now = System.currentTimeMillis()
        val end = now + days * 24L * 60L * 60L * 1000L
        prefs.edit().putString("lock_end", encrypt(end)).putLong("last_wall", now).apply()
        state.edit().putBoolean("lock_active", true).apply()
    }

    @Synchronized fun isLocked(): Boolean {
        val encrypted = prefs.getString("lock_end", null) ?: return false
        var end = decrypt(encrypted) ?: return false
        val now = System.currentTimeMillis()
        val previous = prefs.getLong("last_wall", now)
        if (now < previous - 60_000L) {
            val jump = previous - now
            end += jump
            prefs.edit().putString("lock_end", encrypt(end)).apply()
        }
        val largest = maxOf(previous, now)
        prefs.edit().putLong("last_wall", largest).apply()
        val active = now < end
        state.edit().putBoolean("lock_active", active).apply()
        return active
    }

    fun remainingMillis(): Long {
        val encrypted = prefs.getString("lock_end", null) ?: return 0L
        val end = decrypt(encrypted) ?: return 0L
        return (end - System.currentTimeMillis()).coerceAtLeast(0L)
    }

    fun clearIfExpired() {
        if (!isLocked()) state.edit().putBoolean("lock_active", false).apply()
    }

    fun endTimestamp(): Long? =
        prefs.getString("lock_end", null)?.let(::decrypt)

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
    private fun String.hexToBytes(): ByteArray =
        chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
