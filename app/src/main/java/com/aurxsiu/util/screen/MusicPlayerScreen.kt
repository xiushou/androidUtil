package com.aurxsiu.util.screen

import androidx.compose.runtime.getValue
import android.app.Application
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MusicPlayerViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val context = application.applicationContext

    private val mediaPlayer = MediaPlayer()

    private val _songName =
        MutableStateFlow("未选择音乐")

    val songName =
        _songName.asStateFlow()

    private val _isPlaying =
        MutableStateFlow(false)

    val isPlaying =
        _isPlaying.asStateFlow()

    private val _duration =
        MutableStateFlow(1f)

    val duration =
        _duration.asStateFlow()

    private val _currentPosition =
        MutableStateFlow(0f)

    val currentPosition =
        _currentPosition.asStateFlow()

    var currentUri: Uri? = null
        private set

    fun loadMusic(uri: Uri) {

        context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )

        currentUri = uri

        mediaPlayer.reset()

        mediaPlayer.setDataSource(
            context,
            uri
        )

        mediaPlayer.prepare()

        _duration.value =
            mediaPlayer.duration.toFloat()

        _songName.value =
            uri.lastPathSegment ?: "未知歌曲"

        _currentPosition.value = 0f

        _isPlaying.value = false
    }

    fun playOrPause() {

        if (mediaPlayer.isPlaying) {

            mediaPlayer.pause()

            _isPlaying.value = false

        } else {

            mediaPlayer.start()

            _isPlaying.value = true
        }
    }

    fun seekTo(position: Float) {

        mediaPlayer.seekTo(position.toInt())

        _currentPosition.value = position
    }

    fun updateProgress() {

        if (mediaPlayer.isPlaying) {

            _currentPosition.value =
                mediaPlayer.currentPosition.toFloat()
        }
    }

    override fun onCleared() {
        super.onCleared()

        mediaPlayer.release()
    }
}

@Composable
fun MusicPlayerScreen(
    viewModel: MusicPlayerViewModel = viewModel()
) {

    val songName by
    viewModel.songName.collectAsState()

    val isPlaying by
    viewModel.isPlaying.collectAsState()

    val currentPosition by
    viewModel.currentPosition.collectAsState()

    val duration by
    viewModel.duration.collectAsState()

    val launcher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->

            uri ?: return@rememberLauncherForActivityResult

            viewModel.loadMusic(uri)
        }

    LaunchedEffect(isPlaying) {

        while (isPlaying) {

            viewModel.updateProgress()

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

            Spacer(
                modifier = Modifier.height(40.dp)
            )

            Slider(
                value = currentPosition,
                onValueChange = {
                    viewModel.seekTo(it)
                },
                valueRange = 0f..duration,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    text = formatTime(
                        currentPosition.toInt()
                    ),
                    color = Color.LightGray
                )

                Text(
                    text = formatTime(
                        duration.toInt()
                    ),
                    color = Color.LightGray
                )
            }

            Spacer(
                modifier = Modifier.height(30.dp)
            )

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(20.dp)
            ) {

                FloatingActionButton(
                    onClick = {

                        launcher.launch(
                            arrayOf("audio/*")
                        )
                    }
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.FolderOpen,
                        contentDescription = null
                    )
                }

                FloatingActionButton(
                    onClick = {

                        viewModel.playOrPause()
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