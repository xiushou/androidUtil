package com.aurxsiu.util.screen.WifiQR.screen

import android.Manifest
import android.app.Activity
import android.app.Activity.RESULT_OK
import android.content.Intent
import android.content.pm.PackageManager
import android.net.wifi.WifiNetworkSuggestion
import android.os.Bundle
import android.provider.Settings.ACTION_WIFI_ADD_NETWORKS
import android.provider.Settings.ADD_WIFI_RESULT_ADD_OR_UPDATE_FAILED
import android.provider.Settings.ADD_WIFI_RESULT_ALREADY_EXISTS
import android.provider.Settings.ADD_WIFI_RESULT_SUCCESS
import android.provider.Settings.EXTRA_WIFI_NETWORK_LIST
import android.provider.Settings.EXTRA_WIFI_NETWORK_RESULT_LIST
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.gson.Gson
import com.journeyapps.barcodescanner.CaptureActivity
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlin.jvm.java


//扫码并显示扫码结果
@Composable
fun QrScanPage() {

    var result by remember {
        mutableStateOf("未扫码")
    }

    val gson = Gson()
    val context = LocalContext.current

    val wifiSaveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val resultCode = it.resultCode
        val data = it.data

        if (resultCode == RESULT_OK) {

            // user agreed to save configurations: still need to check individual results
            if (data != null && data.hasExtra(EXTRA_WIFI_NETWORK_RESULT_LIST)) {
                for (code in data.getIntegerArrayListExtra(EXTRA_WIFI_NETWORK_RESULT_LIST)!!) {
                    when (code) {
                        ADD_WIFI_RESULT_SUCCESS -> {
                            Toast.makeText(
                                context, "success", Toast.LENGTH_SHORT
                            ).show()
                        }

                        ADD_WIFI_RESULT_ADD_OR_UPDATE_FAILED -> {
                            Toast.makeText(
                                context, "fail", Toast.LENGTH_SHORT
                            ).show()
                        }

                        ADD_WIFI_RESULT_ALREADY_EXISTS -> {
                            Toast.makeText(
                                context, "already exist", Toast.LENGTH_SHORT
                            ).show()
                        }

                        else -> {
                            Toast.makeText(
                                context, "unexpected code!", Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
        } else {
            // User refused to save configurations
            Toast.makeText(
                context, "you refuse", Toast.LENGTH_SHORT
            ).show()
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ScanContract()
    ) { scanResult ->

        if (scanResult.contents != null) {
            result = scanResult.contents

            val data: ConnectWifi = gson.fromJson<ConnectWifi>(
                result, ConnectWifi::class.java
            )

            val suggestions = ArrayList<WifiNetworkSuggestion>()

            suggestions.add(
                WifiNetworkSuggestion.Builder().setSsid(data.ssid).setWpa2Passphrase(data.password)
                    .build()
            )

            val bundle = Bundle()
            bundle.putParcelableArrayList(EXTRA_WIFI_NETWORK_LIST, suggestions)
            val intent = Intent(ACTION_WIFI_ADD_NETWORKS)
            intent.putExtras(bundle)

            wifiSaveLauncher.launch(intent)
        }
    }


    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(result)

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {

                val options = ScanOptions().apply {

                    setDesiredBarcodeFormats(
                        ScanOptions.QR_CODE
                    )

                    setPrompt("请扫描二维码")

                    setBeepEnabled(false)

                    setOrientationLocked(true)

                    setCaptureActivity(
                        CaptureActivity::class.java
                    )
                }


                launcher.launch(options)
            }) {
            Text("扫码")
        }
    }
}


data class ConnectWifi(
    val ssid: String, val password: String
)


fun requestEnvironmentWifi(activity: Activity) {
    //申请权限用于连接WIFI
    if (activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

        activity.requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1)
    }
}
