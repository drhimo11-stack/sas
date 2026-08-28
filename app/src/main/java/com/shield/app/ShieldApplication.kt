package com.shield.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.shield.app.stats.StatsDatabase
import com.shield.app.stats.StatsRepository

class ShieldApplication : Application() {
    val database: StatsDatabase by lazy { StatsDatabase.get(this) }
    val statsRepository: StatsRepository by lazy { StatsRepository(database.blockedAttemptDao()) }

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                BLOCK_CHANNEL,
                getString(R.string.block_notification_channel),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.block_notification_channel_description)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        const val BLOCK_CHANNEL = "shield_blocks"
    }
}
