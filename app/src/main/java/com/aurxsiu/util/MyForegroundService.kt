package com.aurxsiu.util

import android.Manifest
import android.app.Activity
import android.app.Notification
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.aurxsiu.util.NotificationChannels.SERVICE_CHANNEL_ID
import com.aurxsiu.util.webdav.MemoSync
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class MyForegroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickJob: Job? = null
    private var memoJob: Job? = null
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service started")

        // 必须先在 5 秒内调用 startForeground,之后才能用同一 id 更新通知
        startForeground(NOTIFICATION_ID, buildNotification())

        // 重复 start 时不要叠加刷新循环
        if (tickJob?.isActive != true) {
            tickJob = serviceScope.launch {
                while (isActive) {
                    updateNotification()
                    delay(REFRESH_INTERVAL_MS)
                }
            }
        }

        // 备忘录小组件每分钟从网盘同步一次
        if (memoJob?.isActive != true) {
            memoJob = serviceScope.launch {
                while (isActive) {
                    MemoSync.pullQuietly(this@MyForegroundService)
                    delay(MEMO_SYNC_INTERVAL_MS)
                }
            }
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        tickJob?.cancel()
        memoJob?.cancel()
        serviceScope.cancel()
        Log.d(TAG, "Service destroyed")
        super.onDestroy()
    }

    private fun buildNotification(): Notification {
        val time = LocalTime.now().format(timeFormatter)
        return NotificationCompat.Builder(this, SERVICE_CHANNEL_ID)
            .setContentTitle("Aurxiu Foreground Service")
            .setContentText("保活生效中 · $time")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setShowWhen(false)
            .setOnlyAlertOnce(true)
            .build()
    }

    private fun updateNotification() {
        // Android 13+ 未授予通知权限时通知不展示,无需刷新
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        // 与 startForeground 使用同一 id,即可更新前台通知
        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, buildNotification())
    }

    //TODO: NOTIFICATION_ID 后续可以放在 Navigation.kt 中统一管理
    private companion object {
        const val TAG = "AURXSIU_前台通知"
        const val NOTIFICATION_ID = 1
        const val REFRESH_INTERVAL_MS = 1000L

        /** 备忘录同步间隔:每分钟一次。 */
        const val MEMO_SYNC_INTERVAL_MS = 60_000L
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