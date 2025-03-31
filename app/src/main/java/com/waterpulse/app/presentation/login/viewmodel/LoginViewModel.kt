package com.waterpulse.app.presentation.login.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.AuthCredential
import com.waterpulse.app.data.analytics.AnalyticsManager
import com.waterpulse.app.domain.models.Challenge
import com.waterpulse.app.domain.models.SubscriptionType
import com.waterpulse.app.domain.models.User
import com.waterpulse.app.domain.models.UserType
import com.waterpulse.app.domain.repository.AuthenticationRepository
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    private val databaseRepository: DatabaseRepository,
    private val firebaseDatabaseRepository: FirebaseDatabaseRepository,
    private val analyticsManager: AnalyticsManager

) : ViewModel(),
    UnidirectionalViewModel<LoginContract.State, LoginContract.Event, LoginContract.Effect> by mvi(
        LoginContract.State(),
    ) {

    override fun event(event: LoginContract.Event) = when (event) {
        is LoginContract.Event.LogInWithCredential -> signIn(credential = event.credential)
        LoginContract.Event.CompleteAsGuest -> saveUserToDB(UserType.GUEST)
        is LoginContract.Event.SetIsLoading -> {
            updateUiState { copy(isLoading = event.isLoading) }
        }

        is LoginContract.Event.SetLoginSource -> {
            updateUiState { copy(loginSource = event.source) }
        }
    }

    private fun signIn(credential: AuthCredential) {
        viewModelScope.launch(Dispatchers.IO) {
            updateUiState { copy(isLoading = true) }
            val result = authenticationRepository.signInWithCredential(credential)
            val userEmail = result.getOrNull()?.email
            val creationDateMillis = result.getOrNull()?.metadata?.creationTimestamp.toString()

            if (result.isSuccess) {
                state.value.loginSource?.let { analyticsManager.logLogin(it) }
                val userInfo = firebaseDatabaseRepository.getUserInfo()
                val userHasRecords =
                    (userInfo != null && userInfo.id != "")
                if (userHasRecords) {
                    syncFirebaseWithLocalDB(userInfo!!)
                    emitSideEffect(LoginContract.Effect.OpenHomeScreen)
                } else {
                    saveUserToDB(UserType.AUTHORIZED, creationDateMillis, userEmail)
                    emitSideEffect(LoginContract.Effect.OpenNextScreen)
                }
                updateUiState { copy(isLoading = false) }
                Log.d("IS_LOADING", "isSuccess")

            } else {
                emitSideEffect(LoginContract.Effect.ShowToast("Something went wrong..."))
                updateUiState { copy(isLoading = false) }
                Log.d("IS_LOADING", "false")

            }
        }
    }

    private fun saveUserToDB(
        userType: UserType,
        accountCreatedDateTime: String? = null,
        userEmail: String? = null,
    ) {
        val user = User(
            id = "1",
            username = "",
            photoUrl = "",
            dailyGoal = 0,
            email = userEmail ?: "",
            age = 0,
            weight = 0,
            userType = userType,
            subscriptionType = SubscriptionType.FREE,
            accountCreatedDateTime = accountCreatedDateTime ?: "",
            accountUpdatedDateTime = "",
            currentChallenge = Challenge(null, null, null, null),
            completedChallenges = emptyList()
        )

        viewModelScope.launch(Dispatchers.IO) {
            databaseRepository.addUser(user)
        }
    }



    private suspend fun syncFirebaseWithLocalDB(user: User) {
        try {
            val appSettings = firebaseDatabaseRepository.getAppSettings()
            val firebaseRecords = firebaseDatabaseRepository.getRecords()
            firebaseRecords.forEach { record ->
                databaseRepository.addRecord(record)
            }
            databaseRepository.addUser(user)
            appSettings?.let {
                databaseRepository.addAppSettings(it)
                Log.d("CUSTOM_ADD_APP_SETTINGS","LOGIN SYNC")

            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
