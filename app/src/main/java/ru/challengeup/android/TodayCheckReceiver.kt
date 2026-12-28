package ru.challengeup.android

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TodayCheckReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                TimeGuard.refresh(context)
                val dao = AppDatabase.get(context).dao()
                val active = dao.getActiveSync()
                val targetId = intent.getIntExtra("challenge_id", -1)
                val ch = if (targetId != -1) active.firstOrNull { it.id == targetId }
                else active.firstOrNull { candidate ->
                    !DateHelper.buildStats(candidate, dao.getCheckInsSync(candidate.id)).isFinished
                }

                if (ch != null) {
                    val checkIns = dao.getCheckInsSync(ch.id)
                    val stats = DateHelper.buildStats(ch, checkIns)
                    if (!stats.isFinished && !stats.todayDone) {
                        dao.upsertCheckIn(
                            CheckIn(
                                challengeId = ch.id,
                                dayIndex = stats.todayIndex,
                                completed = true,
                                skipped = false
                            )
                        )
                    }
                    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    nm.cancel(2000 + ch.id)
                }
                ProgressWidgetProvider.updateAll(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
