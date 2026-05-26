package io.zaie.cufukaifai.util

import kotlinx.datetime.LocalDate
import kotlinx.datetime.toJavaLocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Tukar [java.time.LocalDate] ke string tarikh yang diformat ikut locale pengguna.
 *
 * @param locale Locale untuk format tarikh. Default: locale semasa peranti.
 * @param gaya Gaya format tarikh. Default: [FormatStyle.MEDIUM].
 * @return String tarikh yang diformat.
 *
 * Contoh output ikut locale:
 * ```
 * val tarikh = java.time.LocalDate.of(2025, 4, 30)
 *
 * tarikh.keStringTarikh()
 * // → \"30 Apr 2025\" (ms-MY)
 * // → \"Apr 30, 2025\" (en-US)
 *
 * tarikh.keStringTarikh(gaya = FormatStyle.SHORT)  // → \"30/04/25\"
 * tarikh.keStringTarikh(gaya = FormatStyle.LONG)   // → \"30 April 2025\"
 * tarikh.keStringTarikh(gaya = FormatStyle.FULL)   // → \"Rabu, 30 April 2025\"
 * ```
 */
fun LocalDate.keStringTarikh(
    locale: Locale = Locale.getDefault(),
    gaya: FormatStyle = FormatStyle.MEDIUM,
): String = this
    .toJavaLocalDate()
    .let { javaDate ->
        DateTimeFormatter
            .ofLocalizedDate(gaya)
            .withLocale(locale)
            .format(javaDate)
    }
