package com.msa.eshop.core

fun Int.asRial(): String = toLong().asRial()

fun Long.asRial(): String {
    val negative = this < 0
    val raw = kotlin.math.abs(this).toString()
    val out = StringBuilder()
    raw.reversed().forEachIndexed { index, c ->
        if (index > 0 && index % 3 == 0) out.append(',')
        out.append(c)
    }
    return buildString {
        if (negative) append('-')
        append(out.reverse())
        append(" ریال")
    }
}

fun String?.orDash(): String = if (this.isNullOrBlank()) "-" else this
fun String.normalized(): String = trim().replace(Regex("\\s+"), " ")
fun String?.blankToNullSafe(): String? = this?.normalized()?.takeIf { it.isNotBlank() }

fun Int.percentLabel(): String = "$this٪"

fun Int.asCount(label: String): String = "$this $label"

fun String.initials(max: Int = 2): String =
    normalized().split(' ').filter { it.isNotBlank() }.take(max).joinToString("") { it.first().toString() }
        .ifBlank { take(max).ifBlank { "Z" } }
