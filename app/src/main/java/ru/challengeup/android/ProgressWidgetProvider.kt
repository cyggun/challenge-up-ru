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
                val dao = AppDatabase.get(context).dao()
                val active = dao.getActiveSync()
                val first = active.firstOrNull()
                val done = if (first != null) {
                    dao.getCheckInsSync(first.id).count { it.completed }
                } else 0

                for (appWidgetId in appWidgetIds) {
                    val views = RemoteViews(context.packageName, R.layout.widget_progress)
                    if (first == null) {
                        views.setTextViewText(R.id.widgetTitle, "Challenge Up")
                        views.setTextViewText(R.id.widgetProgress, "Нет активных челленджей")
                    } else {
                        views.setTextViewText(R.id.widgetTitle, first.title)
                        views.setTextViewText(
                            R.id.widgetProgress,
                            "Прогресс: $done из ${first.durationDays} дней"
                        )
                    }
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
