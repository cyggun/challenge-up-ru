package ru.challengeup.android

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChallengeViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.get(application).dao()

    val activeChallenges = dao.observeActive()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val archivedChallenges = dao.observeArchived()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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
                    durationDays = days,
                    category = category,
                    emoji = emoji
                )
            )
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
