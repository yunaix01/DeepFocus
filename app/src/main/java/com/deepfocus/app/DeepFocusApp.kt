package com.deepfocus.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.google.android.gms.ads.MobileAds

class DeepFocusApp : Application() {
    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        MobileAds.initialize(this)
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_ID,
                    "DeepFocus Service",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Keeps DeepFocus running"
                },
                NotificationChannel(
                    "task_reminders",
                    "Task Reminders",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Daily task reminders"
                }
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            channels.forEach { manager.createNotificationChannel(it) }
        }
    }

    companion object {
        const val CHANNEL_ID = "deepfocus_channel"
    }
}