package com.waterpulse.app.presentation.login.viewmodel

import androidx.credentials.Credential
import androidx.credentials.CustomCredential
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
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
        is LoginContract.Event.LogInWithGoogle -> loginWithGoogle(credential = event.credential)
        LoginContract.Event.CompleteAsGuest -> saveUserToDB(UserType.GUEST)
    }

    private fun loginWithGoogle(credential: Credential) {


        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential =
                GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)

            viewModelScope.launch(Dispatchers.IO) {

                val result = authenticationRepository.loginWithGoogle(
                    firebaseCredential, viewModelScope
                )
                if(result.isSuccess){
                    saveUserToDB(UserType.AUTHORIZED)
                    emitSideEffect(LoginContract.Effect.OpenNextScreen)
                }else{
                    emitSideEffect(LoginContract.Effect.ShowToast("Something went wrong..."))
                }


            }
        }
    }

    private fun saveUserToDB(userType: UserType){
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