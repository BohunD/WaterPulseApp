package com.waterpulse.app.presentation.mainActivity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.domain.models.UserType
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val firebaseRepository: FirebaseDatabaseRepository,
    private val databaseRepository: DatabaseRepository
): ViewModel() {

    private val _isGuestOrLoggedIn = MutableStateFlow(false)
    val isGuestOrLoggedIn: StateFlow<Boolean> get() = _isGuestOrLoggedIn

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    fun checkIfUserIsGuestOrLoggedIn() {
        viewModelScope.launch {
            _isLoading.emit(true)
            val isLoggedIn = firebaseRepository.isUserLoggedIn()
            val user = databaseRepository.getUser()
            val isGuest = user?.userType == UserType.GUEST
            _isGuestOrLoggedIn.emit(isLoggedIn || isGuest)
            _isLoading.emit(false)
        }
    }
}