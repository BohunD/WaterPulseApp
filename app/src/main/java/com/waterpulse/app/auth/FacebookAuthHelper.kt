package com.waterpulse.app.auth

import androidx.activity.ComponentActivity
import com.facebook.AccessToken
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FacebookAuthProvider

class FacebookAuthHelper {

    private var callbackManager: CallbackManager = CallbackManager.Factory.create()

    fun signIn(activity: ComponentActivity, callback: (AuthCredential?, Throwable?) -> Unit) {
        LoginManager.getInstance()
            .registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
                override fun onSuccess(result: LoginResult) {
                    callback.invoke(getCredential(result.accessToken), null)
                }

                override fun onCancel() {
                    callback.invoke(null, Throwable("Facebook login cancelled"))
                }

                override fun onError(error: FacebookException) {
                    callback.invoke(null, error)
                }
            })
        LoginManager.getInstance()
            .logIn(activity, callbackManager, listOf("email", "public_profile"))
    }

    private fun getCredential(token: AccessToken): AuthCredential {
        return FacebookAuthProvider.getCredential(token.token)
    }

}