package com.msa.eshop.core.biometric

import kotlin.coroutines.resume
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSError
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthentication

actual class PlatformBiometricAuthenticator actual constructor() : BiometricAuthenticator {
    @OptIn(ExperimentalForeignApi::class)
    override suspend fun availability(): BiometricAvailability = memScoped {
        val context = LAContext()
        val error = alloc<kotlinx.cinterop.ObjCObjectVar<NSError?>>()
        if (context.canEvaluatePolicy(LAPolicyDeviceOwnerAuthentication, error.ptr)) {
            BiometricAvailability.Available
        } else {
            BiometricAvailability.NotEnrolled
        }
    }

    override suspend fun authenticate(config: BiometricPromptConfig): BiometricAuthResult {
        if (!availability().isUsable()) return BiometricAuthResult.Failed(availability().messageFa())
        return suspendCancellableCoroutine { continuation ->
            val context = LAContext()
            context.evaluatePolicy(
                policy = LAPolicyDeviceOwnerAuthentication,
                localizedReason = config.subtitle
            ) { success, error ->
                if (!continuation.isActive) return@evaluatePolicy
                if (success) continuation.resume(BiometricAuthResult.Success)
                else continuation.resume(BiometricAuthResult.Failed(error?.localizedDescription ?: "ورود بیومتریک ناموفق بود"))
            }
        }
    }
}
