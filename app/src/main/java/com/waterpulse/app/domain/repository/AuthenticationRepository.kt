package com.waterpulse.app.domain.repository

import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CoroutineScope

interface AuthenticationRepository {

    suspend fun loginWithGoogle(credential: AuthCredential, coroutineScope: CoroutineScope): Result<FirebaseUser>

    suspend fun getUserInfo(): Result<Map<String,Any>>

    fun logOut()
    fun deleteAccount()
}

