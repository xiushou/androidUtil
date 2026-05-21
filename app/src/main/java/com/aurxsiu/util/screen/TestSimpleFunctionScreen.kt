package com.aurxsiu.util.screen


import android.app.NotificationManager
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiNetworkSpecifier
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import com.aurxsiu.util.NotificationChannels.NORMAL_CHANNEL_ID
import com.aurxsiu.util.R
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

//把测试函数放到Button里
@Composable
fun TestSimpleFunctionScreen(modifier: Modifier = Modifier) {
    var context = LocalContext.current
    var qrText by remember { mutableStateOf("Hello QR") }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(onClick = {
            //compose函数只能在compose渲染阶段调用,不能在回调函数中使用,所以必须先在外围获取context后传入
//            test_function(context,"hello")
//            test_notification(context)
            test_wifi_connect(context,"3-433","12345678")
            qrText = "WIFI:T:WPA;S:MyWifi;P:12345678;;"
        }) { Text(text = "test button") }
    }

    QRCodeView(qrText)

}

//显示QR的图片
@Composable
fun QRCodeView(content: String) {
    val context = LocalContext.current

    val bitmap = remember(content) {
        generateQRCode(content)
    }

    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = "QR Code",
        modifier = Modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        val success = saveBitmapToGallery(
                            context,
                            bitmap,
                            "qrcode_${System.currentTimeMillis()}"
                        )

                        Toast.makeText(
                            context,
                            if (success) "已保存到相册" else "保存失败",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
    )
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
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        ?: return false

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

//生成二维码的Bitmap
fun generateQRCode(content: String, size: Int = 500): Bitmap {
    val writer = QRCodeWriter()
    val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size)

    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)

    for (x in 0 until size) {
        for (y in 0 until size) {
            bitmap.setPixel(
                x,
                y,
                if (bitMatrix[x, y]) Color.BLACK
                else Color.WHITE
            )
        }
    }
    return bitmap
}

//尝试连接指定wifi
fun test_wifi_connect(context: Context,ssid: String, password: String){
    val specifier = WifiNetworkSpecifier.Builder()
        .setSsid(ssid)
        .setWpa2Passphrase(password) // 如果是 WPA3 用 setWpa3Passphrase
        .build()

    val request = NetworkRequest.Builder()
        .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        .setNetworkSpecifier(specifier)
        .build()

    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    cm.requestNetwork(request, object : ConnectivityManager.NetworkCallback() {

        override fun onAvailable(network: Network) {
            super.onAvailable(network)

            // 让当前 App 使用这个 WiFi
            cm.bindProcessToNetwork(network)

            Log.d("AURXSIU_WiFi", "连接成功")

            test_function(context,"success!")
        }

        override fun onUnavailable() {
            super.onUnavailable()
            Log.e("AURXSIU_WiFi", "连接失败")
            test_function(context,"fail!")
        }
    })
}


//最简单的测试函数->发送一个提示
fun test_function(context: Context,content: String) {
    Toast.makeText(context, content, Toast.LENGTH_SHORT).show()
}

//需求无法实现,安卓对界面的控制太严了,突破不了,无法实现通知能够完全展示内容
fun test_notification(context: Context) {
    val notification = NotificationCompat.Builder(context, NORMAL_CHANNEL_ID)
        //显示56个中文字符
        .setContentTitle("程岩猛得睁开眼，熟悉的屏幕不见了，办公桌不见了，贴满纸条的墙壁也不见了，取而代之的是一片怪异的景色——低矮的砖石房屋，人头涌动的圆形广场，以及广场中央架设起来的门型绞架。他坐在广场对面的高台上，屁股下不是柔软的旋转椅，而是冰冷坚硬的铁椅子。周围还端坐着一圈人，目不转睛地注视着他，其中几个打扮得像鬼佬中世纪贵妇模样的女人正掩嘴偷笑。")
        //显示58个中文字符
        .setContentText("朝阳平平淡淡活了二十多年，却被突如其来的 “觉醒”扰乱了人生——他觉醒成为了传说中靠愿力为生的恶魔。坏消息是，这世界上已难寻愿力的存在。 好消息是，他在即将饿死前打开了一条前往异世界的通道，而且愿力丰富。 坏消息是，大部分愿力都有主。好消息是，没人比他更懂许愿。朝阳最开始只是为了活下去而回应祈愿，但随着做大做强，他把这事变成了产业。 而众多愿望都能得以实现的地方，便是【乐园】。")
        .setSmallIcon(R.mipmap.ic_launcher)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        //BigTextStyle不靠谱,在第二次查看的时候自动折叠
        .setStyle(
            NotificationCompat.BigTextStyle()
                //一般363个中文字符就截断了,共13行,以后也许可以通过计算这个来判断是否会截断或者折叠
                .bigText("这是一段用于测试通知折叠效果的长文本内容。它没有包含任何特殊符号或代码，可以直接放入通知内容中进行显示测试。通知在不同系统版本和不同设备厂商的界面中通常会根据文本")
        )
        //防止多个消息合并在一起,需要设置不同的组
        .setGroup("111")
        .build()

    val manager = context.getSystemService(NotificationManager::class.java)

    manager.notify(2, notification)
}