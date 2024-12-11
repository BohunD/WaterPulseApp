package com.waterpulse.app.auth

import androidx.activity.ComponentActivity
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.GoogleAuthProvider
import com.waterpulse.app.R
import kotlinx.coroutines.launch

class GoogleAuthHelper {
    fun signIn(activity: ComponentActivity, callback: (AuthCredential?, Throwable?) -> Unit) {
        val gso = GetGoogleIdOption.Builder()
            .setAutoSelectEnabled(false)
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(activity.getString(R.string.default_web_client_id))
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(gso)
            .build()

        val credentialManager = CredentialManager.create(activity)

        activity.lifecycleScope.launch {
            try {
                val result = credentialManager.getCredential(
                    activity,
                    request
                )
                val idToken = GoogleIdTokenCredential.createFrom(result.credential.data).idToken
                callback.invoke(getCredential(idToken), null)
            } catch (e: Exception) {
                callback.invoke(null, e)
            }
        }
    }

    private fun getCredential(idToken: String): AuthCredential {
        return GoogleAuthProvider.getCredential(idToken, null)
    }

}

