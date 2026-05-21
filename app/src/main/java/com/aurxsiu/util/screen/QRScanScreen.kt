package com.aurxsiu.util.screen

import androidx.activity.compose.rememberLauncherForActivityResult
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
import com.journeyapps.barcodescanner.CaptureActivity
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
//扫码并显示扫码结果
@Composable
fun QrScanPage() {

    var result by remember {
        mutableStateOf("未扫码")
    }

    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ScanContract()
    ) { scanResult ->

        if (scanResult.contents != null) {
            result = scanResult.contents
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
            }
        ) {
            Text("扫码")
        }
    }
}