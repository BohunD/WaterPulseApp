package com.waterpulse.app.data.repository

import android.util.Log
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.waterpulse.app.domain.repository.AuthenticationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume

class AuthenticationRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
): AuthenticationRepository {
    override suspend fun loginWithGoogle(
        credential: AuthCredential,
        coroutineScope: CoroutineScope,
    ): Result<FirebaseUser> {
        return suspendCancellableCoroutine { cont ->
            firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val user = firebaseAuth.currentUser
                        if (user != null) {
                            val userData = mapOf(
                                "username" to user.displayName,
                                "email" to user.email,
                            )
                            cont.resume(Result.success(user))
                        } else {

                            if (cont.isActive) {
                                cont.resume(Result.failure(Throwable("Error signing in with Google")))
                            }
                        }
                    } else {
                        if (cont.isActive) {
                            cont.resume(Result.failure(Throwable("Error signing in with Google")))
                        }
                    }
                }
                .addOnFailureListener { exception ->
                    if (cont.isActive) {
                        cont.resume(Result.failure(exception))
                    }
                }
                .addOnCanceledListener {
                    if (cont.isActive) {
                        cont.resume(Result.failure(CancellationException()))
                    }
                }
        }
    }

    override suspend fun getUserInfo(): Result<Map<String, Any>> {
        TODO("Not yet implemented")
    }

    override fun logOut() {
        firebaseAuth.signOut()
    }

    override fun deleteAccount() {
        val currentUser = firebaseAuth.currentUser
        currentUser?.delete()
            ?.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("DELETE", "deleted")
                } else {
                    Log.d("DELETE", "NOT deleted")
                }
            }?.addOnFailureListener {
                Log.d("DELETE FAILURE", it.message.toString())

            }
    }
}