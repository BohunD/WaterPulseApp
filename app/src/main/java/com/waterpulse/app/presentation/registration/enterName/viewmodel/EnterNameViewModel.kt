package com.waterpulse.app.presentation.registration.enterName.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.domain.models.SubscriptionType
import com.waterpulse.app.domain.models.User
import com.waterpulse.app.domain.models.UserType
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EnterNameViewModel @Inject constructor(private val databaseRepository: DatabaseRepository) :
    ViewModel(),
    UnidirectionalViewModel<EnterNameContract.State, EnterNameContract.Event, EnterNameContract.Effect> by mvi(
        EnterNameContract.State(),
    ) {
    override fun event(event: EnterNameContract.Event) = when (event) {
        is EnterNameContract.Event.SetName -> {
            setName(name = event.name)
        }

        EnterNameContract.Event.SaveName -> {
            saveName()
        }
    }

    private fun saveName() {
        val user = User(
            id = 1,
            username = state.value.currentName,
            photoUrl = "",
            dailyGoal = 0,
            email = "",
            age = 0,
            weight = 0,
            userType = UserType.GUEST,
            subscriptionType = SubscriptionType.FREE,
            accountCreatedDateTime = "",
            accountUpdatedDateTime = "",
        )
        viewModelScope.launch(Dispatchers.IO) {
            databaseRepository.addUser(user)
        }

    }

    private fun setName(name: String) {
        updateUiState { copy(currentName = name, buttonEnabled = name.length >= 2) }
    }
}