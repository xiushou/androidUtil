package com.aurxsiu.util.webdav

import com.google.gson.Gson

/** 备忘录在网盘 memo.json 里的存储结构。 */
data class Memo(val content: String = "")

/**
 * 备忘录读写。网盘上只存 { "content": "..." },内容里可以有换行。
 */
object MemoRepository {

    private val gson = Gson()

    /** 保证目录和 memo.json 存在,返回当前内容(不存在时新建空备忘录并返回 "")。 */
    fun loadOrCreate(): String {
        WebDavClient.ensureFolder()
        val raw = WebDavClient.readFile(WebDavClient.memoUrl)
        if (raw == null) {
            WebDavClient.writeFile(gson.toJson(Memo("")), WebDavClient.memoUrl)
            return ""
        }
        return decode(raw)
    }

    /** 只读当前内容;文件不存在时返回 null(不创建)。 */
    fun readIfExists(): String? =
        WebDavClient.readFile(WebDavClient.memoUrl)?.let(::decode)

    /** 把内容写回网盘。 */
    fun save(content: String) {
        WebDavClient.ensureFolder()
        WebDavClient.writeFile(gson.toJson(Memo(content)), WebDavClient.memoUrl)
    }

    private fun decode(raw: String): String =
        runCatching { gson.fromJson(raw, Memo::class.java)?.content }.getOrNull() ?: raw
}
