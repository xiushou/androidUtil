package com.aurxsiu.util.webdav

import android.content.Context
import android.util.Log
import com.aurxsiu.util.widget.AurxsiuShowWidgetProvider
import com.aurxsiu.util.widget.MemoStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * 后台同步:从网盘拉取备忘录 → 写入本地缓存 → 刷新所有桌面小组件。
 * 小组件是只读的,编辑在 App 内进行。
 */
object MemoSync {

    private const val TAG = "AURXSIU_MemoSync"
    private val mutex = Mutex()

    /** 拉取并刷新小组件;失败时保留上次缓存,异常向上抛出由调用方决定如何提示。 */
    suspend fun pull(context: Context) {
        val appContext = context.applicationContext
        mutex.withLock {
            val content = withContext(Dispatchers.IO) { MemoRepository.loadOrCreate() }
            MemoStore.save(appContext, content)
            AurxsiuShowWidgetProvider.renderAll(appContext)
        }
    }

    /** 后台定时同步用:吞掉异常,避免一次网络失败就中断循环。 */
    suspend fun pullQuietly(context: Context) {
        runCatching { pull(context) }
            .onFailure { Log.w(TAG, "备忘录同步失败: ${it.message}") }
    }
}
