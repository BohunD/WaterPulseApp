package com.waterpulse.app.data.repository

import android.util.Log
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.waterpulse.app.domain.repository.AuthenticationRepository
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume

class AuthenticationRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
) : AuthenticationRepository {

    override suspend fun signInWithCredential(
        credential: AuthCredential,
    ): Result<FirebaseUser> {
        return suspendCancellableCoroutine { cont ->
            firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val user = firebaseAuth.currentUser
                        val additionalUserInfo = task.result?.additionalUserInfo
                        if (user != null && additionalUserInfo != null) {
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
                    Log.d("Failure AUTH", exception.message.toString())
                    if (cont.isActive) {
                        cont.resume(Result.failure(exception))
                    }
                }
                .addOnCanceledListener {
                    Log.d("Failure AUTH", "CANCELLED")
                    if (cont.isActive) {
                        cont.resume(Result.failure(CancellationException()))
                    }
                }
        }
    }

    override suspend fun linkWithCredential(credential: AuthCredential): Result<FirebaseUser> {
        return suspendCancellableCoroutine { cont ->
            val currentUser = firebaseAuth.currentUser
            if (currentUser != null) {
                currentUser.linkWithCredential(credential)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.d("LINK_WITH_CREDENTIAL", "success: ${task.result}")
                            val user = task.result?.user
                            if (cont.isActive) {
                                user?.let {
                                    cont.resume(Result.success(it))
                                } ?: cont.resume(Result.failure(Throwable("User is null")))
                            }
                        } else {
                            Log.w(
                                "LINK_WITH_CREDENTIAL",
                                "linkWithCredential:failure",
                                task.exception
                            )
                            if (cont.isActive) {
                                cont.resume(Result.failure(task.exception ?: Throwable("Authentication failed.")))
                            }
                        }
                    }
                    .addOnFailureListener { exception ->
                        Log.e("LINK_WITH_CREDENTIAL", "Failure: ${exception.message}")
                        if (cont.isActive) {
                            cont.resume(Result.failure(exception))
                        }
                    }
                    .addOnCanceledListener {
                        Log.e("LINK_WITH_CREDENTIAL", "Cancelled")
                        if (cont.isActive) {
                            cont.resume(Result.failure(CancellationException("Operation cancelled")))
                        }
                    }
            } else {
                Log.w("LINK_WITH_CREDENTIAL", "No current user to link with")
                if (cont.isActive) {
                    cont.resume(Result.failure(Throwable("No current user to link with")))
                }
            }
        }
    }

    override suspend fun unlink(provider: String): Result<FirebaseUser> {
        return suspendCancellableCoroutine { cont ->
            val currentUser = firebaseAuth.currentUser
            if (currentUser == null) {
                cont.resume(Result.failure(Throwable("No authenticated user found to unlink credentials.")))
                return@suspendCancellableCoroutine
            }

            val linkedProviders = currentUser.providerData.filter { it.providerId != "firebase" }
            if (linkedProviders.size <= 1) {
                cont.resume(Result.failure(Throwable("Cannot unlink provider: At least one linked provider is required.")))
                return@suspendCancellableCoroutine
            }

            currentUser.unlink(provider)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d("UNLINK", "Success: ${task.result?.user?.uid}")
                        val user = task.result?.user
                        if (user != null && cont.isActive) {
                            cont.resume(Result.success(user))
                        } else if (cont.isActive) {
                            cont.resume(Result.failure(Throwable("User is null after unlinking credentials.")))
                        }
                    } else {
                        val exception = task.exception
                        Log.w("UNLINK", "unlink:failure", exception)
                        if (cont.isActive) {
                            cont.resume(Result.failure(exception ?: Throwable("Unknown error occurred during unlinking.")))
                        }
                    }
                }
                .addOnFailureListener { exception ->
                    Log.e("UNLINK", "Failure: ${exception.message}")
                    if (cont.isActive) {
                        cont.resume(Result.failure(exception))
                    }
                }
        }
    }

    override fun logOut() {
        try {
            firebaseAuth.signOut()
            Log.d("LOG OUT", "success")
        }catch (e:Exception){
            Log.e("LOG OUT", "error: ${e.message}")
        }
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

    override fun isGoogleConnected(): Boolean {
        val currentUser = firebaseAuth.currentUser
        return currentUser?.providerData?.any { it.providerId == "google.com" } ?: false
    }

    override fun isFacebookConnected(): Boolean {
        val currentUser = firebaseAuth.currentUser
        return currentUser?.providerData?.any { it.providerId == "facebook.com" } ?: false
    }
}