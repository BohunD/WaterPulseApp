package com.waterpulse.app.presentation.login.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.AuthCredential
import com.waterpulse.app.domain.models.AppSettings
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
) : ViewModel(),
    UnidirectionalViewModel<LoginContract.State, LoginContract.Event, LoginContract.Effect> by mvi(
        LoginContract.State(),
    ) {

    override fun event(event: LoginContract.Event) = when (event) {
        is LoginContract.Event.LogInWithCredential -> signIn(credential = event.credential)
        LoginContract.Event.CompleteAsGuest -> saveUserToDB(UserType.GUEST)
    }

    private fun signIn(credential: AuthCredential) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = authenticationRepository.signInWithCredential(credential)
            val userEmail = result.getOrNull()?.email
            val creationDateMillis = result.getOrNull()?.metadata?.creationTimestamp.toString()

            if (result.isSuccess) {
                val userInfo = firebaseDatabaseRepository.getUserInfo()
                val userHasRecords =
                    (userInfo != null && userInfo.id != "")
                if (userHasRecords) {
                    syncFirebaseWithLocalDB(userInfo!!)
                } else {
                    saveUserToDB(UserType.AUTHORIZED, creationDateMillis, userEmail)
                }
                emitSideEffect(LoginContract.Effect.OpenNextScreen)
            } else {
                emitSideEffect(LoginContract.Effect.ShowToast("Something went wrong..."))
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
        )

        viewModelScope.launch(Dispatchers.IO) {
            databaseRepository.addUser(user)
            saveAppSettingsToDb()
        }
    }

    private suspend fun saveAppSettingsToDb(){
        val appSettings = AppSettings(
            id = 1,
            notificationsEnabled = true,
            notificationsIntervalMillis = 0L,
            notificationsStart = "",
            notificationsEnd = "",
            customNotificationMessage = "Its time to drink water",
            customSoundUri = "",
        )
        databaseRepository.addAppSettings(appSettings)
    }

    private suspend fun syncFirebaseWithLocalDB(user: User) {
        try {
            val appSettings = firebaseDatabaseRepository.getAppSettings()
            val firebaseRecords = firebaseDatabaseRepository.getRecords()
            firebaseRecords.forEach { record ->
                databaseRepository.addRecord(record)
            }
            databaseRepository.addUser(user)
            appSettings?.let { databaseRepository.addAppSettings(it) }?: saveAppSettingsToDb()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
