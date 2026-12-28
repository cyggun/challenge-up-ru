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
        val challengeId = inputData.getInt("challenge_id", -1)
        val forceTest = inputData.getBoolean("force_test", false)

        val ch: Challenge = if (forceTest) {
            dao.getActiveSync().firstOrNull() ?: Challenge(
                id = -1,
                title = "Пример вызова",
                description = "Так будет выглядеть напоминание",
                durationDays = 21,
                emoji = "🎯"
            )
        } else {
            dao.getByIdSync(challengeId) ?: return Result.success()
        }

        if (!forceTest) {
            if (!ch.isActive || !ch.reminderEnabled) return Result.success()
        }

        val checkIns = if (ch.id > 0) dao.getCheckInsSync(ch.id) else emptyList()
        val stats = DateHelper.buildStats(ch, checkIns)

        if (!forceTest) {
            if (stats.isFinished) return Result.success()
            if (stats.todayDone || stats.todaySkipped) return Result.success()
            if (!ReminderFrequency.shouldNotifyToday(
                    ch.reminderFrequency,
                    ch.startDateMillis,
                    DateHelper.todayEpochDay()
                )
            ) return Result.success()
        }

        val dayNumber = (stats.todayIndex + 1).coerceAtLeast(1)

        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "reminder_channel",
                "Напоминания Againly",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            nm.createNotificationChannel(channel)
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (ch.id > 0) putExtra("open_challenge_id", ch.id)
        }
        val pi = PendingIntent.getActivity(
            applicationContext,
            if (ch.id > 0) ch.id else 999,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val quote = Motivation.quotes[
            Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % Motivation.quotes.size
        ]

        val title = if (forceTest) {
            "Againly · Тест уведомления"
        } else if (stats.todayDone) {
            "Againly · ${ch.emoji} ${ch.title} — сегодня отмечено ✓"
        } else {
            "Againly · ${ch.emoji} ${ch.title} — день $dayNumber"
        }

        val freqLabel = ReminderFrequency.label(ch.reminderFrequency)
        val body = buildString {
            append(quote)
            if (ch.id > 0) {
                append("\n\nПрогресс: ${stats.completedDays} из ${ch.durationDays} дней.")
                if (stats.currentStreak > 0) append(" Серия: ${stats.currentStreak} 🔥")
                append("\nПериодичность: $freqLabel")
            } else {
                append("\n\nЭто тестовое уведомление Againly.")
            }
        }

        val builder = NotificationCompat.Builder(applicationContext, "reminder_channel")
            .setSmallIcon(R.drawable.ic_stat_impulse)
            .setContentTitle(title)
            .setContentText(quote)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pi)
            .setAutoCancel(true)

        if (ch.id > 0 && !stats.isFinished && !stats.todayDone) {
            val actionIntent = Intent(applicationContext, TodayCheckReceiver::class.java).apply {
                putExtra("challenge_id", ch.id)
            }
            val actionPi = PendingIntent.getBroadcast(
                applicationContext,
                2000 + ch.id,
                actionIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(R.drawable.ic_stat_impulse, "✓ Отметить сегодня", actionPi)
        }

        val notificationId = if (forceTest) 1999 else (2000 + ch.id)

        try {
            nm.notify(notificationId, builder.build())
        } catch (_: SecurityException) { }

        return Result.success()
    }
}
