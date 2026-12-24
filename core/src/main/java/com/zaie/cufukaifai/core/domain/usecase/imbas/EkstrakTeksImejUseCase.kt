package com.zaie.cufukaifai.core.domain.usecase.imbas

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.zaie.cufukaifai.core.domain.model.utils.DataError
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import org.koin.core.annotation.Factory
import java.util.Locale
import kotlin.coroutines.resume

data class HasilImbasResit(
    val vendor: String? = null,
    val amaun: String? = null,
    val tarikh: LocalDate? = null,
    val teksPenuh: String = "",
)

data class HasilImbasSlipGaji(
    val gajiKasar: String? = null,
    val kwsp: String? = null,
    val socso: String? = null,
    val pcb: String? = null,
    val teksPenuh: String = "",
)

@Factory
class EkstrakTeksImejUseCase(
    private val context: Context,
) {
    private val tag = "EkstrakTeksImejUseCase"

    suspend fun imbasResit(uri: Uri): Resource<HasilImbasResit> = withContext(Dispatchers.IO) {
        val teks = bacaTeksDariUri(uri)
            ?: return@withContext Resource.Error(DataError.Network("Tidak dapat membaca teks daripada gambar."))
        Resource.Success(parseResitTeks(teks))
    }

    suspend fun imbasSlipGaji(uri: Uri): Resource<HasilImbasSlipGaji> = withContext(Dispatchers.IO) {
        val teks = bacaTeksDariUri(uri)
            ?: return@withContext Resource.Error(DataError.Network("Tidak dapat membaca teks daripada gambar slip."))
        Resource.Success(parseSlipGajiTeks(teks))
    }

    private suspend fun bacaTeksDariUri(uri: Uri): String? {
        return try {
            val image = InputImage.fromFilePath(context, uri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            try {
                suspendCancellableCoroutine { cont ->
                    recognizer.process(image)
                        .addOnSuccessListener { visionText ->
                            if (cont.isActive) cont.resume(visionText.text)
                        }
                        .addOnFailureListener { e ->
                            Log.w(tag, "ML Kit OCR gagal: ${e.message}")
                            if (cont.isActive) cont.resume(null)
                        }
                        .addOnCanceledListener {
                            if (cont.isActive) cont.resume(null)
                        }
                }
            } finally {
                recognizer.close()
            }
        } catch (e: Exception) {
            Log.w(tag, "Gagal memuatkan imej untuk OCR: ${e.message}")
            null
        }
    }

    companion object {
        private val AMOUNT_REGEX = Regex("""(?:RM\s*)?(\d{1,3}(?:,\d{3})*\.\d{2}|\d+\.\d{2})""", RegexOption.IGNORE_CASE)
        private val DATE_DMY_REGEX = Regex("""\b(\d{1,2})[/.\-](\d{1,2})[/.\-](\d{2,4})\b""")
        private val DATE_YMD_REGEX = Regex("""\b(20\d{2})[/.\-](\d{1,2})[/.\-](\d{1,2})\b""")
        private val DATE_TEXT_REGEX = Regex(
            """\b(\d{1,2})\s+(jan|feb|mac|mar|apr|mei|may|jun|jul|ogo|aug|sep|okt|oct|nov|dis|dec)[a-z]*\s+(20\d{2}|\d{2})\b""",
            RegexOption.IGNORE_CASE
        )

        private val VENDOR_SKIP_WORDS = listOf(
            "TAX INVOICE", "INVOICE", "RECEIPT", "RESIT", "OFFICIAL RECEIPT",
            "CASH BILL", "BIL TUNAI", "WELCOME", "SELAMAT DATANG", "COPY", "SALINAN",
            "SIMPLIFIED TAX", "GST", "SST", "TEL:", "FAX:", "NO."
        )

        private val TOTAL_KEYWORDS = listOf(
            "GRAND TOTAL", "TOTAL AMOUNT", "JUMLAH BESAR", "NET TOTAL",
            "TOTAL DUE", "AMOUNT DUE", "TOTAL PAYABLE", "JUMLAH PERLU DIBAYAR",
            "JUMLAH BAYARAN", "JUMLAH", "TOTAL", "BAYARAN", "AMOUNT"
        )

        fun parseResitTeks(teks: String): HasilImbasResit {
            val lines = teks.lines().map { it.trim() }.filter { it.isNotBlank() }
            if (lines.isEmpty()) return HasilImbasResit(teksPenuh = teks)

            val vendor = ekstrakVendor(lines)
            val amaun = ekstrakAmaunResit(lines)
            val tarikh = ekstrakTarikh(teks)

            return HasilImbasResit(
                vendor = vendor,
                amaun = amaun,
                tarikh = tarikh,
                teksPenuh = teks,
            )
        }

        fun parseSlipGajiTeks(teks: String): HasilImbasSlipGaji {
            val lines = teks.lines().map { it.trim() }.filter { it.isNotBlank() }
            if (lines.isEmpty()) return HasilImbasSlipGaji(teksPenuh = teks)

            val gajiKasar = cariNilaiSelepasKataKunci(
                lines,
                listOf("GROSS PAY", "GROSS SALARY", "GAJI KASAR", "TOTAL EARNINGS", "JUMLAH PENDAPATAN", "BASIC SALARY", "GAJI POKOK")
            )
            val kwsp = cariNilaiSelepasKataKunci(
                lines,
                listOf("EMPLOYEE EPF", "EPF EMPLOYEE", "KWSP PEKERJA", "EPF", "KWSP"),
                excludeWords = listOf("EMPLOYER", "MAJIKAN")
            )
            val socsoVal = cariNilaiSelepasKataKunci(
                lines,
                listOf("SOCSO", "PERKESO")
            )
            val eisVal = cariNilaiSelepasKataKunci(
                lines,
                listOf("EIS", "SIP")
            )
            val socsoGabung = when {
                socsoVal != null && eisVal != null && socsoVal != eisVal -> socsoVal + eisVal
                socsoVal != null -> socsoVal
                eisVal != null -> eisVal
                else -> null
            }
            val pcb = cariNilaiSelepasKataKunci(
                lines,
                listOf("PCB", "MTD", "INCOME TAX", "CUKAI PENDAPATAN", "POTONGAN CUKAI")
            )

            return HasilImbasSlipGaji(
                gajiKasar = gajiKasar?.let(::formatAmaun),
                kwsp = kwsp?.let(::formatAmaun),
                socso = socsoGabung?.let(::formatAmaun),
                pcb = pcb?.let(::formatAmaun),
                teksPenuh = teks,
            )
        }

        private fun ekstrakVendor(lines: List<String>): String? {
            return lines.take(6).firstOrNull { line ->
                val upper = line.uppercase()
                val hasLetters = line.any { it.isLetter() }
                val tooShort = line.length < 3
                val looksLikeDate = DATE_DMY_REGEX.containsMatchIn(line) || DATE_YMD_REGEX.containsMatchIn(line)
                val looksLikePhone = line.count { it.isDigit() } >= 8
                val isSkip = VENDOR_SKIP_WORDS.any { upper == it || upper.startsWith("$it ") || upper.startsWith("$it:") }
                hasLetters && !tooShort && !looksLikeDate && !looksLikePhone && !isSkip
            }
        }

        private fun ekstrakAmaunResit(lines: List<String>): String? {
            // Utamakan baris yang mengandungi kata kunci jumlah
            for (keyword in TOTAL_KEYWORDS) {
                for (i in lines.indices.reversed()) {
                    val upper = lines[i].uppercase()
                    if (keyword in upper && "SUBTOTAL" !in upper && "SUB TOTAL" !in upper) {
                        val onSameLine = ekstrakSemuaAmaun(lines[i]).maxOrNull()
                        if (onSameLine != null && onSameLine > 0.0) {
                            return formatAmaun(onSameLine)
                        }
                        val nextLine = lines.getOrNull(i + 1)
                        val onNextLine = nextLine?.let { ekstrakSemuaAmaun(it).maxOrNull() }
                        if (onNextLine != null && onNextLine > 0.0) {
                            return formatAmaun(onNextLine)
                        }
                    }
                }
            }

            // Fallback: amaun terbesar yang sah dalam resit
            val semuaAmaun = lines.flatMap { ekstrakSemuaAmaun(it) }.filter { it > 0.0 }
            return semuaAmaun.maxOrNull()?.let(::formatAmaun)
        }

        private fun cariNilaiSelepasKataKunci(
            lines: List<String>,
            keywords: List<String>,
            excludeWords: List<String> = emptyList(),
        ): Double? {
            for (keyword in keywords) {
                for (i in lines.indices) {
                    val upper = lines[i].uppercase()
                    if (keyword in upper && excludeWords.none { it in upper }) {
                        val sameLine = ekstrakSemuaAmaun(lines[i]).firstOrNull { it > 0.0 }
                        if (sameLine != null) return sameLine
                        val nextLine = lines.getOrNull(i + 1)?.let { ekstrakSemuaAmaun(it).firstOrNull { v -> v > 0.0 } }
                        if (nextLine != null) return nextLine
                    }
                }
            }
            return null
        }

        private fun ekstrakSemuaAmaun(text: String): List<Double> {
            return AMOUNT_REGEX.findAll(text).mapNotNull { match ->
                match.groupValues[1].replace(",", "").toDoubleOrNull()
            }.toList()
        }

        private fun ekstrakTarikh(text: String): LocalDate? {
            DATE_YMD_REGEX.find(text)?.let { m ->
                val y = m.groupValues[1].toIntOrNull()
                val mo = m.groupValues[2].toIntOrNull()
                val d = m.groupValues[3].toIntOrNull()
                ciptaTarikhSah(y, mo, d)?.let { return it }
            }

            DATE_DMY_REGEX.find(text)?.let { m ->
                val d = m.groupValues[1].toIntOrNull()
                val mo = m.groupValues[2].toIntOrNull()
                val rawY = m.groupValues[3].toIntOrNull()
                val y = rawY?.let { if (it < 100) 2000 + it else it }
                ciptaTarikhSah(y, mo, d)?.let { return it }
            }

            DATE_TEXT_REGEX.find(text)?.let { m ->
                val d = m.groupValues[1].toIntOrNull()
                val mo = parseBulan(m.groupValues[2])
                val rawY = m.groupValues[3].toIntOrNull()
                val y = rawY?.let { if (it < 100) 2000 + it else it }
                ciptaTarikhSah(y, mo, d)?.let { return it }
            }

            return null
        }

        private fun parseBulan(kod: String): Int? = when (kod.lowercase().take(3)) {
            "jan" -> 1
            "feb" -> 2
            "mac", "mar" -> 3
            "apr" -> 4
            "mei", "may" -> 5
            "jun" -> 6
            "jul" -> 7
            "ogo", "aug" -> 8
            "sep" -> 9
            "okt", "oct" -> 10
            "nov" -> 11
            "dis", "dec" -> 12
            else -> null
        }

        private fun ciptaTarikhSah(year: Int?, month: Int?, day: Int?): LocalDate? {
            if (year == null || month == null || day == null) return null
            if (year !in 2000..2100 || month !in 1..12 || day !in 1..31) return null
            return try {
                LocalDate(year, month, day)
            } catch (_: Exception) {
                null
            }
        }

        private fun formatAmaun(value: Double): String =
            String.format(Locale.US, "%.2f", value)
    }
}
