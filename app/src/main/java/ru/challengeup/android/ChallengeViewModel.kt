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

    fun createChallenge(title: String, description: String, days: Int) {
        viewModelScope.launch {
            dao.insert(Challenge(title = title, description = description, durationDays = days))
        }
    }

    fun observeChallenge(id: Int): Flow<Challenge?> = dao.observeById(id)

    fun observeCheckIns(id: Int): Flow<List<CheckIn>> = dao.observeCheckIns(id)

    fun toggleDay(challengeId: Int, dayIndex: Int, completed: Boolean) {
        viewModelScope.launch {
            dao.upsertCheckIn(CheckIn(challengeId, dayIndex, completed))
        }
    }

    fun archiveChallenge(id: Int) {
        viewModelScope.launch {
            dao.archiveChallenge(id)
        }
    }
}
