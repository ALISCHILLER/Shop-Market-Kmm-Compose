package com.msa.eshop.core

object Validators {
    private val isoDate = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun required(value: String, label: String): String? =
        if (value.isBlank()) "$label را وارد کنید" else null

    fun positiveInt(value: String, label: String): String? = when {
        value.isBlank() -> "$label را وارد کنید"
        value.toIntOrNull() == null -> "$label باید عددی باشد"
        value.toInt() <= 0 -> "$label باید بزرگ‌تر از صفر باشد"
        else -> null
    }

    fun optionalPhone(value: String, label: String = "شماره تماس"): String? = when {
        value.isBlank() -> null
        value.any { !it.isDigit() && it != '+' && it != '-' && it != ' ' } -> "$label معتبر نیست"
        value.count { it.isDigit() } < 8 -> "$label کوتاه است"
        else -> null
    }

    fun isoDate(value: String, label: String): String? = when {
        value.isBlank() -> "$label را وارد کنید"
        !isoDate.matches(value) -> "$label باید با فرمت YYYY-MM-DD باشد"
        else -> null
    }

    fun passwordChange(old: String, new: String, confirm: String): String? =
        when {
            old.isBlank() -> "رمز فعلی را وارد کنید"
            new.length < 6 -> "رمز جدید باید حداقل ۶ کاراکتر باشد"
            new.any(Char::isWhitespace) -> "رمز جدید نباید فاصله داشته باشد"
            new != confirm -> "تکرار رمز جدید یکسان نیست"
            else -> null
        }
}
