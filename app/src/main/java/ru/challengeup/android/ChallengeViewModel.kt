package ru.challengeup.android

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChallengeViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.get(application).dao()

    val activeStats = combine(dao.observeActive(), dao.observeAllCheckIns()) { active, all ->
        val grouped = all.groupBy { it.challengeId }
        active.map { ch -> DateHelper.buildStats(ch, grouped[ch.id].orEmpty()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val archivedStats = combine(dao.observeArchived(), dao.observeAllCheckIns()) { archived, all ->
        val grouped = all.groupBy { it.challengeId }
        archived.map { ch -> DateHelper.buildStats(ch, grouped[ch.id].orEmpty()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalCompleted = dao.observeTotalCompleted()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun createChallenge(
        title: String,
        description: String,
        days: Int,
        category: String = "Привычка",
        emoji: String = "🎯"
    ) {
        viewModelScope.launch {
            dao.insert(
                Challenge(
                    title = title.trim(),
                    description = description.trim().ifEmpty { "Ежедневная работа над собой" },
                    durationDays = days.coerceIn(1, 365),
                    category = category,
                    emoji = emoji,
                    startDateMillis = DateHelper.startOfTodayMillis()
                )
            )
        }
    }

    fun updateChallenge(
        id: Int,
        title: String,
        description: String,
        days: Int,
        category: String,
        emoji: String
    ) {
        viewModelScope.launch {
            val existing = dao.getByIdSync(id) ?: return@launch
            val safeDays = days.coerceIn(1, 365)
            val updated = existing.copy(
                title = title.trim(),
                description = description.trim().ifEmpty { "Ежедневная работа над собой" },
                durationDays = safeDays,
                category = category,
                emoji = emoji
            )
            dao.update(updated)
            dao.deleteCheckInsBeyond(id, safeDays)
        }
    }

    fun startFromPreset(preset: PresetChallenge) {
        createChallenge(
            title = preset.title,
            description = preset.description,
            days = preset.days,
            category = preset.category,
            emoji = preset.emoji
        )
    }

    fun observeChallenge(id: Int): Flow<Challenge?> = dao.observeById(id)

    fun observeCheckIns(id: Int): Flow<List<CheckIn>> = dao.observeCheckIns(id)

    fun toggleDay(challengeId: Int, dayIndex: Int, completed: Boolean) {
        viewModelScope.launch {
            dao.upsertCheckIn(CheckIn(challengeId, dayIndex, completed))
        }
    }

    fun setActive(id: Int, active: Boolean) {
        viewModelScope.launch { dao.setActive(id, active) }
    }

    fun deleteChallenge(id: Int) {
        viewModelScope.launch {
            dao.deleteCheckIns(id)
            dao.deleteChallenge(id)
        }
    }
}
