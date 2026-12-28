package ru.challengeup.android

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val PREFS = "impulse_settings"
    private const val KEY_ONBOARDING = "onboarding_done"

    fun isOnboardingDone(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ONBOARDING, false)

    fun setOnboardingDone(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ONBOARDING, true).apply()
    }

    fun resetOnboarding(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ONBOARDING, false).apply()
    }

    fun workName(challengeId: Int): String = "challenge_reminder_$challengeId"

    fun scheduleChallenge(context: Context, challenge: Challenge) {
        if (!challenge.isActive || !challenge.reminderEnabled) {
            cancelChallenge(context, challenge.id)
            return
        }
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, challenge.reminderHour.coerceIn(0, 23))
            set(Calendar.MINUTE, challenge.reminderMinute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val delay = (target.timeInMillis - now.timeInMillis).coerceAtLeast(1000L)
        val data = Data.Builder().putInt("challenge_id", challenge.id).build()
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            workName(challenge.id),
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            request
        )
    }

    fun cancelChallenge(context: Context, challengeId: Int) {
        WorkManager.getInstance(context).cancelUniqueWork(workName(challengeId))
    }

    fun triggerTestNow(context: Context) {
        val data = Data.Builder()
            .putInt("challenge_id", -1)
            .putBoolean("force_test", true)
            .build()
        val req = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInputData(data)
            .build()
        WorkManager.getInstance(context).enqueue(req)
    }
}
