package ru.challengeup.android

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.util.Calendar

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        TimeGuard.refresh(applicationContext)

        val dao = AppDatabase.get(applicationContext).dao()
        val active = dao.getActiveSync()
        if (active.isEmpty()) return Result.success()

        val first = active.first()
        val checkIns = dao.getCheckInsSync(first.id)
        val stats = DateHelper.buildStats(first, checkIns)
        val dayNumber = stats.todayIndex + 1

        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "reminder_channel",
                "Напоминания Againly",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            nm.createNotificationChannel(channel)
        }

        val intent = Intent(applicationContext, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val quote = Motivation.quotes[
            Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % Motivation.quotes.size
        ]

        val title = if (stats.todayDone) {
            "Againly · ${first.emoji} ${first.title} — сегодня отмечено ✓"
        } else {
            "Againly · ${first.emoji} ${first.title} — день $dayNumber"
        }

        val body = buildString {
            append(quote)
            append("\n\nПрогресс: ${stats.completedDays} из ${first.durationDays} дней.")
            if (stats.currentStreak > 0) {
                append(" Серия: ${stats.currentStreak} 🔥")
            }
            if (!stats.todayDone) {
                append("\nНе забудь отметить сегодняшний день в Againly.")
            }
        }

        val notification = NotificationCompat.Builder(applicationContext, "reminder_channel")
            .setSmallIcon(R.drawable.ic_stat_impulse)
            .setContentTitle(title)
            .setContentText(quote)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        try {
            nm.notify(1001, notification)
        } catch (_: SecurityException) { }

        return Result.success()
    }
}
