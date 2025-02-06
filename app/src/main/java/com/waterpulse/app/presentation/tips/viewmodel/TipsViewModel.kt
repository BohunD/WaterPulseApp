package com.waterpulse.app.presentation.tips.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
        is TipsContract.Event.SetTipImageViewed -> {
            setTipImageViewed(event.image)
        }

        is TipsContract.Event.SetTipsCollectionItem -> {
            updateUiState { copy(currentTip = event.tip) }
            getInfoFromDb()
        }

    }
    private fun getInfoFromDb(){
        viewModelScope.launch(Dispatchers.IO) {
             state.value.currentTip?.let {
                 val images = it.images
                 if (images.isNotEmpty()) {
                     updateUiState { copy(tipImagesList = images) }
                 }
             }

        }
    }

    private fun setTipImageViewed(image: String) {
        viewModelScope.launch(Dispatchers.IO) {
            //databaseRepository.updateTipInfo(tipInfo.imageUrl, true)
        }
    }

}