package com.waterpulse.app.presentation.mainActivity

import android.util.Log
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
            try {

                _isLoading.emit(true)
                val isLoggedIn = firebaseRepository.isUserLoggedIn()
                val user = databaseRepository.getUser()
                val isGuest = user?.userType == UserType.GUEST

                if (isLoggedIn) {
                    syncFirebaseRecordsWithLocalDatabase()
                }

                _isGuestOrLoggedIn.emit(isLoggedIn || isGuest)
                _isLoading.emit(false)
            }catch (e:Exception){
                e.printStackTrace()
            }finally {
                _isLoading.emit(false)
            }
        }
    }

    private suspend fun syncFirebaseRecordsWithLocalDatabase() {
        try {
            Log.d("SYNC TRY", "")
            _isLoading.emit(true)
            val firebaseRecords = firebaseRepository.getRecords()
            val user = firebaseRepository.getUserInfo()
            firebaseRecords.forEach { record ->
                databaseRepository.addRecord(record)
            }
            if (user != null) {
                databaseRepository.addUser(user)
            }
            Log.d("SYNC USER", user.toString())

        } catch (e: Exception) {
            Log.d("SYNC CATCH", "")

            e.printStackTrace()
        }
    }

}