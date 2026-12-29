package ru.challengeup.android

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * После перезагрузки Android сбрасывает все будильники.
 * Восстанавливаем напоминания для всех активных вызовов.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != "android.intent.action.QUICKBOOT_POWERON"
        ) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                TimeGuard.refresh(context)
                val dao = AppDatabase.get(context).dao()
                dao.getAllChallengesSync().forEach { ch ->
                    if (ch.isActive && ch.reminderEnabled) {
                        ReminderScheduler.scheduleChallenge(context, ch)
                    } else {
                        ReminderScheduler.cancelChallenge(context, ch.id)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
