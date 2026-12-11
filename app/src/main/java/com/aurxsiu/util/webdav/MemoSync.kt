package com.aurxsiu.util.webdav

import android.content.Context
import android.util.Log
import com.aurxsiu.util.widget.AurxsiuShowWidgetProvider
import com.aurxsiu.util.widget.MemoStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

enum class MemoPhase { Display, Editing }

/**
 * 备忘录唯一读写入口 + 编辑状态机。
 *
 * 用一把 [Mutex] 同时保护「当前是编辑还是展示」以及网盘读写,因此并发安全只需判断状态:
 * - 展示态:后台拉取会更新展示内容、本地缓存与桌面小组件;
 * - 编辑态:后台拉取**只做比对**,不覆盖编辑器内容;若远端与原文本不同,置冲突提示;
 * - 退出编辑:上传最新内容并切回展示态。
 */
object MemoSync {

    private const val TAG = "AURXSIU_MemoSync"
    private val mutex = Mutex()

    // 仅在该对象的临界区内读写
    private var editing = false
    private var base = "" // 原文本:进入编辑时的展示内容 / 最近一次与网盘一致的版本

    private val _phase = MutableStateFlow(MemoPhase.Display)
    val phase: StateFlow<MemoPhase> = _phase.asStateFlow()

    private val _displayContent = MutableStateFlow("")
    val displayContent: StateFlow<String> = _displayContent.asStateFlow()

    private val _conflictRemote = MutableStateFlow<String?>(null)
    val conflictRemote: StateFlow<String?> = _conflictRemote.asStateFlow()

    // 供离开界面时做"尽力而为"的收尾,避免解锁进程级状态时被取消
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /**
     * 从网盘读取。
     * - 展示态:更新展示内容 / 缓存 / 小组件;
     * - 编辑态:不覆盖编辑器内容,仅在远端与原文本不同时记录冲突提示。
     */
    suspend fun pull(context: Context) {
        val app = context.applicationContext
        mutex.withLock {
            val remote = withContext(Dispatchers.IO) { MemoRepository.loadOrCreate() }
            if (editing) {
                if (remote != base) _conflictRemote.value = remote
            } else {
                _displayContent.value = remote
                base = remote
                _conflictRemote.value = null
                MemoStore.save(app, remote)
                AurxsiuShowWidgetProvider.renderAll(app)
            }
        }
    }

    /** 后台定时用:吞掉异常,一次网络失败不中断循环。 */
    suspend fun pullQuietly(context: Context) {
        runCatching { pull(context) }
            .onFailure { Log.w(TAG, "备忘录同步失败: ${it.message}") }
    }

    /** 进入编辑态;重复调用无副作用。 */
    suspend fun enterEditing() {
        mutex.withLock {
            if (editing) return@withLock
            editing = true
            base = _displayContent.value
            _conflictRemote.value = null
            _phase.value = MemoPhase.Editing
        }
    }

    /**
     * 退出编辑态。
     * @param content 编辑器里的最新文本
     * @param upload 是否上传(内容未改动时传 false,只退出不上传)
     */
    suspend fun exitEditing(context: Context, content: String, upload: Boolean) {
        val app = context.applicationContext
        mutex.withLock {
            if (upload) {
                withContext(Dispatchers.IO) { MemoRepository.save(content) }
                _displayContent.value = content
                base = content
                MemoStore.save(app, content)
                AurxsiuShowWidgetProvider.renderAll(app)
            } else {
                // 本地无改动:若编辑期间远端变了,展示应对齐远端,避免停留在旧内容
                _conflictRemote.value?.let { remote ->
                    _displayContent.value = remote
                    base = remote
                    MemoStore.save(app, remote)
                    AurxsiuShowWidgetProvider.renderAll(app)
                }
            }
            editing = false
            _conflictRemote.value = null
            _phase.value = MemoPhase.Display
        }
    }

    /**
     * 清除冲突提示。
     * @param setBaseToRemote 为 true 时把冲突的远端内容记为原文本,避免对该内容重复提示。
     */
    suspend fun clearConflict(setBaseToRemote: Boolean) {
        mutex.withLock {
            if (setBaseToRemote) _conflictRemote.value?.let { base = it }
            _conflictRemote.value = null
        }
    }

    /** 采用冲突中的云端内容:更新展示内容 / 缓存 / 小组件并清除冲突,供“使用云端版本”调用。 */
    suspend fun adoptRemoteVersion(context: Context) {
        val app = context.applicationContext
        mutex.withLock {
            val remote = _conflictRemote.value ?: return@withLock
            _displayContent.value = remote
            base = remote
            _conflictRemote.value = null
            MemoStore.save(app, remote)
            AurxsiuShowWidgetProvider.renderAll(app)
        }
    }

    /** 离开界面时的收尾:切回展示态并尽力上传,不阻塞 UI。 */
    fun exitEditingAsync(context: Context, content: String, upload: Boolean) {
        appScope.launch {
            runCatching { exitEditing(context, content, upload) }
                .onFailure { Log.w(TAG, "退出编辑上传失败: ${it.message}") }
        }
    }
}
