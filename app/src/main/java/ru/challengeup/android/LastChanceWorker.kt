package ru.challengeup.android

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LastChanceWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        if (!ReminderScheduler.isLastChanceEnabled(applicationContext)) {
            return@withContext Result.success()
        }

        val dao = AppDatabase.get(applicationContext).dao()
        val activeChallenges = dao.getActiveSync()
        
        if (activeChallenges.isEmpty()) {
            return@withContext Result.success()
        }

        val todayEpochDay = TimeGuard.effectiveTodayEpochDay
        val allCheckIns = dao.getAllCheckInsSync()
        val checkInsByChallenge = allCheckIns.groupBy { it.challengeId }

        var hasUnmarkedChallenge = false

        for (challenge in activeChallenges) {
            val stats = DateHelper.buildStats(challenge, checkInsByChallenge[challenge.id].orEmpty())
            
            if (!stats.todayDone && !stats.todaySkipped && stats.todayIndex < challenge.durationDays) {
                hasUnmarkedChallenge = true
                break
            }
        }

        if (hasUnmarkedChallenge) {
            ReminderScheduler.createNotificationChannel(applicationContext)
            
            val notification = NotificationCompat.Builder(applicationContext, ReminderScheduler.CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("🔥 Серия под угрозой!")
                .setContentText("У тебя есть активные вызовы без отметки за сегодня. Не разрывай цепь!")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()

            val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(88888, notification)
        }

        Result.success()
    }
}
