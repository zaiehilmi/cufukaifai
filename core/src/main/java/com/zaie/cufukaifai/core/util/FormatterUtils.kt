package com.zaie.cufukaifai.core.util

import java.text.NumberFormat
import java.util.Locale

/**
 * Format nombor ke format Ringgit Malaysia (RM).
 * Contoh: 1234.5 -> "RM 1,234.50"
 */
fun Double?.formatRM(): String {
    val amount = this ?: 0.0
    val format = NumberFormat.getNumberInstance(Locale.forLanguageTag("ms-MY"))
    format.minimumFractionDigits = 2
    format.maximumFractionDigits = 2
    return "RM ${format.format(amount)}"
}

/**
 * Format string nombor ke format Ringgit Malaysia (RM).
 */
fun String.formatRM(): String {
    return this.bersihkanKeDouble().formatRM()
}

/**
 * Format string kod kepada nama yang lebih cantik.
 * Contoh: "PELEPASAN_CUKAI" -> "Pelepasan Cukai"
 */
fun String.formatKod(): String {
    return this.lowercase()
        .replace("_", " ")
        .split(" ")
        .joinToString(" ") {
            it.replaceFirstChar { char ->
                if (char.isLowerCase()) char.titlecase(
                    Locale.getDefault()
                ) else char.toString()
            }
        }
}

/**
 * Format float kepada string peratusan.
 * Contoh: 0.854 -> "85%"
 */
fun Float.formatPeratus(): String {
    return "${(this * 100).toInt()}%"
}

/**
 * Tukar string input (mungkin ada simbol) kepada Double yang bersih.
 */
fun String.bersihkanKeDouble(): Double {
    return this.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 0.0
}

/**
 * Format Double untuk dipaparkan dalam TextField input.
 * Membuang .0 jika ia adalah nombor bulat.
 */
fun Double?.formatInput(): String {
    if (this == null) return ""
    return if (this % 1.0 == 0.0) {
        this.toLong().toString()
    } else {
        this.toString()
    }
}
