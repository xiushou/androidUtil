package com.aurxsiu.util.audio_transmitor

import android.util.DisplayMetrics
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimatedPlayerHost() {
    val scope = rememberCoroutineScope()
    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded,
        skipHiddenState = true
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

    // 播放状态
    var isPlaying by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("Song Title") }
    var artist by remember { mutableStateOf("Artist Name") }

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 72.dp,
        sheetDragHandle = {},
        sheetContent = {
            // 获取进度 fraction：0 -> PartiallyExpanded, 1 -> Expanded
//            val fraction = sheetState.progress.fraction.coerceIn(0f, 1f)
//            var fraction: Float = 0.0F
//            LaunchedEffect(sheetState) {
//                // 安全访问sheetState的偏移量
//                fraction = sheetState.requireOffset()
//                // 处理偏移量逻辑
//            }

            // 用来保存 offset 和最大 offset 的比例（0f ~ 1f）
            var fraction by remember { mutableFloatStateOf(1f) }

            val maxOffset = LocalConfiguration.current.screenHeightDp
            val density = LocalDensity.current.density


            // 监听 bottomSheet 偏移量
            LaunchedEffect(scaffoldState.bottomSheetState) {
                snapshotFlow { scaffoldState.bottomSheetState.requireOffset() }
                    .collect { offset ->
                        fraction = (offset / (maxOffset*density+0.5f)).coerceIn(0f, 1f)
                        println("$fraction $maxOffset $offset")
                    }
            }


            Column(
                Modifier
                    .fillMaxWidth()
            ) {
                // 迷你栏随 fraction 逐渐消失
                MiniPlayerBar(
                    title = title,
                    artist = artist,
                    isPlaying = isPlaying,
                    onPlayPause = { isPlaying = !isPlaying },
                    onTapBar = {
                        scope.launch {
                            if (sheetState.currentValue == SheetValue.PartiallyExpanded) {
                                sheetState.expand()
                            } else {
                                sheetState.partialExpand()
                            }
                        }
                    },
                    alpha = 1f - fraction // 透明度控制
                )

                // 全屏播放器随 fraction 逐渐显现
                FullPlayer(
                    title = title,
                    artist = artist,
                    isPlaying = isPlaying,
                    onPlayPause = { isPlaying = !isPlaying },
                    onCollapse = {
                        scope.launch { sheetState.partialExpand() }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 300.dp)
                        .padding(16.dp)
//                        .graphicsLayer { alpha = sheetState.requireOffset() } // 透明度控制
                )
            }
        }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text("主界面内容")
        }
    }
}

@Composable
fun MiniPlayerBar(
    title: String,
    artist: String,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onTapBar: () -> Unit,
    alpha: Float = 1f
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(Color.White.copy(alpha = alpha))
            .clickable { onTapBar() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(Color.LightGray.copy(alpha = alpha))
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color.Black.copy(alpha = alpha))
            Text(artist, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color.Black.copy(alpha = alpha))
        }
        IconButton(onClick = onPlayPause) {
            Icon(
                if (isPlaying) Icons.Filled.Lock else Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = Color.Black.copy(alpha = alpha)
            )
        }
    }
}
