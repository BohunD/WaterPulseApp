package com.waterpulse.app.presentation.mainActivity

import androidx.lifecycle.ViewModel
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val firebaseRepository: FirebaseDatabaseRepository
): ViewModel() {
    fun checkIfUserIsLoggedIn(): Boolean{
        return firebaseRepository.isUserLoggedIn()
    }
}