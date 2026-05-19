package com.aurxsiu.util.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun ClockView() {

    var time by remember {
        mutableStateOf(Calendar.getInstance())
    }

    // 每秒刷新
    LaunchedEffect(Unit) {
        while (true) {
            time = Calendar.getInstance()
            delay(1000)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {

        Canvas(modifier = Modifier.fillMaxSize()) {

            val radius = min(size.width, size.height) * 0.4f

            val center = Offset(size.width / 2, size.height / 2)

            // 表盘
            drawCircle(
                color = Color.Black,
                radius = radius,
                center = center,
                style = Stroke(width = 8f)
            )

            // 刻度
            for (i in 0 until 60) {

                val angle = Math.toRadians((i * 6 - 90).toDouble())

                val startRadius =
                    if (i % 5 == 0) radius - 40f
                    else radius - 20f

                val start = Offset(
                    center.x + cos(angle).toFloat() * startRadius,
                    center.y + sin(angle).toFloat() * startRadius
                )

                val end = Offset(
                    center.x + cos(angle).toFloat() * radius,
                    center.y + sin(angle).toFloat() * radius
                )

                drawLine(
                    color = Color.Black,
                    start = start,
                    end = end,
                    strokeWidth = if (i % 5 == 0) 6f else 2f
                )
            }

            val hour = time.get(Calendar.HOUR)
            val minute = time.get(Calendar.MINUTE)
            val second = time.get(Calendar.SECOND)

            // 时针
            drawHand(
                center = center,
                length = radius * 0.5f,
                angle = (hour + minute / 60f) * 30f,
                color = Color.Black,
                strokeWidth = 12f
            )

            // 分针
            drawHand(
                center = center,
                length = radius * 0.7f,
                angle = (minute + second / 60f) * 6f,
                color = Color.Blue,
                strokeWidth = 8f
            )

            // 秒针
            drawHand(
                center = center,
                length = radius * 0.9f,
                angle = second * 6f,
                color = Color.Red,
                strokeWidth = 4f
            )

            // 中心点
            drawCircle(
                color = Color.Black,
                radius = 12f,
                center = center
            )
        }
    }
}


private fun DrawScope.drawHand(
    center: Offset,
    length: Float,
    angle: Float,
    color: Color,
    strokeWidth: Float
) {

    val rad = Math.toRadians((angle - 90).toDouble())

    val end = Offset(
        center.x + cos(rad).toFloat() * length,
        center.y + sin(rad).toFloat() * length
    )

    drawLine(
        color = color,
        start = center,
        end = end,
        strokeWidth = strokeWidth
    )
}