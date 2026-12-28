package ru.challengeup.android

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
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
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                TimeGuard.refresh(context)
                val dao = AppDatabase.get(context).dao()
                val active = dao.getActiveSync()
                val first = active.firstOrNull()
                val done = if (first != null) {
                    dao.getCheckInsSync(first.id).count { it.completed }
                } else 0

                for (appWidgetId in appWidgetIds) {
                    val views = RemoteViews(context.packageName, R.layout.widget_progress)
                    if (first == null) {
                        views.setTextViewText(R.id.widgetTitle, "Импульс")
                        views.setTextViewText(R.id.widgetProgress, "Нет активных вызовов")
                        views.setProgressBar(R.id.widgetBar, 100, 0, false)
                    } else {
                        val percent = if (first.durationDays > 0)
                            (done * 100 / first.durationDays) else 0
                        views.setTextViewText(R.id.widgetTitle, "${first.emoji} ${first.title}")
                        views.setTextViewText(R.id.widgetProgress, "$done из ${first.durationDays} дней • $percent%")
                        views.setProgressBar(R.id.widgetBar, 100, percent, false)
                    }
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
