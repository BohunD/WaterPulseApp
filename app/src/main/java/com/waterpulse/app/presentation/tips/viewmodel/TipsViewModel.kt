package com.waterpulse.app.presentation.tips.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.domain.models.TipInfo
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TipsViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
) : ViewModel(),
    UnidirectionalViewModel<TipsContract.State, TipsContract.Event, TipsContract.Effect> by mvi(
        TipsContract.State(),
    ) {
    override fun event(event: TipsContract.Event) = when(event) {
        TipsContract.Event.GetInfoFromDb -> {
            getInfoFromDb()
        }
        is TipsContract.Event.SetTipViewed -> {
            setTipViewed(event.tipInfo)
        }

        is TipsContract.Event.SetTipsCollectionItem -> {
            updateUiState { copy(currentTipsCollectionItem = event.tipsCollectionItem) }
            getInfoFromDb()
        }

    }
    private fun getInfoFromDb(){
        viewModelScope.launch(Dispatchers.IO) {
            val allTips = state.value.currentTipsCollectionItem?.collectionName?.let {
                databaseRepository.getTipsByCollectionName(
                    it
                )
            }
            if(!allTips.isNullOrEmpty()){
                updateUiState { copy(tipsList = allTips) }
            }


        }
    }

    private fun setTipViewed(tipInfo: TipInfo) {
        viewModelScope.launch(Dispatchers.IO) {
            databaseRepository.updateTipInfo(tipInfo.imageUrl, true)
        }
    }

}