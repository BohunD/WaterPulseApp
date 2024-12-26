package com.waterpulse.app.domain.repository

import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseUser

interface AuthenticationRepository {

    suspend fun signInWithCredential(credential: AuthCredential): Result<FirebaseUser>

    suspend fun linkWithCredential(credential: AuthCredential): Result<FirebaseUser>
    suspend fun unlink(provider: String): Result<FirebaseUser>

    fun isGoogleConnected(): Boolean

    fun isFacebookConnected(): Boolean
    fun logOut()

    fun deleteAccount()
}

