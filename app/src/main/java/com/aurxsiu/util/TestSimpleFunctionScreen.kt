package com.aurxsiu.util


import android.R.attr.password
import android.app.NotificationManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiNetworkSpecifier
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import com.aurxsiu.util.NotificationChannels.NORMAL_CHANNEL_ID

//把测试函数放到Button里
@Composable
fun TestSimpleFunctionScreen(modifier: Modifier = Modifier) {
    var context = LocalContext.current
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(onClick = {
            //compose函数只能在compose渲染阶段调用,不能在回调函数中使用,所以必须先在外围获取context后传入
//            test_function(context,"hello")
//            test_notification(context)
            test_wifi_connect(context,"3-433","12345678")
        }) { Text(text = "test button") }
    }
}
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