package com.waterpulse.app.presentation.tips.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.data.analytics.AnalyticsManager
import com.waterpulse.app.domain.models.SubscriptionType
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TipsViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val analyticsManager: AnalyticsManager
) : ViewModel(),
    UnidirectionalViewModel<TipsContract.State, TipsContract.Event, TipsContract.Effect> by mvi(
        TipsContract.State(),
    ) {
    override fun event(event: TipsContract.Event) = when(event) {
        TipsContract.Event.GetInfoFromDb -> {
            getInfoFromDb()
        }

        is TipsContract.Event.SetTip -> {
            updateUiState { copy(currentTip = event.tip) }
        }

        TipsContract.Event.GetNextTip -> {
            getNextTip()
        }

        is TipsContract.Event.LogShareAnalytics ->{
            analyticsManager.logShareClick(event.place)
        }
    }
    private fun getInfoFromDb(){
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            val isProUser = user?.subscriptionType==SubscriptionType.PAID
            updateUiState { copy(isProUser = isProUser) }
             state.value.currentTip?.let {
                 databaseRepository.updateTip(it.copy(isViewed = true))
                 val images = mutableListOf<String>()
                 for(i in 0..<it.images.size){

                     if(i==1 && !state.value.isProUser) {
                         images.add(AD)
                         updateUiState { copy(adShowed = true) }
                     }
                     images.add(it.images[i])
                 }
                 if (images.isNotEmpty()) {
                     updateUiState { copy(tipImagesList = images.toList()) }
                 }

             }

        }
    }

    private fun getNextTip(){
        viewModelScope.launch(Dispatchers.IO) {
            val tips = databaseRepository.getAllTips()
            val index = tips.indexOfFirst { it.id == state.value.currentTip?.id && it.title == state.value.currentTip?.title }
            if(index < tips.size-1 && !tips[index+1].isLocked){
                emitSideEffect(
                    TipsContract.Effect.SetNextTip
                )
                delay(50)
                updateUiState { copy(currentTip = tips[index+1],
                )}
                getInfoFromDb()
            }else{
                emitSideEffect(
                    effect = TipsContract.Effect.HideTip
                )
                updateUiState { copy(currentTip = null,
                )}

            }
        }
    }

    private fun setTipImageViewed(image: String) {
        viewModelScope.launch(Dispatchers.IO) {
            //databaseRepository.updateTipInfo(tipInfo.imageUrl, true)
        }
    }

}