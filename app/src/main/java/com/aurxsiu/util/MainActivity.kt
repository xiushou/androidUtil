package com.aurxsiu.util

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navigatorModel = viewModel<navigator_model>()
            main_activity(
                selectedDestination = navigatorModel.selectedDestination,
                changeDestination = { it ->
                    navigatorModel.changeDestination(it)
                }
            )

        }

        //必须申请通知权限后才能发送前台通知
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                1
            )
        }

        NotificationChannels.createChannels(this)

        //发送前台通知来保活,需要一定的权限并注册服务
        val intent = Intent(this, MyForegroundService::class.java)
        startForegroundService(intent)

        //申请权限用于连接WIFI
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1)
        }


    }
}

