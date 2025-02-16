package com.waterpulse.app.presentation.hydrationChallenge.hydrationTrack.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject

@HiltViewModel
class HydrationTrackViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
) : ViewModel(),
    UnidirectionalViewModel<HydrationTrackContract.State, HydrationTrackContract.Event, HydrationTrackContract.Effect> by mvi(
        HydrationTrackContract.State(),
    ) {
    private val dateTimeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    override fun event(event: HydrationTrackContract.Event) = when(event) {
        HydrationTrackContract.Event.GetData -> {
            checkChallenge()
        }
    }

    private fun checkChallenge() {
        val today = LocalDateTime.now()
        viewModelScope.launch(Dispatchers.IO) {
            val challengeStartStr = databaseRepository.getUser()?.currentChallenge?.startDateTime
            val user = databaseRepository.getUser()
            val completedChallenges = user?.completedChallenges?: emptyList()
            if (challengeStartStr != null) {
                val challengeStart = LocalDateTime.parse(challengeStartStr, dateTimeFormatter)

                val daysDifference = ChronoUnit.DAYS.between(challengeStart, today).toInt()
                val challengeTarget = when (daysDifference) {
                    in 0..3 -> 3
                    in 3..7 -> 7
                    in 7..30 -> 30
                    else -> 0
                }
                updateUiState {
                    copy(daysOfChallenge = daysDifference, challengeTargetDays = challengeTarget)
                }
            }
            updateUiState {
                copy(completedChallenges = completedChallenges.size)
            }
        }

    }
}