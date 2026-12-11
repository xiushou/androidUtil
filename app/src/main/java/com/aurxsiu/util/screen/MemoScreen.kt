package com.aurxsiu.util.screen

import android.app.Application
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aurxsiu.util.webdav.MemoPhase
import com.aurxsiu.util.webdav.MemoSync
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 编辑态下,停止输入多久后自动保存并退出。 */
private const val IDLE_TIMEOUT_MS = 60_000L

class MemoViewModel(application: Application) : AndroidViewModel(application) {

    var phase by mutableStateOf(MemoPhase.Display)
        private set

    /** 编辑态下是用户正在编辑的文本;展示态下是网盘同步来的内容。 */
    var text by mutableStateOf("")
        private set

    /** 非空表示:编辑过程中远端与原文本不同(另一台设备改过)。 */
    var conflictRemote by mutableStateOf<String?>(null)
        private set

    var message by mutableStateOf("初始化中...")
        private set

    var busy by mutableStateOf(false)
        private set

    private var idleJob: Job? = null

    // 进入编辑时的原文本,用于判断是否有改动(决定退出时是否上传)
    private var baseAtEditStart = ""

    init {
        refresh()

        viewModelScope.launch {
            MemoSync.phase.collect { p ->
                phase = p
                if (p == MemoPhase.Display) {
                    idleJob?.cancel()
                    text = MemoSync.displayContent.value
                }
            }
        }
        viewModelScope.launch {
            MemoSync.displayContent.collect { dc ->
                if (phase == MemoPhase.Display) text = dc
            }
        }
        viewModelScope.launch {
            MemoSync.conflictRemote.collect { conflictRemote = it }
        }
    }

    /** 展示态下拉取一次最新内容。 */
    fun refresh() {
        viewModelScope.launch {
            try {
                MemoSync.pull(getApplication())
                message = "已读取备忘录"
            } catch (e: Exception) {
                message = "读取失败:${e.message}"
            }
        }
    }

    /** 点击内容区域 → 进入编辑态。 */
    fun startEditing() {
        if (phase == MemoPhase.Editing) return
        viewModelScope.launch {
            MemoSync.enterEditing()
            baseAtEditStart = MemoSync.displayContent.value
            text = baseAtEditStart
            message = "编辑中:停止输入 1 分钟后自动保存并退出"
            scheduleIdleExit()
        }
    }

    /** 编辑态下每次文本变化都重置空闲计时。 */
    fun onTextChange(newText: String) {
        if (phase != MemoPhase.Editing) return
        text = newText
        message = "编辑中:停止输入 1 分钟后自动保存并退出"
        scheduleIdleExit()
    }

    /** 手动点“保存并退出”。 */
    fun saveAndExit() = finishEditing()

    /** 冲突时:放弃本地修改,改用其它设备写入的云端版本。 */
    fun useRemoteVersion() {
        val remote = conflictRemote ?: return
        text = remote
        baseAtEditStart = remote
        viewModelScope.launch { MemoSync.adoptRemoteVersion(getApplication()) }
        message = "已载入其它设备的版本"
    }

    /** 冲突时:保留本地修改继续编辑,不再对该远端内容重复提示。 */
    fun keepLocalEdits() {
        viewModelScope.launch { MemoSync.clearConflict(setBaseToRemote = true) }
        message = "保留本地修改继续编辑"
    }

    private fun scheduleIdleExit() {
        idleJob?.cancel()
        idleJob = viewModelScope.launch {
            delay(IDLE_TIMEOUT_MS)
            finishEditing()
        }
    }

    /** 退出编辑:有改动则上传,随后切回展示态。 */
    private fun finishEditing() {
        if (phase != MemoPhase.Editing || busy) return
        idleJob?.cancel()
        val snapshot = text
        val upload = snapshot != baseAtEditStart
        busy = true
        viewModelScope.launch {
            try {
                MemoSync.exitEditing(getApplication(), snapshot, upload)
                message = if (upload) "已自动保存并退出编辑" else "已退出编辑(无改动,未上传)"
            } catch (e: Exception) {
                message = "保存失败:${e.message}"
                // 保持编辑态,下一次输入后再计时重试
            } finally {
                busy = false
            }
        }
    }

    override fun onCleared() {
        idleJob?.cancel()
        if (phase == MemoPhase.Editing) {
            MemoSync.exitEditingAsync(getApplication(), text, text != baseAtEditStart)
        }
        super.onCleared()
    }
}

@Composable
fun MemoScreen_starter() {
    val model = viewModel<MemoViewModel>()
    MemoScreen(
        phase = model.phase,
        text = model.text,
        conflictRemote = model.conflictRemote,
        message = model.message,
        busy = model.busy,
        onStartEditing = model::startEditing,
        onTextChange = model::onTextChange,
        onSaveAndExit = model::saveAndExit,
        onUseRemote = model::useRemoteVersion,
        onKeepLocal = model::keepLocalEdits,
        onRefresh = model::refresh
    )
}

@Composable
fun MemoScreen(
    phase: MemoPhase,
    text: String,
    conflictRemote: String?,
    message: String,
    busy: Boolean,
    onStartEditing: () -> Unit,
    onTextChange: (String) -> Unit,
    onSaveAndExit: () -> Unit,
    onUseRemote: () -> Unit,
    onKeepLocal: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val editing = phase == MemoPhase.Editing

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 状态指示,便于验证
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (editing) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                }
            )
        ) {
            Text(
                text = "当前状态:" + if (editing) "编辑中" else "展示",
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.titleMedium
            )
        }

        Text(
            text = message,
            color = if (message.startsWith("读取失败") || message.startsWith("保存失败")) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            style = MaterialTheme.typography.bodySmall
        )

        if (conflictRemote != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "另一台设备修改了备忘录,你本地的修改尚未上传。",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onUseRemote) { Text("使用云端版本") }
                        TextButton(onClick = onKeepLocal) { Text("保留我的修改") }
                    }
                }
            }
        }

        if (busy) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        if (editing) {
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = { Text("备忘录内容(编辑中)") }
            )
            Button(onClick = onSaveAndExit, enabled = !busy) {
                Text("保存并退出")
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable(onClick = onStartEditing)
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                if (text.isBlank()) {
                    Text(
                        text = "点击此处编辑备忘录",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(text = text)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onRefresh, enabled = !busy) { Text("刷新") }
                Text("点击内容区域进入编辑")
            }
        }
    }
}
