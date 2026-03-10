package com.aurxsiu.util

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.aurxsiu.util.NotificationChannels.SERVICE_CHANNEL_ID

class MyForegroundService : Service() {

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("AURXSIU_前台通知", "Service started")

        val notification = NotificationCompat.Builder(this, SERVICE_CHANNEL_ID)
            .setContentTitle("Aurxiu Foreground Service")
            .setContentText("Running...")
            .setSmallIcon(R.mipmap.ic_launcher)
            .build()

        startForeground(1, notification)

        return START_STICKY
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}