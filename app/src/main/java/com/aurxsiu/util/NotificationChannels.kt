package com.aurxsiu.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationChannels {

    const val SERVICE_CHANNEL_ID = "service_channel"
    const val NORMAL_CHANNEL_ID = "normal_channel"

    fun createChannels(context: Context) {

        if (Build.VERSION.SDK_INT < 26) return

        val manager = context.getSystemService(NotificationManager::class.java)

        val serviceChannel = NotificationChannel(
            SERVICE_CHANNEL_ID,
            "Foreground Service",
            NotificationManager.IMPORTANCE_LOW
        )

        val normalChannel = NotificationChannel(
            NORMAL_CHANNEL_ID,
            "Normal Notifications",
            NotificationManager.IMPORTANCE_HIGH
        )

        manager.createNotificationChannel(serviceChannel)
        manager.createNotificationChannel(normalChannel)
    }
}