package com.msa.eshop.core.biometric

enum class BiometricAvailability {
    Available,
    NotEnrolled,
    NotSupported,
    HardwareUnavailable,
    TemporarilyLocked,
    Unknown
}

data class BiometricPromptConfig(
    val title: String = "ورود امن",
    val subtitle: String = "برای ورود سریع از اثر انگشت، چهره یا قفل دستگاه استفاده کنید",
    val negativeButtonText: String = "لغو",
    val allowDeviceCredential: Boolean = true
)

sealed interface BiometricAuthResult {
    data object Success : BiometricAuthResult
    data object Cancelled : BiometricAuthResult
    data class Failed(val message: String) : BiometricAuthResult
}

interface BiometricAuthenticator {
    suspend fun availability(): BiometricAvailability
    suspend fun authenticate(config: BiometricPromptConfig = BiometricPromptConfig()): BiometricAuthResult
}

expect class PlatformBiometricAuthenticator() : BiometricAuthenticator

fun BiometricAvailability.isUsable(): Boolean = this == BiometricAvailability.Available

fun BiometricAvailability.messageFa(): String = when (this) {
    BiometricAvailability.Available -> "ورود بیومتریک آماده است"
    BiometricAvailability.NotEnrolled -> "ابتدا اثر انگشت، چهره یا قفل دستگاه را در تنظیمات فعال کنید"
    BiometricAvailability.NotSupported -> "این پلتفرم یا دستگاه از ورود بیومتریک پشتیبانی نمی‌کند"
    BiometricAvailability.HardwareUnavailable -> "سخت‌افزار بیومتریک فعلاً در دسترس نیست"
    BiometricAvailability.TemporarilyLocked -> "ورود بیومتریک موقتاً قفل شده است؛ کمی بعد دوباره تلاش کنید"
    BiometricAvailability.Unknown -> "وضعیت ورود بیومتریک مشخص نیست"
}
