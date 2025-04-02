package com.waterpulse.app.presentation.registration.calculatingGoal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.data.analytics.RemoteConfigManager
import com.waterpulse.app.domain.models.AdScreenLocation
import com.waterpulse.app.domain.models.SubscriptionType
import com.waterpulse.app.domain.models.User
import com.waterpulse.app.domain.repository.DatabaseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalculatingGoalViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val remoteConfigManager: RemoteConfigManager
) : ViewModel() {

    private val _isProUser = MutableStateFlow(false)
    val isProUser: StateFlow<Boolean> = _isProUser.asStateFlow()

    private val _showAd = MutableStateFlow(false)
    val showAd: StateFlow<Boolean> = _showAd.asStateFlow()

    fun getInfo(){
        viewModelScope.launch {
            val user: User? = databaseRepository.getUser()
            _isProUser.value =
                user?.subscriptionType == SubscriptionType.PAID
            val adsShowLocations = remoteConfigManager.getAdsShowLocations()
            if(adsShowLocations.contains(AdScreenLocation.CalculatingGoalScreen.key)){
                _showAd.value = true
            }
        }
    }
}