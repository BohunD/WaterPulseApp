package com.waterpulse.app.presentation.hydrationChallenge.challengeHistory.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.data.analytics.AnalyticsManager
import com.waterpulse.app.domain.models.SharePlace
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject


private const val REWARD_3_DAYS = 3
private const val REWARD_7_DAYS = 7
private const val REWARD_90_DAYS = 90

@HiltViewModel
class ChallengeHistoryViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val analyticsManager: AnalyticsManager

) : ViewModel(),
    UnidirectionalViewModel<ChallengeHistoryContract.State, ChallengeHistoryContract.Event, ChallengeHistoryContract.Effect> by mvi(
        ChallengeHistoryContract.State(),
    ) {

    override fun event(event: ChallengeHistoryContract.Event) = when(event) {
        ChallengeHistoryContract.Event.GetData -> {
            getData()
        }

        ChallengeHistoryContract.Event.LogShareAnalytics -> {
            analyticsManager.logShareClick(place = SharePlace.CHALLENGE)
        }
    }

    private fun getData(){
        viewModelScope.launch {
            val user = databaseRepository.getUser()
            val completedChallenges = user?.completedChallenges
            completedChallenges?.let {
                val challenges3Days = completedChallenges.filter {challenge ->
                    challenge.rewardProDays == REWARD_3_DAYS
                }
                val challenges7Days = completedChallenges.filter {challenge ->
                    challenge.rewardProDays == REWARD_7_DAYS
                }
                val challenges30Days = completedChallenges.filter {challenge ->
                    challenge.rewardProDays == REWARD_90_DAYS
                }
                withContext(Dispatchers.Main){
                    updateUiState{
                        copy(
                            allCompletedChallenges = completedChallenges.sortedByDescending { it.finishDateTime },
                            completed3DaysChallenges = challenges3Days,
                            completed7DaysChallenges = challenges7Days,
                            completed30DaysChallenges = challenges30Days
                            )
                    }
                }
            }
        }
    }
}