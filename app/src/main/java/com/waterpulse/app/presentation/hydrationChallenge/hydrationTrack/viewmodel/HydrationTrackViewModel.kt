package com.waterpulse.app.presentation.hydrationChallenge.hydrationTrack.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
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
    private val firebaseDatabaseRepository: FirebaseDatabaseRepository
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

        HydrationTrackContract.Event.StopChallenge -> {
            stopChallenge()
        }
    }

    private fun stopChallenge() {
        viewModelScope.launch {
            val user = databaseRepository.getUser()
            val currentChallenge = user?.currentChallenge
            currentChallenge?.let {
                databaseRepository.updateUser(
                    user = user.copy(
                        currentChallenge = currentChallenge.copy(
                            startDateTime = null
                        )
                    )
                )
            }
            if (firebaseDatabaseRepository.isUserLoggedIn()) {
                val firebaseUser = firebaseDatabaseRepository.getUserInfo()
                currentChallenge?.copy()?.let { challenge ->
                    firebaseUser?.copy(
                        currentChallenge = challenge.copy(startDateTime = null)
                    )?.let {
                        Log.e("FIREBASE_UPDATE_USER", "UPDATE FROM stop")
                        firebaseDatabaseRepository.updateUser(it)
                    }
                }
            }
            updateUiState {
                copy(
                    challengeTargetDays = 0,
                    daysOfChallenge = 0
                )
            }
        }
    }


    private fun checkChallenge() {
        val today = LocalDateTime.now()
        viewModelScope.launch(Dispatchers.IO) {
            val challengeStartStr = databaseRepository.getUser()?.currentChallenge?.startDateTime
            val user = databaseRepository.getUser()

            val challengeStart = LocalDateTime.parse(challengeStartStr, dateTimeFormatter)
            var validDaysCount = 0
            val challengeTarget = user?.currentChallenge?.durationDays?:0
            for (i in 0..ChronoUnit.DAYS.between(challengeStart.toLocalDate(), today.toLocalDate())) {
                val day = today.minusDays(i.toLong())
                if (databaseRepository.getRecordsForDay(day).size >= 3) {
                    validDaysCount++
                }
            }

            updateUiState {
                copy(daysOfChallenge = validDaysCount, challengeTargetDays = challengeTarget)
            }



            val completedChallenges = user?.completedChallenges?: emptyList()

            updateUiState {
                copy(completedChallenges = completedChallenges.size)
            }
        }

    }
}