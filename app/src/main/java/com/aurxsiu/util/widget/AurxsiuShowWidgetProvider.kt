package com.aurxsiu.util.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.aurxsiu.util.MainActivity
import com.aurxsiu.util.R

/**
 * 桌面备忘录小组件:只读,内容来自 MemoStore 缓存(由 MemoSync 每分钟刷新)。
 * 点击组件打开 App 编辑,不提供组件内直接修改。
 */
class AurxsiuShowWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { appWidgetId ->
            appWidgetManager.updateAppWidget(appWidgetId, buildViews(context))
        }
    }

    companion object {

        /** 刷新所有已添加的备忘录小组件。 */
        fun renderAll(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(
                ComponentName(appContext, AurxsiuShowWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            val views = buildViews(appContext)
            ids.forEach { manager.updateAppWidget(it, views) }
        }

        private fun buildViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_aurxsiu_show)
            val content = MemoStore.load(context).ifBlank { context.getString(R.string.widget_empty) }
            views.setTextViewText(R.id.widget_memo_text, content)

            val openApp = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openApp)
            return views
        }
    }
}
