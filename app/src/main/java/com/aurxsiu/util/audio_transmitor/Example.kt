package com.aurxsiu.util.audio_transmitor

import androidx.compose.material.icons.filled.Lock


import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerHost() {
    val scope = rememberCoroutineScope()

    // 初始为部分展开（只露出迷你栏）
    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded,
        skipHiddenState = true
    )
    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = sheetState
    )

    // 你的播放状态（可来自 ViewModel）
    var isPlaying by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("Song Title") }
    var artist by remember { mutableStateOf("Artist Name") }

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 72.dp,             // 迷你栏高度
        sheetDragHandle = {},                // 可自定义/隐藏 drag handle
        sheetContent = {
            // *** 关键点：把“迷你栏”放在 sheetContent 顶部 ***
            Column(Modifier.fillMaxWidth()) {

                // 迷你播放器条（在折叠态唯一可见；展开态仍然作为顶部区域）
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
                    }
                )

                // 展开后的详细播放器（只有 Expanded 时才会完全显现）
                if (sheetState.currentValue == SheetValue.Expanded) {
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
//                            .heightIn(min = 300.dp) // 示例高度
                            .fillMaxHeight()
                            .padding(16.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        // 这里放你的主界面内容（列表、导航等）
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text("主界面内容（比如：歌单/专辑列表）")
        }
    }
}

@Composable
private fun MiniPlayerBar(
    title: String,
    artist: String,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onTapBar: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onTapBar() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 封面占位
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(Color.LightGray),
        )

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(artist, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        IconButton(onClick = onPlayPause) {
            Icon(
                if (isPlaying) Icons.Filled.Lock else Icons.Filled.PlayArrow,
                contentDescription = null
            )
        }
    }
}

@Composable
fun FullPlayer(
    title: String,
    artist: String,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        // 大封面占位
        Box(
            Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(Color.Gray)
        )
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(artist, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))

        // 进度条/控制区（简化示例）
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPlayPause) {
                Icon(
                    if (isPlaying) Icons.Filled.Lock else Icons.Filled.PlayArrow,
                    contentDescription = null
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(if (isPlaying) "Playing..." else "Paused")
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onCollapse) { Text("下滑返回") }
        }
    }
}
