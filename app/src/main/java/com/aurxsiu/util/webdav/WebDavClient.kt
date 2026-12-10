package com.aurxsiu.util.webdav

import com.aurxsiu.util.BuildConfig
import java.io.IOException
import java.util.concurrent.TimeUnit
import okhttp3.Credentials
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * 极简 WebDAV 客户端,只实现本项目用到的三个操作:创建目录(MKCOL)、读取文件(GET)、写入文件(PUT)。
 * 普通 HTTP 请求无法发送 MKCOL 这类自定义方法,所以这里使用 OkHttp。
 */
object WebDavClient {

    private const val FOLDER_NAME = "aurxsiu"
    private const val FILE_NAME = "test.json"

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    /** 地址/账号/密码来自 local.properties,见 app/build.gradle.kts 中的 buildConfigField。 */
    val isConfigured: Boolean
        get() = BuildConfig.WEBDAV_BASE_URL.isNotBlank()

    val folderUrl: String
        get() = baseUrl() + FOLDER_NAME + "/"

    val fileUrl: String
        get() = folderUrl + FILE_NAME

    private fun baseUrl(): String {
        val configured = BuildConfig.WEBDAV_BASE_URL.trim()
        return if (configured.endsWith("/")) configured else "$configured/"
    }

    private fun newRequest(url: String): Request.Builder =
        Request.Builder()
            .url(url)
            .header("Authorization", Credentials.basic(BuildConfig.WEBDAV_USERNAME, BuildConfig.WEBDAV_PASSWORD))
            .header("User-Agent", "aurxsiu-util")

    /** 目录已存在时 WebDAV 服务器返回 405,视为成功。 */
    fun ensureFolder() {
        val request = newRequest(folderUrl).method("MKCOL", null).build()
        client.newCall(request).execute().use { response ->
            if (response.code != 201 && response.code != 405) {
                throw webDavException("创建目录", response.code, response.body?.string())
            }
        }
    }

    /** 文件不存在时返回 null。 */
    fun readFile(): String? {
        val request = newRequest(fileUrl).get().build()
        client.newCall(request).execute().use { response ->
            return when (response.code) {
                200 -> response.body?.string().orEmpty()
                404 -> null
                else -> throw webDavException("读取文件", response.code, response.body?.string())
            }
        }
    }

    /** 写入文件,返回服务器状态码。 */
    fun writeFile(content: String): Int {
        val request = newRequest(fileUrl)
            .put(content.toRequestBody(JSON_MEDIA_TYPE))
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw webDavException("写入文件", response.code, response.body?.string())
            }
            return response.code
        }
    }

    private fun webDavException(action: String, code: Int, body: String?): IOException {
        val hint = when (code) {
            401, 403 -> ",认证失败,请检查 local.properties 中的 webdav 账号密码"
            404 -> ",路径不存在"
            507 -> ",网盘空间不足"
            else -> ""
        }
        val detail = body?.take(200)?.let { "\n$it" } ?: ""
        return IOException("$action 失败: HTTP $code$hint$detail")
    }
}
