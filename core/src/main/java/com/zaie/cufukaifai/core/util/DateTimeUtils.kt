package com.zaie.cufukaifai.core.util

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toLocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.time.Clock

/**
 * Tukar string tarikh (format: d MMM yyyy) kepada [LocalDate].
 * Default format mengikuti apa yang digunakan oleh DatePicker.
 */
fun String.keLocalDate(
    pattern: String = "d MMM yyyy",
    locale: Locale = Locale.getDefault()
): LocalDate {
    return try {
        val formatter = DateTimeFormatter.ofPattern(pattern, locale)
        val javaDate = java.time.LocalDate.parse(this, formatter)
        LocalDate(javaDate.year, javaDate.monthValue, javaDate.dayOfMonth)
    } catch (e: Exception) {
        // Fallback ke hari ini jika gagal menggunakan java.time untuk kestabilan
        val now = java.time.LocalDate.now()
        LocalDate(now.year, now.monthValue, now.dayOfMonth)
    }
}

/**
 * Format [LocalDate] ke string mengikut gaya atau pattern tertentu.
 */
fun LocalDate.keStringTarikh(
    locale: Locale = Locale.getDefault(),
    gaya: FormatStyle? = FormatStyle.MEDIUM,
    pattern: String? = null
): String = this
    .toJavaLocalDate()
    .let { javaDate ->
        val formatter = when {
            pattern != null -> DateTimeFormatter.ofPattern(pattern, locale)
            gaya != null -> DateTimeFormatter.ofLocalizedDate(gaya).withLocale(locale)
            else -> DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
        }
        formatter.format(javaDate)
    }

/**
 * Kira baki hari dari hari ini ke tarikh sasaran.
 */
fun LocalDate.bakiHari(): Int {
    val now = java.time.LocalDate.now()
    val hariIni = LocalDate(now.year, now.monthValue, now.dayOfMonth)
    return hariIni.daysUntil(this)
}

/**
 * Semak jika tarikh sudah berlalu.
 */
fun LocalDate.sudahTamat(): Boolean = bakiHari() < 0

fun sekarang() = Clock.System.now()

fun tarikhHariIni(): LocalDate =
    sekarang().toLocalDateTime(TimeZoneContext.System.currentTimeZone()).date
