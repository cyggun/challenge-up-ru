package ru.challengeup.android

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Срабатывает по будильнику AlarmManager и показывает уведомление-напоминание.
 * Сам ничего не отмечает: отметка происходит только по кнопке в уведомлении
 * (TodayCheckReceiver), из виджета или вручную в приложении.
 */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                TimeGuard.refresh(context)
                ReminderScheduler.createNotificationChannel(context)

                val targetId = intent.getIntExtra("challenge_id", -1)
                if (targetId == -1) return@launch

                val dao = AppDatabase.get(context).dao()
                val ch = dao.getActiveSync().firstOrNull { it.id == targetId } ?: return@launch
                if (!ch.reminderEnabled) return@launch

                val stats = DateHelper.buildStats(ch, dao.getCheckInsSync(ch.id))
                if (stats.isFinished) return@launch
                if (stats.todayDone || stats.todaySkipped) return@launch
                if (!ReminderFrequency.shouldNotifyToday(
                        ch.reminderFrequency,
                        ch.startDateMillis,
                        DateHelper.todayEpochDay()
                    )
                ) return@launch

                val dayNumber = (stats.todayIndex + 1).coerceAtLeast(1)
                val quote = Motivation.quotes[
                    Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % Motivation.quotes.size
                ]

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("open_challenge_id", ch.id)
                }
                val openPi = PendingIntent.getActivity(
                    context,
                    3000 + ch.id,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val title = "Againly · ${ch.emoji} ${ch.title} — день $dayNumber"
                val body = buildString {
                    append(quote)
                    append("\n\nПрогресс: ${stats.completedDays} из ${ch.durationDays} дней.")
                    if (stats.currentStreak > 0) append(" Серия: ${stats.currentStreak} 🔥")
                    append("\nПериодичность: ${ReminderFrequency.label(ch.reminderFrequency)}")
                }

                val actionIntent = Intent(context, TodayCheckReceiver::class.java).apply {
                    putExtra("challenge_id", ch.id)
                }
                val actionPi = PendingIntent.getBroadcast(
                    context,
                    2000 + ch.id,
                    actionIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_stat_impulse)
                    .setContentTitle(title)
                    .setContentText(quote)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setContentIntent(openPi)
                    .addAction(R.drawable.ic_stat_impulse, "✓ Отметить сегодня", actionPi)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .build()

                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                try {
                    nm.notify(2000 + ch.id, notification)
                } catch (_: SecurityException) { }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
