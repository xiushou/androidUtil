package com.aurxsiu.util.widget

import android.content.Context

/**
 * 备忘录的本地缓存。桌面小组件只读这份缓存,不必每次刷新都联网,
 * 由 MemoSync 每分钟从网盘拉取后写入。
 */
object MemoStore {

    private const val PREFS = "memo_store"
    private const val KEY_CONTENT = "content"
    private const val KEY_SYNCED_AT = "synced_at"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun save(context: Context, content: String) {
        prefs(context).edit()
            .putString(KEY_CONTENT, content)
            .putLong(KEY_SYNCED_AT, System.currentTimeMillis())
            .apply()
    }

    fun load(context: Context): String = prefs(context).getString(KEY_CONTENT, "").orEmpty()
}
