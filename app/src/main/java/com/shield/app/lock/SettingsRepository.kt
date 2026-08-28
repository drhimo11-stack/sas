package com.shield.app.lock

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore("shield_settings")

data class ShieldSettings(
    val pornBlocking: Boolean = true,
    val youtubeShorts: Boolean = true,
    val instagramReels: Boolean = true,
    val adminScreenProtection: Boolean = true
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val porn = booleanPreferencesKey("porn_blocking")
        val shorts = booleanPreferencesKey("youtube_shorts")
        val reels = booleanPreferencesKey("instagram_reels")
        val admin = booleanPreferencesKey("admin_screen_protection")
    }

    val settings: Flow<ShieldSettings> = context.settingsDataStore.data.map { p ->
        ShieldSettings(
            pornBlocking = p[Keys.porn] ?: true,
            youtubeShorts = p[Keys.shorts] ?: true,
            instagramReels = p[Keys.reels] ?: true,
            adminScreenProtection = p[Keys.admin] ?: true
        )
    }

    suspend fun setPornBlocking(value: Boolean) = context.settingsDataStore.edit { it[Keys.porn] = value }
    suspend fun setYoutubeShorts(value: Boolean) = context.settingsDataStore.edit { it[Keys.shorts] = value }
    suspend fun setInstagramReels(value: Boolean) = context.settingsDataStore.edit { it[Keys.reels] = value }
    suspend fun setAdminProtection(value: Boolean) = context.settingsDataStore.edit { it[Keys.admin] = value }
}
