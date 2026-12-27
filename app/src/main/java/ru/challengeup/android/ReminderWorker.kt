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
        val dao = AppDatabase.get(applicationContext).dao()
        val active = dao.getActiveSync()
        if (active.isEmpty()) return Result.success()

        val first = active.first()
        val done = dao.getCheckInsSync(first.id).count { it.completed }
        val dayOfChallenge = (((System.currentTimeMillis() - first.startDateMillis) / 86400000L) + 1)
            .toInt()
            .coerceIn(1, first.durationDays)

        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "reminder_channel",
                "Напоминания «Импульс»",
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

        val quote = Motivation.quotes[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % Motivation.quotes.size]

        val notification = NotificationCompat.Builder(applicationContext, "reminder_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("${first.emoji} ${first.title} — день $dayOfChallenge")
            .setContentText("$quote")
            .setStyle(NotificationCompat.BigTextStyle().bigText("$quote\n\nПрогресс: $done из ${first.durationDays} дней."))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        try {
            nm.notify(1001, notification)
        } catch (_: SecurityException) { }
        return Result.success()
    }
}
