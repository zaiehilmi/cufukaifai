package io.zaie.cufukaifai.util

import java.text.NumberFormat
import java.util.Locale


fun Double.formatRM(): String {
    val locale = Locale.forLanguageTag("ms-MY")
    val format = NumberFormat.getNumberInstance(locale)
    format.minimumFractionDigits = 2
    format.maximumFractionDigits = 2
    return "RM ${format.format(this)}"
}

