package com.aurxsiu.util.screen.WifiQR.screen

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import androidx.core.graphics.set
import androidx.core.graphics.createBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.gson.Gson

class QRViewModel : ViewModel() {
    val account = mutableStateOf("wifi名称")
    val password = mutableStateOf("wifi密码")
}

@Composable
fun QRGeneratorPage() {

    val vm: QRViewModel = viewModel()
    val gson = Gson()
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TextField(
            value = vm.account.value, onValueChange = {
                vm.account.value = it
            }, singleLine = true
        )

        TextField(
            value = vm.password.value, onValueChange = {
                vm.password.value = it
            },
            //使只能1行
            singleLine = true
        )

        var qrContent by remember {
            mutableStateOf("")
        }
        Button(
            onClick = {

                qrContent = gson.toJson(
                    ConnectWifi(
                        ssid = vm.account.value, password = vm.password.value
                    )
                )
            }) {
            Text("生成二维码")
        }

        if (qrContent.isNotBlank()) {
            QRCodeView(qrContent)
        }

    }
}


//显示QR的图片
@Composable
fun QRCodeView(content: String) {
    val context = LocalContext.current

    val bitmap = remember(content) {
        generateQRCode(content)
    }
    //用于震动
    val haptic = LocalHapticFeedback.current

    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = "QR Code",
        modifier = Modifier.pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        val success = saveBitmapToGallery(
                            context, bitmap, "qrcode_${System.currentTimeMillis()}"
                        )

                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                        Toast.makeText(
                            context, if (success) "已保存到相册" else "保存失败", Toast.LENGTH_SHORT
                        ).show()
                    })
            })
}


//生成二维码的Bitmap
fun generateQRCode(content: String, size: Int = 500): Bitmap {
    val writer = QRCodeWriter()
    val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size)

    val bitmap = createBitmap(size, size, Bitmap.Config.RGB_565)

    for (x in 0 until size) {
        for (y in 0 until size) {
            bitmap[x, y] = if (bitMatrix[x, y]) Color.BLACK
            else Color.WHITE
        }
    }
    return bitmap
}


//将bitmap形式的二维码保存到相册中
fun saveBitmapToGallery(context: Context, bitmap: Bitmap, fileName: String): Boolean {
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "$fileName.png")
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
        put(MediaStore.Images.Media.IS_PENDING, 1)
    }

    val resolver = context.contentResolver
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false

    resolver.openOutputStream(uri).use { out ->
        if (out == null || !bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
            return false
        }
    }

    values.clear()
    values.put(MediaStore.Images.Media.IS_PENDING, 0)
    resolver.update(uri, values, null, null)

    return true
}