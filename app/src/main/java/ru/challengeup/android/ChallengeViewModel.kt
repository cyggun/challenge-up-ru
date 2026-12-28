package ru.challengeup.android

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChallengeViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.get(application).dao()
    private val timeTick = MutableStateFlow(TimeGuard.effectiveTodayEpochDay)

    init {
        refreshTime(application)
        rescheduleAllReminders()
    }

    fun refreshTime(context: Context) {
        TimeGuard.refresh(context)
        timeTick.value = TimeGuard.effectiveTodayEpochDay
    }

    private fun rescheduleAllReminders() {
        viewModelScope.launch(Dispatchers.IO) {
            val all = dao.getAllChallengesSync()
            val app = getApplication<Application>()
            all.forEach { ch ->
                if (ch.isActive && ch.reminderEnabled) {
                    ReminderScheduler.scheduleChallenge(app, ch)
                } else {
                    ReminderScheduler.cancelChallenge(app, ch.id)
                }
            }
        }
    }

    val activeStats = combine(dao.observeActive(), dao.observeAllCheckIns(), timeTick) { active, all, _ ->
        val grouped = all.groupBy { it.challengeId }
        active.map { ch -> DateHelper.buildStats(ch, grouped[ch.id].orEmpty()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val archivedStats = combine(dao.observeArchived(), dao.observeAllCheckIns(), timeTick) { archived, all, _ ->
        val grouped = all.groupBy { it.challengeId }
        archived.map { ch -> DateHelper.buildStats(ch, grouped[ch.id].orEmpty()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalCompleted = dao.observeTotalCompleted()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val userLevel = combine(dao.observeAll(), dao.observeAllCheckIns(), timeTick) { challenges, allCheckIns, _ ->
        val grouped = allCheckIns.groupBy { it.challengeId }
        val totalDone = allCheckIns.count { it.completed }
        val finishedCount = challenges.count { ch ->
            DateHelper.buildStats(ch, grouped[ch.id].orEmpty()).isFinished
        }
        DateHelper.calculateUserLevel(totalDone, finishedCount)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserLevel(1, 0, 0, 100, 0f))

    val achievements = combine(dao.observeAll(), dao.observeAllCheckIns(), timeTick) { challenges, allCheckIns, _ ->
        DateHelper.buildAchievements(challenges, allCheckIns)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createChallenge(
        title: String,
        description: String,
        days: Int,
        category: String = "Привычка",
        emoji: String = "🎯",
        iconColorHex: String = "",
        reminderEnabled: Boolean = false,
        reminderHour: Int = 20,
        reminderMinute: Int = 0,
        reminderFrequency: String = ReminderFrequency.DAILY
    ) {
        viewModelScope.launch {
            val newId = dao.insert(
                Challenge(
                    title = title.trim(),
                    description = description.trim().ifEmpty { "Ежедневная работа над собой" },
                    durationDays = days.coerceIn(1, 365),
                    category = category,
                    emoji = emoji,
                    iconColorHex = iconColorHex,
                    startDateMillis = DateHelper.startOfTodayMillis(),
                    reminderEnabled = reminderEnabled,
                    reminderHour = reminderHour.coerceIn(0, 23),
                    reminderMinute = reminderMinute.coerceIn(0, 59),
                    reminderFrequency = reminderFrequency
                )
            )
            val saved = dao.getByIdSync(newId.toInt())
            if (saved != null && saved.reminderEnabled) {
                ReminderScheduler.scheduleChallenge(getApplication(), saved)
            }
        }
    }

    fun updateChallenge(
        id: Int,
        title: String,
        description: String,
        days: Int,
        category: String,
        emoji: String,
        iconColorHex: String,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        reminderFrequency: String
    ) {
        viewModelScope.launch {
            val existing = dao.getByIdSync(id) ?: return@launch
            val safeDays = days.coerceIn(1, 365)
            val updated = existing.copy(
                title = title.trim(),
                description = description.trim().ifEmpty { "Ежедневная работа над собой" },
                durationDays = safeDays,
                category = category,
                emoji = emoji,
                iconColorHex = iconColorHex,
                reminderEnabled = reminderEnabled,
                reminderHour = reminderHour.coerceIn(0, 23),
                reminderMinute = reminderMinute.coerceIn(0, 59),
                reminderFrequency = reminderFrequency
            )
            dao.update(updated)
            dao.deleteCheckInsBeyond(id, safeDays)
            if (updated.isActive && updated.reminderEnabled) {
                ReminderScheduler.scheduleChallenge(getApplication(), updated)
            } else {
                ReminderScheduler.cancelChallenge(getApplication(), updated.id)
            }
        }
    }

    fun updateReminder(
        id: Int,
        enabled: Boolean,
        hour: Int,
        minute: Int,
        frequency: String
    ) {
        viewModelScope.launch {
            val existing = dao.getByIdSync(id) ?: return@launch
            val updated = existing.copy(
                reminderEnabled = enabled,
                reminderHour = hour.coerceIn(0, 23),
                reminderMinute = minute.coerceIn(0, 59),
                reminderFrequency = frequency
            )
            dao.update(updated)
            val app = getApplication<Application>()
            if (updated.isActive && updated.reminderEnabled) {
                ReminderScheduler.scheduleChallenge(app, updated)
            } else {
                ReminderScheduler.cancelChallenge(app, updated.id)
            }
        }
    }

    fun startFromPreset(preset: PresetChallenge) {
        createChallenge(preset.title, preset.description, preset.days, preset.category, preset.emoji)
    }

    fun observeChallenge(id: Int): Flow<Challenge?> = dao.observeById(id)

    fun observeCheckIns(id: Int): Flow<List<CheckIn>> = dao.observeCheckIns(id)

    fun toggleDay(challengeId: Int, dayIndex: Int, completed: Boolean, todayIndex: Int) {
        if (dayIndex > todayIndex) return
        if (completed && dayIndex < todayIndex - 1) return
        viewModelScope.launch {
            dao.upsertCheckIn(
                CheckIn(
                    challengeId = challengeId,
                    dayIndex = dayIndex,
                    completed = completed,
                    skipped = false
                )
            )
        }
    }

    fun toggleSkip(challengeId: Int, dayIndex: Int, skip: Boolean, todayIndex: Int) {
        if (dayIndex > todayIndex) return
        viewModelScope.launch {
            if (skip) {
                val existing = dao.getCheckInsSync(challengeId)
                val alreadySkippedCount = existing
                    .filter { it.skipped && !it.completed && it.dayIndex != dayIndex }
                    .map { it.dayIndex }
                    .toSet()
                    .size
                if (alreadySkippedCount >= MAX_FREEZES_PER_CHALLENGE) return@launch
            }
            dao.upsertCheckIn(
                CheckIn(
                    challengeId = challengeId,
                    dayIndex = dayIndex,
                    completed = false,
                    skipped = skip
                )
            )
        }
    }

    fun setActive(id: Int, active: Boolean) {
        viewModelScope.launch {
            dao.setActive(id, active)
            val ch = dao.getByIdSync(id)
            val app = getApplication<Application>()
            if (ch != null) {
                if (active && ch.reminderEnabled) {
                    ReminderScheduler.scheduleChallenge(app, ch)
                } else {
                    ReminderScheduler.cancelChallenge(app, id)
                }
            }
        }
    }

    fun deleteChallenge(id: Int) {
        viewModelScope.launch {
            ReminderScheduler.cancelChallenge(getApplication(), id)
            dao.deleteCheckIns(id)
            dao.deleteChallenge(id)
        }
    }

    suspend fun exportData(): String = withContext(Dispatchers.IO) {
        BackupHelper.toJson(dao.getAllChallengesSync(), dao.getAllCheckInsSync())
    }

    suspend fun importData(json: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val (challenges, checkIns) = BackupHelper.parse(json)
            if (challenges.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("В файле нет вызовов"))
            }
            dao.clearCheckIns()
            dao.clearChallenges()
            dao.insertAllChallenges(challenges)
            if (checkIns.isNotEmpty()) dao.insertAllCheckIns(checkIns)
            rescheduleAllReminders()
            Result.success(challenges.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
