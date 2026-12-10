package com.aurxsiu.util.screen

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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aurxsiu.util.webdav.WebDavClient
import java.time.OffsetDateTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface WebDavState {
    data object Idle : WebDavState
    data object Loading : WebDavState
    data class Success(val message: String) : WebDavState
    data class Failure(val message: String) : WebDavState
}

class WebDavViewModel : ViewModel() {

    var state by mutableStateOf<WebDavState>(WebDavState.Idle)
        private set

    var content by mutableStateOf("")
        private set

    fun updateContent(newContent: String) {
        content = newContent
    }

    /** 读取 aurxsiu/test.json,目录或文件不存在时自动创建。 */
    fun load() {
        if (state == WebDavState.Loading) return
        if (!WebDavClient.isConfigured) {
            state = WebDavState.Failure(NOT_CONFIGURED)
            return
        }
        state = WebDavState.Loading
        viewModelScope.launch {
            state = try {
                val (text, created) = withContext(Dispatchers.IO) {
                    WebDavClient.ensureFolder()
                    val existing = WebDavClient.readFile()
                    if (existing != null) {
                        existing to false
                    } else {
                        val initial = defaultContent()
                        WebDavClient.writeFile(initial)
                        initial to true
                    }
                }
                content = text
                WebDavState.Success(
                    if (created) "文件不存在,已新建 ${WebDavClient.fileUrl}" else "已读取 ${WebDavClient.fileUrl}"
                )
            } catch (e: Exception) {
                WebDavState.Failure(e.message ?: e.toString())
            }
        }
    }

    /** 把输入框中的内容写回网盘。 */
    fun save() {
        if (state == WebDavState.Loading) return
        if (!WebDavClient.isConfigured) {
            state = WebDavState.Failure(NOT_CONFIGURED)
            return
        }
        state = WebDavState.Loading
        viewModelScope.launch {
            state = try {
                withContext(Dispatchers.IO) {
                    WebDavClient.ensureFolder()
                    WebDavClient.writeFile(content)
                }
                WebDavState.Success("已写入 ${WebDavClient.fileUrl}")
            } catch (e: Exception) {
                WebDavState.Failure(e.message ?: e.toString())
            }
        }
    }

    private fun defaultContent(): String = """
        {
          "message": "hello from aurxsiu-util",
          "createdAt": "${OffsetDateTime.now()}"
        }
    """.trimIndent()

    private companion object {
        const val NOT_CONFIGURED =
            "未配置 WebDAV,请在 local.properties 中添加 webdav.baseUrl / webdav.username / webdav.password"
    }
}

@Composable
fun WebDavScreen_starter() {
    val model = viewModel<WebDavViewModel>()

    LaunchedEffect(Unit) {
        if (model.state == WebDavState.Idle) {
            model.load()
        }
    }

    WebDavScreen(
        state = model.state,
        content = model.content,
        onContentChange = model::updateContent,
        onReload = model::load,
        onSave = model::save
    )
}

@Composable
fun WebDavScreen(
    state: WebDavState,
    content: String,
    onContentChange: (String) -> Unit,
    onReload: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val busy = state == WebDavState.Loading

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "文件: ${WebDavClient.fileUrl}",
            style = MaterialTheme.typography.bodySmall
        )

        Text(
            text = stateMessage(state),
            color = if (state is WebDavState.Failure) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onReload, enabled = !busy) {
                Text("读取/初始化")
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
            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            label = { Text("内容") }
        )
    }
}

private fun stateMessage(state: WebDavState): String = when (state) {
    WebDavState.Idle -> "尚未读取"
    WebDavState.Loading -> "请求中..."
    is WebDavState.Success -> state.message
    is WebDavState.Failure -> state.message
}
