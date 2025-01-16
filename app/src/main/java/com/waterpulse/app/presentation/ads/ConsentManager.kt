package com.waterpulse.app.presentation.ads
import android.app.Activity
import android.util.Log
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.google.android.ump.ConsentForm
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
class ConsentManager(private val activity: Activity) {

    private val tag = "ConsentManager"
    private var consentInformation: ConsentInformation? = null
    private var consentForm: ConsentForm? = null

    suspend fun setupConsent() = suspendCancellableCoroutine<Unit> { continuation ->
        val debugSettings = ConsentDebugSettings.Builder(activity)
            .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
            .build()

        val params = ConsentRequestParameters.Builder()
            .setConsentDebugSettings(debugSettings)
            .setTagForUnderAgeOfConsent(false)
            .build()

        consentInformation = UserMessagingPlatform.getConsentInformation(activity)
        Log.e(tag, "ConsentInformation: $consentInformation")
        consentInformation?.requestConsentInfoUpdate(
            activity,
            params,
            {
                if (consentInformation?.consentStatus == ConsentInformation.ConsentStatus.OBTAINED) {
                    Log.e(tag, "Consent already obtained, no need to show form.")
                    continuation.resume(Unit)
                } else if (consentInformation?.isConsentFormAvailable == true) {
                    Log.e(tag, "Form available")
                    loadConsentForm(continuation)
                } else {
                    Log.e(tag, "Form NOT available")
                    continuation.resume(Unit)
                }
            },
            { formError ->
                Log.e(tag, "Error requesting consent info update: ${formError.message}")
                continuation.resumeWithException(Exception(formError.message))
            }
        )
    }

    private fun loadConsentForm(continuation: CancellableContinuation<Unit>) {
        UserMessagingPlatform.loadConsentForm(
            activity,
            { consentForm ->
                this.consentForm = consentForm
                if (consentInformation?.consentStatus == ConsentInformation.ConsentStatus.REQUIRED) {
                    consentForm.show(activity) {
                        if (consentInformation?.consentStatus == ConsentInformation.ConsentStatus.OBTAINED) {
                            // TODO can show ads
                        }
                        continuation.resume(Unit)
                    }
                } else {
                    continuation.resume(Unit)
                }
                Log.e(tag, "Form loaded")
            },
            { formError ->
                Log.e(tag, "Error loading consent form: ${formError.message}")
                continuation.resumeWithException(Exception(formError.message))
            }
        )
    }
}
