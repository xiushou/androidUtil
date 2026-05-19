package com.aurxsiu.util.screen

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay


@Composable
fun MusicPlayerScreen(
) {

    val activity = LocalContext.current

    var mediaPlayer by remember {
        mutableStateOf<MediaPlayer?>(null)
    }

    var isPlaying by remember {
        mutableStateOf(false)
    }

    var currentPosition by remember {
        mutableStateOf(0f)
    }

    var duration by remember {
        mutableStateOf(1f)
    }

    var songName by remember {
        mutableStateOf("未选择音乐")
    }

    var selectedUri by remember {
        mutableStateOf<Uri?>(null)
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->

        if (uri != null) {

            selectedUri = uri

            activity.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )

            mediaPlayer?.release()

            mediaPlayer = MediaPlayer().apply {

                setDataSource(activity, uri)

                prepare()

                duration = this.duration.toFloat()

                songName =
                    uri.lastPathSegment ?: "未知歌曲"
            }

            isPlaying = false
            currentPosition = 0f
        }
    }

    LaunchedEffect(isPlaying, mediaPlayer) {

        while (isPlaying && mediaPlayer != null) {

            currentPosition =
                mediaPlayer!!.currentPosition.toFloat()

            delay(500)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF1E1E2E),
                        Color(0xFF11111B)
                    )
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = songName,
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(40.dp))

            Slider(
                value = currentPosition,
                onValueChange = {
                    currentPosition = it
                },
                onValueChangeFinished = {
                    mediaPlayer?.seekTo(currentPosition.toInt())
                },
                valueRange = 0f..duration,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = formatTime(currentPosition.toInt()),
                    color = Color.LightGray
                )

                Text(
                    text = formatTime(duration.toInt()),
                    color = Color.LightGray
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                FloatingActionButton(
                    onClick = {

                        launcher.launch(
                            arrayOf("audio/*")
                        )
                    }
                ) {

                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = null
                    )
                }

                FloatingActionButton(
                    onClick = {

                        mediaPlayer?.let {

                            if (isPlaying) {
                                it.pause()
                            } else {
                                it.start()
                            }

                            isPlaying = !isPlaying
                        }
                    }
                ) {

                    Icon(
                        imageVector =
                            if (isPlaying)
                                Icons.Default.Pause
                            else
                                Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                }
            }
        }
    }
}

fun formatTime(ms: Int): String {

    val totalSeconds = ms / 1000

    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60

    return "%02d:%02d".format(
        minutes,
        seconds
    )
}