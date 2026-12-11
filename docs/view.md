简单来说就是用来写一些临时的东西的地方

# 账号密码
## 坚果云 WebDAV
```
服务器地址: https://dav.jianguoyun.com/dav/
账号: xiushou71@qq.com
应用名称: aurxsiu-util
应用密码: at729x4yjuhiart4
```

相关路径:
- `/dav/aurxsiu/test.json`(WebDAV 调试页)
- `/dav/aurxsiu/memo.json`(桌面备忘录小组件,格式 `{"content":"..."}`;App 内编辑,小组件只读,每分钟同步一次)

App 里这些信息不是写死在源码中的:它们放在本机 `local.properties` 的
`webdav.baseUrl` / `webdav.username` / `webdav.password`(该文件已被 git 忽略),
由 `app/build.gradle.kts` 生成 `BuildConfig.WEBDAV_*` 字段,再被 `webdav/WebDavClient.kt` 使用。
换账号时只改 `local.properties`,不要在 Kotlin 代码里写密码。


有个小问题, 小组件的生命周期和软件本身的生命周期一致吗? 是否是独立的
