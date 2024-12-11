package com.waterpulse.app.presentation.login.viewmodel

import android.util.Log
import androidx.credentials.Credential
import androidx.credentials.CustomCredential
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.GoogleAuthProvider
import com.waterpulse.app.domain.models.SubscriptionType
import com.waterpulse.app.domain.models.User
import com.waterpulse.app.domain.models.UserType
import com.waterpulse.app.domain.repository.AuthenticationRepository
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    private val databaseRepository: DatabaseRepository
) : ViewModel(),
    UnidirectionalViewModel<LoginContract.State, LoginContract.Event, LoginContract.Effect> by mvi(
        LoginContract.State(),
    ) {

    override fun event(event: LoginContract.Event) = when (event) {
        is LoginContract.Event.LogInWithGoogle -> signIn(credential = event.credential)
        is LoginContract.Event.LogInWithFacebook -> signIn(credential = event.credential)
        LoginContract.Event.CompleteAsGuest -> saveUserToDB(UserType.GUEST)
    }


    private fun signIn(credential: AuthCredential) {

        viewModelScope.launch(Dispatchers.IO) {

            val result = authenticationRepository.signInWithCredential(
                credential
            )
            if (result.isSuccess) {
                saveUserToDB(UserType.AUTHORIZED)
                emitSideEffect(LoginContract.Effect.OpenNextScreen)
            } else {
                emitSideEffect(LoginContract.Effect.ShowToast("Something went wrong..."))
            }

        }

    }

    private fun saveUserToDB(userType: UserType) {
        val user = User(
            id = 1,
            username = "",
            photoUrl = "",
            dailyGoal = 0,
            email = "",
            age = 0,
            weight = 0,
            userType = userType,
            subscriptionType = SubscriptionType.FREE,
            accountCreatedDateTime = "",
            accountUpdatedDateTime = "",
        )
        viewModelScope.launch(Dispatchers.IO) {
            databaseRepository.addUser(user)
        }

    }
}