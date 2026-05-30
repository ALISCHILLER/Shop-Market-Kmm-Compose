package com.msa.eshop.core.biometric

actual class PlatformBiometricAuthenticator actual constructor() : BiometricAuthenticator {
    override suspend fun availability(): BiometricAvailability = BiometricAvailability.NotSupported
    override suspend fun authenticate(config: BiometricPromptConfig): BiometricAuthResult =
        BiometricAuthResult.Failed(BiometricAvailability.NotSupported.messageFa())
}
