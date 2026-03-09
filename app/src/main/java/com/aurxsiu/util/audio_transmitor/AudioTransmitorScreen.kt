package com.aurxsiu.util.audio_transmitor

import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
@Preview
fun AudioTransmitorScreen_starter() {
    AudioTranmitorScreen()
}

@Composable
fun AudioTranmitorScreen() {
    Box(modifier = Modifier.fillMaxSize().background(Color(176,194,210))) {
        UsableList(
            listOf(UsableDeviceInfo("127.0.0.1", "home"), UsableDeviceInfo("189.0.9.1", "aurxsiu")),
            modifier = Modifier.align(
                Alignment.Center
            )
        )
    }
}


@Composable
fun UsableList(
    content: List<UsableDeviceInfo>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(10.dp, 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        for (info in content) {
            UsableDeviceInfoItem(info)
        }
    }
}

@Composable
fun UsableDeviceInfoItem(
    content: UsableDeviceInfo
) {
    Surface(
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(20),
//        color = Color(100, 180, 246),
        color = Color(174,216,255),
    ) {
        Box(
            modifier = Modifier
                .size(300.dp, 80.dp)
                .clip(RoundedCornerShape(20))
                .clickable(
                    onClick = {

                    },
                    interactionSource = remember { MutableInteractionSource() })
        ) {
            Text(
                text = content.nick,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                fontSize = 30.sp
            )
            Text(
                text = content.ip,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
                fontSize = 10.sp
            )
        }
    }

}




