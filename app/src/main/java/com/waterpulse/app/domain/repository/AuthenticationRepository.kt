package com.waterpulse.app.domain.repository

import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseUser

interface AuthenticationRepository {

    suspend fun signInWithCredential(credential: AuthCredential): Result<FirebaseUser>

    suspend fun linkWithCredential(credential: AuthCredential): Result<FirebaseUser>
    suspend fun unlink(provider: String): Result<FirebaseUser>

    suspend fun getUserInfo(): Result<Map<String,Any>>

    fun logOut()

    fun deleteAccount()
}

