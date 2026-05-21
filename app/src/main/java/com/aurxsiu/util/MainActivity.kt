package com.aurxsiu.util

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aurxsiu.util.screen.WifiQR.screen.requestEnvironmentWifi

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
                })

        }

        requestPermission()

    }


    fun requestPermission() {
        requestEnvironmentForegroundService(this)

        requestEnvironmentWifi(this)
    }
}



