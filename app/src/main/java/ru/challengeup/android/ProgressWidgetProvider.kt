package ru.challengeup.android

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ProgressWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        if (appWidgetIds.isEmpty()) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                renderWidgets(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, ProgressWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            CoroutineScope(Dispatchers.IO).launch {
                renderWidgets(context, manager, ids)
            }
        }

        private suspend fun renderWidgets(
            context: Context,
            manager: AppWidgetManager,
            ids: IntArray
        ) {
            TimeGuard.refresh(context)
            val dao = AppDatabase.get(context).dao()
            val active = dao.getActiveSync()
            val target = active.firstOrNull { ch ->
                !DateHelper.buildStats(ch, dao.getCheckInsSync(ch.id)).isFinished
            } ?: active.firstOrNull()

            val stats = target?.let {
                DateHelper.buildStats(it, dao.getCheckInsSync(it.id))
            }

            val openIntent = Intent(context, MainActivity::class.java)
            val openPi = PendingIntent.getActivity(
                context,
                100,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            for (appWidgetId in ids) {
                val views = RemoteViews(context.packageName, R.layout.widget_progress)
                views.setOnClickPendingIntent(R.id.widgetRoot, openPi)

                if (target == null || stats == null) {
                    views.setTextViewText(R.id.widgetTitle, "Импульс")
                    views.setTextViewText(R.id.widgetProgress, "Нет активных вызовов")
                    views.setProgressBar(R.id.widgetBar, 100, 0, false)
                    views.setTextViewText(R.id.widgetActionButton, "Открыть приложение")
                    views.setOnClickPendingIntent(R.id.widgetActionButton, openPi)
                } else {
                    val percent = if (target.durationDays > 0)
                        (stats.completedDays * 100 / target.durationDays) else 0
                    views.setTextViewText(R.id.widgetTitle, "${target.emoji} ${target.title}")
                    views.setTextViewText(
                        R.id.widgetProgress,
                        "${stats.completedDays} из ${target.durationDays} • серия ${stats.currentStreak} 🔥"
                    )
                    views.setProgressBar(R.id.widgetBar, 100, percent, false)

                    if (stats.isFinished) {
                        views.setTextViewText(R.id.widgetActionButton, "🏆 Вызов пройден")
                        views.setOnClickPendingIntent(R.id.widgetActionButton, openPi)
                    } else if (stats.todayDone) {
                        views.setTextViewText(R.id.widgetActionButton, "Сегодня отмечено ✓")
                        views.setOnClickPendingIntent(R.id.widgetActionButton, openPi)
                    } else {
                        views.setTextViewText(R.id.widgetActionButton, "✓ Отметить сегодня")
                        val actionIntent = Intent(context, TodayCheckReceiver::class.java).apply {
                            putExtra("challenge_id", target.id)
                        }
                        val actionPi = PendingIntent.getBroadcast(
                            context,
                            target.id,
                            actionIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        views.setOnClickPendingIntent(R.id.widgetActionButton, actionPi)
                    }
                }
                manager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}
