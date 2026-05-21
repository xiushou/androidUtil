package com.aurxsiu.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.ActivityCompat.requestPermissions
import androidx.core.app.ComponentActivity
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat.startForegroundService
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

fun requestEnvironmentForegroundService(activity: Activity) {
    //必须申请通知权限后才能发送前台通知
    if (Build.VERSION.SDK_INT >= 33) {
        activity.requestPermissions(
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            1
        )
    }

    NotificationChannels.createChannels(activity)

    //发送前台通知来保活,需要一定的权限并注册服务
    val intent = Intent(activity, MyForegroundService::class.java)
    activity.startForegroundService(intent)
}