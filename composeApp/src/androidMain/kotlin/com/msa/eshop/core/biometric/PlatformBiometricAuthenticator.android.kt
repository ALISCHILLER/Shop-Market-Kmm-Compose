package com.msa.eshop.core.biometric

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

object AndroidActivityProvider {
    var currentActivity: FragmentActivity? = null
}

actual class PlatformBiometricAuthenticator actual constructor() : BiometricAuthenticator {
    private val authenticators: Int
        get() = BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL

    override suspend fun availability(): BiometricAvailability {
        val activity = AndroidActivityProvider.currentActivity ?: return BiometricAvailability.HardwareUnavailable
        return when (BiometricManager.from(activity).canAuthenticate(authenticators)) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.Available
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricAvailability.NotEnrolled
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> BiometricAvailability.NotSupported
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> BiometricAvailability.HardwareUnavailable
            else -> BiometricAvailability.Unknown
        }
    }

    override suspend fun authenticate(config: BiometricPromptConfig): BiometricAuthResult {
        val activity = AndroidActivityProvider.currentActivity
            ?: return BiometricAuthResult.Failed("Activity برای نمایش پنجره ورود امن آماده نیست")
        val availability = availability()
        if (!availability.isUsable()) return BiometricAuthResult.Failed(availability.messageFa())

        return suspendCancellableCoroutine { continuation ->
            val executor = ContextCompat.getMainExecutor(activity)
            val callback = object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    if (continuation.isActive) continuation.resume(BiometricAuthResult.Success)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (!continuation.isActive) return
                    val result = when (errorCode) {
                        BiometricPrompt.ERROR_CANCELED,
                        BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                        BiometricPrompt.ERROR_USER_CANCELED -> BiometricAuthResult.Cancelled
                        BiometricPrompt.ERROR_LOCKOUT,
                        BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> BiometricAuthResult.Failed(BiometricAvailability.TemporarilyLocked.messageFa())
                        else -> BiometricAuthResult.Failed(errString.toString())
                    }
                    continuation.resume(result)
                }

                override fun onAuthenticationFailed() {
                    // The biometric was not recognized. Keep the prompt open and let the system continue.
                }
            }
            val prompt = BiometricPrompt(activity, executor, callback)
            val builder = BiometricPrompt.PromptInfo.Builder()
                .setTitle(config.title)
                .setSubtitle(config.subtitle)
                .setAllowedAuthenticators(authenticators)

            if (!config.allowDeviceCredential) builder.setNegativeButtonText(config.negativeButtonText)
            prompt.authenticate(builder.build())
            continuation.invokeOnCancellation { prompt.cancelAuthentication() }
        }
    }
}
