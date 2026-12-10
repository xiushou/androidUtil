package com.aurxsiu.util.screen

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aurxsiu.util.webdav.MemoRepository
import com.aurxsiu.util.widget.AurxsiuShowWidgetProvider
import com.aurxsiu.util.widget.MemoStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface MemoState {
    data object Idle : MemoState
    data object Loading : MemoState
    data class Loaded(val message: String) : MemoState
    data class Saved(val message: String) : MemoState
    data class Failure(val message: String) : MemoState
}

class MemoViewModel : ViewModel() {

    var state by mutableStateOf<MemoState>(MemoState.Idle)
        private set

    var content by mutableStateOf("")
        private set

    fun updateContent(newContent: String) {
        content = newContent
    }

    fun load(context: Context) {
        if (state == MemoState.Loading) return
        state = MemoState.Loading
        val appContext = context.applicationContext
        viewModelScope.launch {
            state = try {
                val text = withContext(Dispatchers.IO) { MemoRepository.loadOrCreate() }
                content = text
                MemoStore.save(appContext, text)
                AurxsiuShowWidgetProvider.renderAll(appContext)
                MemoState.Loaded("已从网盘读取备忘录")
            } catch (e: Exception) {
                MemoState.Failure(e.message ?: e.toString())
            }
        }
    }

    fun save(context: Context) {
        if (state == MemoState.Loading) return
        state = MemoState.Loading
        val appContext = context.applicationContext
        viewModelScope.launch {
            state = try {
                val text = content
                withContext(Dispatchers.IO) { MemoRepository.save(text) }
                MemoStore.save(appContext, text)
                AurxsiuShowWidgetProvider.renderAll(appContext)
                MemoState.Saved("已保存并同步到网盘")
            } catch (e: Exception) {
                MemoState.Failure(e.message ?: e.toString())
            }
        }
    }
}

@Composable
fun MemoScreen_starter() {
    val model = viewModel<MemoViewModel>()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (model.state == MemoState.Idle) {
            model.load(context)
        }
    }

    MemoScreen(
        state = model.state,
        content = model.content,
        onContentChange = model::updateContent,
        onReload = { model.load(context) },
        onSave = { model.save(context) }
    )
}

@Composable
fun MemoScreen(
    state: MemoState,
    content: String,
    onContentChange: (String) -> Unit,
    onReload: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val busy = state == MemoState.Loading

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "桌面小组件会每分钟自动拉取这里保存的内容",
            style = MaterialTheme.typography.bodySmall
        )

        Text(
            text = stateMessage(state),
            color = if (state is MemoState.Failure) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onReload, enabled = !busy) {
                Text("重新读取")
            }
            Button(onClick = onSave, enabled = !busy) {
                Text("保存")
            }
        }

        if (busy) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        OutlinedTextField(
            value = content,
            onValueChange = onContentChange,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            label = { Text("备忘录内容") }
        )
    }
}

private fun stateMessage(state: MemoState): String = when (state) {
    MemoState.Idle -> "尚未读取"
    MemoState.Loading -> "请求中..."
    is MemoState.Loaded -> state.message
    is MemoState.Saved -> state.message
    is MemoState.Failure -> state.message
}
