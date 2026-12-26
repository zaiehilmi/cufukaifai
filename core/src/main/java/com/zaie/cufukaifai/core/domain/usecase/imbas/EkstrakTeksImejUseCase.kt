package com.zaie.cufukaifai.core.domain.usecase.imbas

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.zaie.cufukaifai.core.domain.model.utils.DataError
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import org.koin.core.annotation.Factory
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class MedanResit {
    VENDOR,
    AMAUN,
    TARIKH,
    NOTA,
}

enum class MedanSlipGaji {
    GAJI_KASAR,
    KWSP,
    SOCSO_EIS,
    PCB,
}

data class BlokTeksImbas(
    val id: Int,
    val teks: String,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
)

data class HasilImbasResit(
    val vendor: String? = null,
    val amaun: String? = null,
    val tarikh: LocalDate? = null,
    val nota: String? = null,
    val teksPenuh: String = "",
    val blokTeks: List<BlokTeksImbas> = emptyList(),
    val lebarImej: Int = 0,
    val tinggiImej: Int = 0,
    val tagAwal: Map<MedanResit, List<Int>> = emptyMap(),
)

data class HasilImbasSlipGaji(
    val bulan: Int? = null,
    val gajiKasar: String? = null,
    val kwsp: String? = null,
    val socso: String? = null,
    val pcb: String? = null,
    val teksPenuh: String = "",
    val blokTeks: List<BlokTeksImbas> = emptyList(),
    val lebarImej: Int = 0,
    val tinggiImej: Int = 0,
    val tagAwal: Map<MedanSlipGaji, List<Int>> = emptyMap(),
    val pratontonFailPath: String? = null,
)

@Factory
class EkstrakTeksImejUseCase(
    private val context: Context,
) {
    private val tag = "EkstrakTeksImejUseCase"

    suspend fun imbasResit(uri: Uri): Resource<HasilImbasResit> = withContext(Dispatchers.IO) {
        val bacaan = bacaImbasanDariUri(uri)
            ?: return@withContext Resource.Error(DataError.Network("Tidak dapat membaca teks daripada gambar."))
        val parsed = parseResitTeks(bacaan.teks)
        val tagAwal = padankanTagAwal(
            blokTeks = bacaan.blokTeks,
            vendor = parsed.vendor,
            amaun = parsed.amaun,
            tarikh = parsed.tarikh,
        )
        Resource.Success(
            parsed.copy(
                blokTeks = bacaan.blokTeks,
                lebarImej = bacaan.lebarImej,
                tinggiImej = bacaan.tinggiImej,
                tagAwal = tagAwal,
            )
        )
    }

    suspend fun imbasSlipGaji(uri: Uri): Resource<HasilImbasSlipGaji> = withContext(Dispatchers.IO) {
        val bacaan = bacaImbasanDariUri(uri, simpanPratontonPdf = true)
            ?: return@withContext Resource.Error(DataError.Network("Tidak dapat membaca teks daripada dokumen slip."))
        val butiran = parseSlipGajiTerperinci(bacaan.teks)
        val tagAwal = padankanTagAwalSlip(
            blokTeks = bacaan.blokTeks,
            gajiKasar = butiran.hasil.gajiKasar,
            kwsp = butiran.hasil.kwsp,
            socso = butiran.socsoAsing,
            eis = butiran.eisAsing,
            pcb = butiran.hasil.pcb,
        )
        Resource.Success(
            butiran.hasil.copy(
                blokTeks = bacaan.blokTeks,
                lebarImej = bacaan.lebarImej,
                tinggiImej = bacaan.tinggiImej,
                tagAwal = tagAwal,
                pratontonFailPath = bacaan.pratontonFailPath,
            )
        )
    }

    private data class HasilBacaImej(
        val teks: String,
        val blokTeks: List<BlokTeksImbas>,
        val lebarImej: Int,
        val tinggiImej: Int,
        val pratontonFailPath: String? = null,
    )

    private suspend fun bacaImbasanDariUri(
        uri: Uri,
        simpanPratontonPdf: Boolean = false,
    ): HasilBacaImej? {
        var bitmap: Bitmap? = null
        var recognizer: com.google.mlkit.vision.text.TextRecognizer? = null
        var prosesDimulakan = false
        return try {
            val isPdf = adalahDokumenPdf(uri)
            val loadedBitmap = muatBitmapDariUri(uri, isPdf) ?: return null
            bitmap = loadedBitmap
            val pratontonPath = if (simpanPratontonPdf && isPdf) {
                simpanPratontonSementara(loadedBitmap)
            } else {
                null
            }
            val lebarImej = loadedBitmap.width
            val tinggiImej = loadedBitmap.height
            val image = InputImage.fromBitmap(loadedBitmap, 0)
            val client = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            recognizer = client
            suspendCancellableCoroutine { cont ->
                prosesDimulakan = true
                client.process(image)
                    .addOnSuccessListener { visionText ->
                        val allLines = visionText.textBlocks.flatMap { it.lines }
                        val baris = allLines.mapNotNull { line ->
                            val box = line.boundingBox ?: return@mapNotNull null
                            if (line.text.isBlank()) return@mapNotNull null
                            BarisTeks(
                                teks = line.text.trim(),
                                left = box.left,
                                top = box.top,
                                right = box.right,
                                bottom = box.bottom,
                                angle = line.angle,
                            )
                        }
                        val segmenMentah = visionText.textBlocks.flatMap { block ->
                            val barisDalamBlok = block.lines.mapNotNull { line ->
                                val lineBox = line.boundingBox ?: return@mapNotNull null
                                if (line.text.isBlank()) return@mapNotNull null
                                val elemen = line.elements.mapNotNull { el ->
                                    val elBox = el.boundingBox ?: return@mapNotNull null
                                    if (el.text.isBlank()) return@mapNotNull null
                                    ElemenTeks(
                                        teks = el.text.trim(),
                                        left = elBox.left,
                                        top = elBox.top,
                                        right = elBox.right,
                                        bottom = elBox.bottom,
                                    )
                                }
                                if (elemen.isNotEmpty()) {
                                    pecahkanElemenKepadaSegmen(elemen, lineBox.height())
                                } else {
                                    listOf(
                                        ElemenTeks(
                                            teks = line.text.trim(),
                                            left = lineBox.left,
                                            top = lineBox.top,
                                            right = lineBox.right,
                                            bottom = lineBox.bottom,
                                        )
                                    )
                                }
                            }
                            gabungBarisPerenggan(barisDalamBlok)
                        }
                        val w = lebarImej.coerceAtLeast(1).toFloat()
                        val h = tinggiImej.coerceAtLeast(1).toFloat()
                        val blokTeks = segmenMentah
                            .sortedWith(compareBy<ElemenTeks> { it.top }.thenBy { it.left })
                            .mapIndexed { index, seg ->
                                BlokTeksImbas(
                                    id = index,
                                    teks = seg.teks,
                                    left = (seg.left / w).coerceIn(0f, 1f),
                                    top = (seg.top / h).coerceIn(0f, 1f),
                                    right = (seg.right / w).coerceIn(0f, 1f),
                                    bottom = (seg.bottom / h).coerceIn(0f, 1f),
                                )
                            }
                        val teks = if (baris.isNotEmpty()) susunBarisVisual(baris) else visionText.text
                        if (cont.isActive) {
                            cont.resume(
                                HasilBacaImej(
                                    teks = teks,
                                    blokTeks = blokTeks,
                                    lebarImej = lebarImej,
                                    tinggiImej = tinggiImej,
                                    pratontonFailPath = pratontonPath,
                                )
                            )
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.w(tag, "ML Kit OCR gagal: ${e.message}", e)
                        if (cont.isActive) cont.resume(null)
                    }
                    .addOnCanceledListener {
                        if (cont.isActive) cont.resume(null)
                    }
                    .addOnCompleteListener {
                        client.close()
                        loadedBitmap.recycle()
                    }
            }
        } catch (t: Throwable) {
            if (!prosesDimulakan) {
                recognizer?.close()
                bitmap?.recycle()
            }
            if (t is CancellationException) throw t
            Log.e(tag, "Gagal memuatkan atau memproses imej untuk OCR: ${t.message}", t)
            null
        }
    }

    private fun adalahDokumenPdf(uri: Uri): Boolean {
        val mimeType = context.contentResolver.getType(uri)
        return mimeType == "application/pdf" ||
            uri.toString().lowercase(Locale.ROOT).substringBefore("?").endsWith(".pdf")
    }

    private fun muatBitmapDariUri(uri: Uri, isPdf: Boolean): Bitmap? =
        if (isPdf) {
            renderHalamanPertamaPdf(uri)
        } else {
            decodeImejDenganImageDecoder(uri)
        }

    private fun simpanPratontonSementara(bitmap: Bitmap): String? = try {
        val cacheDir = context.cacheDir
        cacheDir.listFiles()
            ?.filter { it.name.startsWith("ocr_preview_slip_") && it.name.endsWith(".jpg") }
            ?.forEach { it.delete() }
        val fail = File(cacheDir, "ocr_preview_slip_${System.currentTimeMillis()}.jpg")
        FileOutputStream(fail).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        fail.absolutePath
    } catch (e: Exception) {
        Log.w(tag, "Gagal menyimpan pratonton PDF sementara: ${e.message}")
        null
    }

    private fun renderHalamanPertamaPdf(uri: Uri): Bitmap? {
        val pfd = context.contentResolver.openFileDescriptor(uri, "r") ?: return null
        return pfd.use { descriptor ->
            PdfRenderer(descriptor).use { renderer ->
                if (renderer.pageCount <= 0) return null
                renderer.openPage(0).use { page ->
                    val maxSisiAsal = maxOf(page.width, page.height).coerceAtLeast(1)
                    val skala = MAX_OCR_DIMENSION.toFloat() / maxSisiAsal.toFloat()
                    val targetWidth = (page.width * skala).roundToInt().coerceAtLeast(1)
                    val targetHeight = (page.height * skala).roundToInt().coerceAtLeast(1)
                    val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                    Canvas(bitmap).drawColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmap
                }
            }
        }
    }

    private fun decodeImejDenganImageDecoder(uri: Uri): Bitmap {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val lebar = info.size.width
            val tinggi = info.size.height
            val maxSisi = maxOf(lebar, tinggi)
            if (maxSisi > MAX_OCR_DIMENSION) {
                val skala = MAX_OCR_DIMENSION.toFloat() / maxSisi.toFloat()
                decoder.setTargetSize(
                    (lebar * skala).roundToInt().coerceAtLeast(1),
                    (tinggi * skala).roundToInt().coerceAtLeast(1),
                )
            }
        }
    }

    companion object {
        private const val MAX_OCR_DIMENSION = 2048

        private val AMOUNT_REGEX = Regex(
            """(?:(?:RM|MYR)\s*)?(\d{1,3}(?:,\d{3})+|\d+)\s*[.,]\s*(\d{2})(?!\d)""",
            RegexOption.IGNORE_CASE,
        )
        private val AMOUNT_FALLBACK_REGEX = Regex(
            """(?:(?:RM|MYR)\s*)?(\d{1,3}(?:,\d{3})+|\d+)(?:\.(\d{1,2}))?(?!\d)""",
            RegexOption.IGNORE_CASE,
        )
        private val PERCENT_REGEX = Regex("""\b\d+(?:\.\d+)?\s*%""")
        private val DATE_YMD_REGEX = Regex("""\b(20\d{2})\s*[/.\-]\s*(\d{1,2})\s*[/.\-]\s*(\d{1,2})\b""")
        private val DATE_DMY_REGEX = Regex("""\b(\d{1,2})\s*[/.\-]\s*(\d{1,2})\s*[/.\-]\s*(20\d{2}|\d{2})\b""")
        private val DATE_TEXT_DMY_REGEX = Regex(
            """\b(\d{1,2})[\s/\-]+(jan|feb|mac|mar|apr|mei|may|jun|jul|ogo|aug|sep|okt|oct|nov|dis|dec)[a-z]*[,\s/\-]+(20\d{2}|\d{2})\b""",
            RegexOption.IGNORE_CASE,
        )
        private val DATE_TEXT_MDY_REGEX = Regex(
            """\b(jan|feb|mac|mar|apr|mei|may|jun|jul|ogo|aug|sep|okt|oct|nov|dis|dec)[a-z]*[\s/\-]+(\d{1,2})[,\s/\-]+(20\d{2}|\d{2})\b""",
            RegexOption.IGNORE_CASE,
        )
        private val TIME_OR_STATUS_REGEX = Regex("""^(?:\d{1,2}:\d{2}(?::\d{2})?(?:\s*[AP]M)?|\d{1,3}%|5G|4G|3G|LTE|WIFI)$""", RegexOption.IGNORE_CASE)

        private val VENDOR_SKIP_WORDS = listOf(
            "TAX INVOICE", "INVOICE", "INVOIS CUKAI", "INVOIS", "E-INVOICE",
            "OFFICIAL RECEIPT", "RESIT RASMI", "TRANSACTION RECEIPT", "PAYMENT RECEIPT",
            "PAYMENT SUCCESSFUL", "E-RECEIPT", "RECEIPT", "RESIT",
            "CASH BILL", "BIL TUNAI", "WELCOME", "SELAMAT DATANG",
            "THANK YOU", "TERIMA KASIH", "COPY", "SALINAN",
            "SIMPLIFIED TAX", "GST", "SST", "TEL:", "FAX:", "NO.",
            "DATE", "TARIKH", "TIME", "MASA",
            "CLICK TO", "TAP TO", "SEND", "SHARE", "DOWNLOAD", "PRINT",
            "BACK", "CLOSE", "DONE", "SAVE", "VIEW",
            "RECEIPT DETAILS", "TRANSACTION DETAILS", "ORDER DETAILS", "PAYMENT DETAILS",
            "COMPLETED", "SUCCESSFUL", "BERJAYA", "BUYER", "CUSTOMER", "PAGE ",
        )

        private val VENDOR_PRIMARY_LABELS = listOf(
            "SELLER SHOP NAME", "SHOP NAME", "STORE NAME", "MERCHANT NAME",
            "NAMA KEDAI", "NAMA PENJUAL", "NAMA PEDAGANG", "SELLER NAME",
            "SUPPLIER NAME", "NAMA PEMBEKAL", "PAID TO", "PAY TO",
            "BILLED BY", "SOLD BY", "MERCHANT", "BILLER",
            "PENJUAL", "PEMBEKAL", "VENDOR",
        )

        private val VENDOR_SECONDARY_LABELS = listOf(
            "ISSUER NAME", "ISSUED BY", "COMPANY NAME", "NAMA SYARIKAT",
        )

        private val VENDOR_ADJACENT_LABELS = listOf(
            "ORDER NUMBER", "ORDER NO", "ORDER ID",
            "INVOICE NO", "INVOICE DATE", "INVOICE CURRENCY",
            "RECEIPT NO", "REF NO", "REFERENCE", "TRANSACTION ID",
            "DATE", "TARIKH",
        )

        private val BUSINESS_NAME_KEYWORDS = listOf(
            "SDN BHD", "SDN. BHD.", "BERHAD", "BHD", "ENTERPRISE", "TRADING",
            "KLINIK", "CLINIC", "HOSPITAL", "FARMASI", "PHARMACY",
            "OPTICAL", "OPTOMETRI", "DENTAL", "PERGIGIAN", "BOOKSTORE",
            "HYPERMARKET", "SUPERMARKET", "MINIMARKET", "STORE", "MART",
            "CENTRE", "CENTER", "SPORTS", "RESTORAN", "RESTAURANT",
            "CAFE", "BAKERY", "HARDWARE", "HOLDINGS", "SERVICES", "SOLUTIONS",
        )

        private val ADDRESS_WORDS = listOf(
            "JALAN", "JLN", "LOT ", "LEVEL ", "TINGKAT", "TAMAN", "KAWASAN", "BANDAR",
        )

        private val BUYER_WORDS = listOf(
            "BUYER", "CUSTOMER", "PEMBELI", "PELANGGAN",
        )

        private val PROSE_SKIP_WORDS = listOf(
            "HTTP", "WWW.", "THIS DOCUMENT", "COMPLIANCE", "TERMS OF SERVICE",
        )

        private val DATE_LABEL_KEYWORDS = listOf(
            "INVOICE DATE", "TARIKH INVOIS", "PAYMENT DATE",
            "TRANSACTION DATE", "RECEIPT DATE", "DATE", "TARIKH", "ISSUED", "PAID ON",
        )

        private val CELL_SPLIT_REGEX = Regex("""\s{2,}""")

        private val TOTAL_KEYWORDS = listOf(
            "GRAND TOTAL", "TOTAL AMOUNT", "JUMLAH BESAR", "JUMLAH KESELURUHAN",
            "JUMLAH DIBAYAR", "JUMLAH PERLU DIBAYAR", "JUMLAH BAYARAN", "AMAUN DIBAYAR",
            "TOTAL PAID", "AMOUNT PAID", "PAID AMOUNT", "TOTAL PAYABLE",
            "AMOUNT DUE", "TOTAL DUE", "NET TOTAL", "NETT TOTAL", "NET AMOUNT",
            "ORDER TOTAL", "BILL TOTAL", "INVOICE TOTAL", "PAYMENT TOTAL",
            "FINAL TOTAL", "TOTAL INCL", "TOTAL (RM)", "TOTAL RM", "TOTAL MYR",
            "JUMLAH", "TOTAL", "BAYARAN", "AMAUN", "AMOUNT", "NETT",
        )

        private val TOTAL_IGNORE_WORDS = listOf(
            "SUBTOTAL", "SUB TOTAL", "SUB-TOTAL",
            "TOTAL QTY", "TOTAL ITEM", "TOTAL UNIT",
            "TOTAL DISCOUNT", "TOTAL SAVING",
            "TOTAL TAX", "TOTAL SST", "TOTAL GST",
            "CHANGE", "BAKI",
            "UNIT PRICE", "QUANTITY", "DESCRIPTION",
            "TAX TYPE", "TAX RATE",
            "TOTAL EXCLUDING", "EXCL.DISC", "EXCL. DISC", "EXCLUDING DISC",
        )

        private val NEXT_LINE_EXCL_DISC_WORDS = listOf(
            "EXCL.DISC", "EXCL. DISC", "EXCLUDING DISC",
        )

        private val SUBTOTAL_KEYWORDS = listOf(
            "SUB TOTAL", "SUBTOTAL", "SUB-TOTAL",
        )

        private val FALLBACK_IGNORE_WORDS = listOf(
            "CASH", "TUNAI", "TENDERED", "CHANGE", "BAKI",
        )

        private val SLIP_EMPLOYER_EXCLUDE = listOf("EMPLOYER", "MAJIKAN")
        private val SLIP_YTD_EXCLUDE = listOf(
            "YTD", "YEAR TO DATE", "CUMULATIVE", "ACCUMULATED", "TERKUMPUL",
        )
        private val SLIP_EMPLOYER_EXTENDED_EXCLUDE = SLIP_EMPLOYER_EXCLUDE + SLIP_YTD_EXCLUDE + listOf(
            "(ER)", "EPF ER", "SOCSO ER", "EIS ER", "KWSP ER", "PERKESO ER", "SIP ER",
        )
        private val SLIP_GROSS_EXCLUDE = SLIP_YTD_EXCLUDE
        private val SLIP_GROSS_KEYWORDS = listOf(
            "GROSS PAY", "GROSS SALARY", "TOTAL GROSS", "GAJI KASAR", "TOTAL EARNINGS",
            "JUMLAH PENDAPATAN", "JUMLAH GAJI", "TOTAL INCOME", "PENDAPATAN KASAR",
            "BASIC SALARY", "BASIC PAY", "GAJI POKOK", "GAJI ASAS",
        )
        private val SLIP_KWSP_KEYWORDS = listOf(
            "EMPLOYEE EPF", "EPF EMPLOYEE", "EPF (EMPLOYEE)", "KWSP (PEKERJA)",
            "KWSP PEKERJA", "EPF EE", "KWSP EE", "EPF", "KWSP",
        )
        private val SLIP_SOCSO_KEYWORDS = listOf(
            "EMPLOYEE SOCSO", "SOCSO EMPLOYEE", "SOCSO PEKERJA", "PERKESO PEKERJA",
            "SOCSO EE", "SOCSO", "PERKESO",
        )
        private val SLIP_EIS_KEYWORDS = listOf(
            "EMPLOYEE EIS", "EIS EMPLOYEE", "EIS PEKERJA", "SIP PEKERJA",
            "EIS EE", "EIS", "SIP",
        )
        private val SLIP_PCB_KEYWORDS = listOf(
            "PCB / MTD", "PCB/MTD", "MONTHLY TAX DEDUCTION", "POTONGAN CUKAI BERJADUAL",
            "CP39", "PCB", "MTD", "INCOME TAX", "CUKAI PENDAPATAN", "POTONGAN CUKAI",
        )
        private val SLIP_PERIOD_KEYWORDS = listOf(
            "PAYSLIP", "PAY SLIP", "SLIP GAJI", "PENYATA GAJI", "PAY PERIOD",
            "SALARY FOR", "FOR THE MONTH", "MONTH OF", "TEMPOH", "GAJI BULAN",
            "BULAN", "PAY DATE", "PAYMENT DATE", "PAYROLL",
        )
        private val SLIP_NON_PERIOD_DATE_WORDS = listOf(
            "JOIN", "HIRE", "BIRTH", "D.O.B", "DOB", "LAHIR", "LANTIKAN", "COMMENCE",
        )
        private val MONTH_YEAR_TEXT_REGEX = Regex(
            """\b(jan|feb|mac|mar|apr|mei|may|jun|jul|ogo|aug|sep|okt|oct|nov|dis|dec)[a-z]*[\s/\-,]+(20\d{2})\b""",
            RegexOption.IGNORE_CASE,
        )
        private val YEAR_MONTH_TEXT_REGEX = Regex(
            """\b(20\d{2})[\s/\-]+(jan|feb|mac|mar|apr|mei|may|jun|jul|ogo|aug|sep|okt|oct|nov|dis|dec)[a-z]*\b""",
            RegexOption.IGNORE_CASE,
        )
        private val MONTH_YEAR_NUM_REGEX = Regex("""\b(0?[1-9]|1[0-2])[/\-](20\d{2})\b""")
        private val YEAR_MONTH_NUM_REGEX = Regex("""\b(20\d{2})[/\-](0?[1-9]|1[0-2])\b""")

        private data class ButiranParseSlip(
            val hasil: HasilImbasSlipGaji,
            val socsoAsing: String? = null,
            val eisAsing: String? = null,
        )

        internal data class ElemenTeks(
            val teks: String,
            val left: Int,
            val top: Int,
            val right: Int,
            val bottom: Int,
        )

        internal data class BarisTeks(
            val teks: String,
            val left: Int,
            val top: Int,
            val right: Int,
            val bottom: Int,
            val angle: Float = 0f,
        )

        fun gabungTeksBerbaris(bahagian: List<String>): String {
            var hasil = ""
            for (item in bahagian) {
                val bersih = item.trim()
                if (bersih.isEmpty()) continue
                hasil = when {
                    hasil.isEmpty() -> bersih
                    hasil.endsWith("-") -> "$hasil$bersih"
                    else -> "$hasil $bersih"
                }
            }
            return hasil
        }

        internal fun gabungBarisPerenggan(barisDalamBlok: List<List<ElemenTeks>>): List<ElemenTeks> {
            if (barisDalamBlok.isEmpty()) return emptyList()
            val tersusun = barisDalamBlok
                .filter { it.isNotEmpty() }
                .sortedBy { it.minOf { seg -> seg.top } }

            val hasil = mutableListOf<ElemenTeks>()
            var i = 0
            while (i < tersusun.size) {
                val barisSemasa = tersusun[i]
                if (barisSemasa.size != 1 || adalahBarisTersendiriUntukPerenggan(barisSemasa[0].teks)) {
                    hasil.addAll(barisSemasa)
                    i++
                    continue
                }

                var gabungan = barisSemasa[0]
                var barisAkhir = barisSemasa[0]
                var j = i + 1
                while (j < tersusun.size) {
                    val barisBerikut = tersusun[j]
                    if (barisBerikut.size != 1) break
                    val calon = barisBerikut[0]
                    if (!bolehGabungBaris(barisAkhir, calon)) break

                    gabungan = ElemenTeks(
                        teks = gabungTeksBerbaris(listOf(gabungan.teks, calon.teks)),
                        left = minOf(gabungan.left, calon.left),
                        top = minOf(gabungan.top, calon.top),
                        right = maxOf(gabungan.right, calon.right),
                        bottom = maxOf(gabungan.bottom, calon.bottom),
                    )
                    barisAkhir = calon
                    j++
                }
                hasil.add(gabungan)
                i = j
            }
            return hasil
        }

        private fun bolehGabungBaris(prev: ElemenTeks, curr: ElemenTeks): Boolean {
            if (prev.teks.trimEnd().endsWith(":")) return false
            if (adalahBarisTersendiriUntukPerenggan(prev.teks) || adalahBarisTersendiriUntukPerenggan(curr.teks)) {
                return false
            }
            val prevH = (prev.bottom - prev.top).coerceAtLeast(1).toFloat()
            val currH = (curr.bottom - curr.top).coerceAtLeast(1).toFloat()
            val minH = minOf(prevH, currH)
            val maxH = maxOf(prevH, currH)
            if (maxH > minH * 1.25f) return false
            if (abs(curr.left - prev.left) > maxH * 1.0f) return false
            val gapV = curr.top - prev.bottom
            return gapV >= -minH * 0.3f && gapV <= minH * 0.45f
        }

        private fun adalahBarisTersendiriUntukPerenggan(teks: String): Boolean {
            val bersih = teks.trim()
            val adalahAmaunSahaja = ekstrakSemuaAmaun(bersih).isNotEmpty() &&
                AMOUNT_REGEX.replace(bersih, "").count { it.isLetter() } < 3
            val adalahTarikhSahaja = ekstrakTarikh(bersih) != null &&
                bersih.count { it.isLetter() } < 6
            return adalahAmaunSahaja || adalahTarikhSahaja
        }

        internal fun pecahkanElemenKepadaSegmen(
            elemen: List<ElemenTeks>,
            tinggiBaris: Int,
        ): List<ElemenTeks> {
            if (elemen.isEmpty()) return emptyList()
            val tersusun = elemen.sortedBy { it.left }
            val ambangJurang = tinggiBaris.coerceAtLeast(1) * 1.15f
            val kumpulan = mutableListOf<MutableList<ElemenTeks>>()
            kumpulan.add(mutableListOf(tersusun.first()))

            for (i in 1 until tersusun.size) {
                val prev = kumpulan.last().last()
                val curr = tersusun[i]
                val jurang = curr.left - prev.right
                val duaAmaun = ekstrakSemuaAmaun(prev.teks).isNotEmpty() &&
                    ekstrakSemuaAmaun(curr.teks).isNotEmpty()

                if (jurang > ambangJurang || duaAmaun) {
                    kumpulan.add(mutableListOf(curr))
                } else {
                    kumpulan.last().add(curr)
                }
            }

            return kumpulan.map { group ->
                ElemenTeks(
                    teks = group.joinToString(" ") { it.teks },
                    left = group.minOf { it.left },
                    top = group.minOf { it.top },
                    right = group.maxOf { it.right },
                    bottom = group.maxOf { it.bottom },
                )
            }
        }

        fun ekstrakAmaunDariTeks(teks: String): String? {
            ekstrakSemuaAmaun(teks).lastOrNull { it > 0.0 }?.let { return formatAmaun(it) }
            val bersih = teks
                .replace(DATE_YMD_REGEX, " ")
                .replace(DATE_DMY_REGEX, " ")
                .replace(PERCENT_REGEX, " ")
            return AMOUNT_FALLBACK_REGEX.findAll(bersih)
                .mapNotNull { match ->
                    val bahagianInteger = match.groupValues[1].replace(",", "")
                    val bahagianSen = match.groupValues[2].ifEmpty { "00" }.padEnd(2, '0')
                    "$bahagianInteger.$bahagianSen".toDoubleOrNull()
                }
                .lastOrNull { it > 0.0 }
                ?.let(::formatAmaun)
        }

        fun ekstrakTarikhDariTeks(teks: String): LocalDate? = ekstrakTarikh(teks)

        internal fun padankanTagAwal(
            blokTeks: List<BlokTeksImbas>,
            vendor: String?,
            amaun: String?,
            tarikh: LocalDate?,
        ): Map<MedanResit, List<Int>> {
            val hasil = mutableMapOf<MedanResit, List<Int>>()

            if (!vendor.isNullOrBlank()) {
                val blokVendor = blokTeks.firstOrNull { it.teks.trim().equals(vendor.trim(), ignoreCase = true) }
                    ?: blokTeks.filter { it.teks.contains(vendor.trim(), ignoreCase = true) }
                        .minByOrNull { it.teks.length }
                if (blokVendor != null) {
                    hasil[MedanResit.VENDOR] = listOf(blokVendor.id)
                }
            }

            if (!amaun.isNullOrBlank()) {
                val blokAmaun = blokTeks
                    .filter { blok -> ekstrakSemuaAmaun(blok.teks).any { v -> formatAmaun(v) == amaun } }
                    .maxWithOrNull(compareBy<BlokTeksImbas> { it.bottom }.thenBy { it.right })
                if (blokAmaun != null) {
                    hasil[MedanResit.AMAUN] = listOf(blokAmaun.id)
                }
            }

            if (tarikh != null) {
                val blokTarikh = blokTeks.firstOrNull { ekstrakTarikh(it.teks) == tarikh }
                if (blokTarikh != null) {
                    hasil[MedanResit.TARIKH] = listOf(blokTarikh.id)
                }
            }

            return hasil
        }

        private data class ProjectedBaris(
            val baris: BarisTeks,
            val rx: Double,
            val ry: Double,
            val rLeft: Double,
            val rRight: Double,
            val h: Double,
        )

        internal fun susunBarisVisual(baris: List<BarisTeks>): String {
            if (baris.isEmpty()) return ""

            val validAngles = baris.map { it.angle }.filter { it.isFinite() }.sorted()
            val medianAngle = if (validAngles.isNotEmpty()) validAngles[validAngles.size / 2] else 0f
            val gunaPutaran = abs(medianAngle) in 0.5f..45.0f
            val theta = if (gunaPutaran) -Math.toRadians(medianAngle.toDouble()) else 0.0
            val cosT = cos(theta)
            val sinT = sin(theta)

            val projected = baris.map { item ->
                val cx = (item.left + item.right) / 2.0
                val cy = (item.top + item.bottom) / 2.0
                val width = (item.right - item.left).coerceAtLeast(1).toDouble()
                val height = (item.bottom - item.top).coerceAtLeast(1).toDouble()
                val rx = cx * cosT - cy * sinT
                val ry = cx * sinT + cy * cosT
                ProjectedBaris(
                    baris = item,
                    rx = rx,
                    ry = ry,
                    rLeft = rx - width / 2.0,
                    rRight = rx + width / 2.0,
                    h = height,
                )
            }.sortedBy { it.ry }

            val rows = mutableListOf<MutableList<ProjectedBaris>>()
            for (p in projected) {
                val targetRow = rows.firstOrNull { row ->
                    val avgRy = row.map { it.ry }.average()
                    val avgH = row.map { it.h }.average()
                    val dekatMenegak = abs(p.ry - avgRy) <= maxOf(avgH, p.h) * 0.65
                    if (!dekatMenegak) return@firstOrNull false

                    row.none { existing ->
                        val overlap = minOf(p.rRight, existing.rRight) - maxOf(p.rLeft, existing.rLeft)
                        val minWidth = minOf(p.rRight - p.rLeft, existing.rRight - existing.rLeft).coerceAtLeast(1.0)
                        overlap > minWidth * 0.5
                    }
                }
                if (targetRow != null) {
                    targetRow.add(p)
                } else {
                    rows.add(mutableListOf(p))
                }
            }

            return rows
                .sortedBy { row -> row.map { it.ry }.average() }
                .joinToString("\n") { row ->
                    row.sortedBy { it.rx }.joinToString("  ") { it.baris.teks }
                }
        }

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

        fun jumlahkanAmaunDariBlok(senaraiTeks: List<String>): String? {
            var jumlah = 0.0
            var adaSah = false
            for (teks in senaraiTeks) {
                val nilai = ekstrakAmaunDariTeks(teks)?.toDoubleOrNull() ?: continue
                jumlah += nilai
                adaSah = true
            }
            return if (adaSah) formatAmaun(jumlah) else null
        }

        internal fun padankanTagAwalSlip(
            blokTeks: List<BlokTeksImbas>,
            gajiKasar: String?,
            kwsp: String?,
            socso: String?,
            eis: String?,
            pcb: String?,
        ): Map<MedanSlipGaji, List<Int>> {
            val hasil = mutableMapOf<MedanSlipGaji, List<Int>>()
            val telahDipakai = mutableSetOf<Int>()

            fun cariBlokTerbaik(
                amaun: String?,
                kataKunci: List<String>,
                excludeWords: List<String>,
            ): Int? {
                if (amaun.isNullOrBlank()) return null
                val calon = blokTeks.filter { blok ->
                    blok.id !in telahDipakai &&
                        ekstrakSemuaAmaun(blok.teks).any { formatAmaun(it) == amaun }
                }
                if (calon.isEmpty()) return null
                if (calon.size == 1) return calon[0].id

                val blokLabel = blokTeks.filter { blok ->
                    val upper = blok.teks.uppercase(Locale.ROOT)
                    if (excludeWords.any { it in upper }) return@filter false
                    kataKunci.any { cariPadananKataKunci(upper, it).any() }
                }
                if (blokLabel.isEmpty()) return calon.first().id

                val terbaik = calon.minByOrNull { c ->
                    val cy = (c.top + c.bottom) / 2f
                    blokLabel.minOf { l ->
                        val ly = (l.top + l.bottom) / 2f
                        abs(cy - ly)
                    }
                }
                return terbaik?.id
            }

            cariBlokTerbaik(gajiKasar, SLIP_GROSS_KEYWORDS, SLIP_GROSS_EXCLUDE)?.let {
                hasil[MedanSlipGaji.GAJI_KASAR] = listOf(it)
                telahDipakai.add(it)
            }
            cariBlokTerbaik(kwsp, SLIP_KWSP_KEYWORDS, SLIP_EMPLOYER_EXTENDED_EXCLUDE)?.let {
                hasil[MedanSlipGaji.KWSP] = listOf(it)
                telahDipakai.add(it)
            }

            val idSocsoEis = buildList {
                cariBlokTerbaik(socso, SLIP_SOCSO_KEYWORDS, SLIP_EMPLOYER_EXTENDED_EXCLUDE)?.let {
                    add(it)
                    telahDipakai.add(it)
                }
                cariBlokTerbaik(eis, SLIP_EIS_KEYWORDS, SLIP_EMPLOYER_EXTENDED_EXCLUDE)?.let {
                    if (it !in this) {
                        add(it)
                        telahDipakai.add(it)
                    }
                }
            }
            if (idSocsoEis.isNotEmpty()) {
                hasil[MedanSlipGaji.SOCSO_EIS] = idSocsoEis
            }

            cariBlokTerbaik(pcb, SLIP_PCB_KEYWORDS, SLIP_YTD_EXCLUDE)?.let {
                hasil[MedanSlipGaji.PCB] = listOf(it)
                telahDipakai.add(it)
            }

            return hasil
        }

        fun parseSlipGajiTeks(teks: String): HasilImbasSlipGaji =
            parseSlipGajiTerperinci(teks).hasil

        private fun parseSlipGajiTerperinci(teks: String): ButiranParseSlip {
            val lines = teks.lines().map { it.trim() }.filter { it.isNotBlank() }
            if (lines.isEmpty()) return ButiranParseSlip(HasilImbasSlipGaji(teksPenuh = teks))

            val bulan = ekstrakBulanSlip(lines)
            val gajiKasar = cariNilaiSelepasKataKunci(
                lines,
                SLIP_GROSS_KEYWORDS,
                excludeWords = SLIP_GROSS_EXCLUDE,
            )
            val kwsp = cariNilaiSelepasKataKunci(
                lines,
                SLIP_KWSP_KEYWORDS,
                excludeWords = SLIP_EMPLOYER_EXTENDED_EXCLUDE,
            )
            val socsoVal = cariNilaiSelepasKataKunci(
                lines,
                SLIP_SOCSO_KEYWORDS,
                excludeWords = SLIP_EMPLOYER_EXTENDED_EXCLUDE,
            )
            val eisVal = cariNilaiSelepasKataKunci(
                lines,
                SLIP_EIS_KEYWORDS,
                excludeWords = SLIP_EMPLOYER_EXTENDED_EXCLUDE,
            )
            val socsoGabung = when {
                socsoVal != null && eisVal != null && socsoVal != eisVal -> socsoVal + eisVal
                socsoVal != null -> socsoVal
                eisVal != null -> eisVal
                else -> null
            }
            val pcb = cariNilaiSelepasKataKunci(
                lines,
                SLIP_PCB_KEYWORDS,
                excludeWords = SLIP_YTD_EXCLUDE,
            )

            return ButiranParseSlip(
                hasil = HasilImbasSlipGaji(
                    bulan = bulan,
                    gajiKasar = gajiKasar?.let(::formatAmaun),
                    kwsp = kwsp?.let(::formatAmaun),
                    socso = socsoGabung?.let(::formatAmaun),
                    pcb = pcb?.let(::formatAmaun),
                    teksPenuh = teks,
                ),
                socsoAsing = socsoVal?.let(::formatAmaun),
                eisAsing = eisVal?.let(::formatAmaun),
            )
        }

        internal fun ekstrakBulanSlip(lines: List<String>): Int? {
            fun cariBulanDalamBaris(line: String): Int? {
                MONTH_YEAR_TEXT_REGEX.find(line)?.let { match ->
                    return parseBulan(match.groupValues[1])
                }
                YEAR_MONTH_TEXT_REGEX.find(line)?.let { match ->
                    return parseBulan(match.groupValues[2])
                }
                MONTH_YEAR_NUM_REGEX.find(line)?.let { match ->
                    return match.groupValues[1].toIntOrNull()?.takeIf { it in 1..12 }
                }
                YEAR_MONTH_NUM_REGEX.find(line)?.let { match ->
                    return match.groupValues[2].toIntOrNull()?.takeIf { it in 1..12 }
                }
                return null
            }

            fun bukanBarisTarikhLain(line: String): Boolean {
                val upper = line.uppercase(Locale.ROOT)
                return SLIP_NON_PERIOD_DATE_WORDS.none { it in upper }
            }

            for (line in lines) {
                if (!bukanBarisTarikhLain(line)) continue
                val upper = line.uppercase(Locale.ROOT)
                if (SLIP_PERIOD_KEYWORDS.none { it in upper }) continue
                cariBulanDalamBaris(line)?.let { return it }
                cariTarikhDalamTeks(line)?.let { return it.month.ordinal + 1 }
            }

            for (line in lines.take(10)) {
                if (!bukanBarisTarikhLain(line)) continue
                cariBulanDalamBaris(line)?.let { return it }
            }

            for (line in lines) {
                if (!bukanBarisTarikhLain(line)) continue
                cariTarikhDalamTeks(line)?.let { return it.month.ordinal + 1 }
            }

            return null
        }

        private fun cariPadananKataKunci(upperLine: String, keyword: String): Sequence<MatchResult> =
            Regex("""(?<![A-Z0-9])${Regex.escape(keyword)}(?![A-Z0-9])""").findAll(upperLine)

        private fun ekstrakVendor(lines: List<String>): String? {
            cariVendorDariLabel(lines, VENDOR_PRIMARY_LABELS)?.let { return it }
            cariVendorDariLabel(lines, VENDOR_SECONDARY_LABELS)?.let { return it }

            lines.take(10).firstNotNullOfOrNull { line ->
                val sel = selPertama(line) ?: return@firstNotNullOfOrNull null
                val upper = sel.uppercase(Locale.ROOT)
                val adaKataBisnes = BUSINESS_NAME_KEYWORDS.any { it in upper }
                val adalahAlamat = ADDRESS_WORDS.any { it in upper }
                val adalahPembeli = BUYER_WORDS.any { it in upper }
                val adalahProsa = PROSE_SKIP_WORDS.any { it in upper } ||
                    sel.length > 60 || sel.split(Regex("""\s+""")).size >= 8
                if (adaKataBisnes && !adalahAlamat && !adalahPembeli && !adalahProsa && adalahCalonVendorSah(sel)) {
                    sel
                } else {
                    null
                }
            }?.let { return it }

            return lines.take(10).firstNotNullOfOrNull { line ->
                val sel = selPertama(line) ?: return@firstNotNullOfOrNull null
                val upper = sel.uppercase(Locale.ROOT)
                val isSkip = VENDOR_SKIP_WORDS.any {
                    upper == it || upper.startsWith("$it ") || upper.startsWith("$it:")
                }
                val adalahAlamat = ADDRESS_WORDS.any { it in upper }
                val adalahProsa = PROSE_SKIP_WORDS.any { it in upper } ||
                    "@" in sel ||
                    sel.length > 60 || sel.split(Regex("""\s+""")).size >= 8
                if (!isSkip && !adalahAlamat && !adalahProsa && adalahCalonVendorSah(sel)) {
                    sel
                } else {
                    null
                }
            }
        }

        private fun cariVendorDariLabel(lines: List<String>, labels: List<String>): String? {
            for (label in labels) {
                val pattern = Regex("""(?:^|\s{2,})${Regex.escape(label)}(?![A-Z0-9])""", RegexOption.IGNORE_CASE)
                for (i in lines.indices) {
                    val match = pattern.find(lines[i]) ?: continue
                    val selepas = lines[i].substring(match.range.last + 1)
                        .trimStart(':', '-', ' ', '\t')
                    val dipotong = potongPadaLabelBersebelahan(selepas)
                    val calonSamaBaris = dipotong.split(CELL_SPLIT_REGEX)
                        .map { it.trim() }
                        .firstOrNull { it.isNotBlank() }

                    if (calonSamaBaris != null && adalahCalonVendorSah(calonSamaBaris) && !adalahLabelVendor(calonSamaBaris)) {
                        return calonSamaBaris
                    }

                    if (dipotong.isBlank()) {
                        val calonBarisSeterusnya = lines.getOrNull(i + 1)
                            ?.let(::selPertama)
                        if (calonBarisSeterusnya != null && adalahCalonVendorSah(calonBarisSeterusnya) && !adalahLabelVendor(calonBarisSeterusnya)) {
                            return calonBarisSeterusnya
                        }
                    }
                }
            }
            return null
        }

        private fun potongPadaLabelBersebelahan(text: String): String {
            var hasil = text
            for (label in VENDOR_ADJACENT_LABELS) {
                val idx = Regex("""(?:^|\s{2,})${Regex.escape(label)}(?![A-Z0-9])""", RegexOption.IGNORE_CASE)
                    .find(hasil)?.range?.first
                if (idx != null) {
                    hasil = hasil.substring(0, idx)
                }
            }
            return hasil.trim()
        }

        private fun selPertama(line: String): String? =
            line.split(CELL_SPLIT_REGEX).map { it.trim() }.firstOrNull { it.isNotBlank() }

        private fun adalahLabelVendor(text: String): Boolean {
            val upper = text.uppercase(Locale.ROOT).trimEnd(':')
            return upper in VENDOR_PRIMARY_LABELS ||
                upper in VENDOR_SECONDARY_LABELS ||
                upper in VENDOR_ADJACENT_LABELS ||
                upper in BUYER_WORDS
        }

        private fun adalahCalonVendorSah(text: String): Boolean {
            if (text.length > 60 || text.count { it.isLetter() } < 2) return false
            val looksLikeDate = DATE_DMY_REGEX.containsMatchIn(text) ||
                DATE_YMD_REGEX.containsMatchIn(text) ||
                DATE_TEXT_DMY_REGEX.containsMatchIn(text) ||
                DATE_TEXT_MDY_REGEX.containsMatchIn(text)
            val looksLikePhone = text.count { it.isDigit() } >= 8
            val looksLikeTimeOrStatus = TIME_OR_STATUS_REGEX.matches(text)
            val looksLikeAmountOnly = ekstrakSemuaAmaun(text).isNotEmpty() &&
                AMOUNT_REGEX.replace(text, "").count { it.isLetter() } < 3
            return !looksLikeDate && !looksLikePhone && !looksLikeTimeOrStatus && !looksLikeAmountOnly
        }

        private fun ekstrakAmaunResit(lines: List<String>): String? {
            for (keyword in TOTAL_KEYWORDS) {
                for (i in lines.indices.reversed()) {
                    val upper = lines[i].uppercase(Locale.ROOT)
                    if (TOTAL_IGNORE_WORDS.any { it in upper }) continue
                    val matches = cariPadananKataKunci(upper, keyword).toList()
                    if (matches.isEmpty()) continue

                    for (match in matches.asReversed()) {
                        val afterKeyword = lines[i].substring(match.range.last + 1)
                        val afterAmount = ekstrakSemuaAmaun(afterKeyword).lastOrNull { it > 0.0 }
                        if (afterAmount != null) return formatAmaun(afterAmount)
                    }

                    val sameLine = ekstrakSemuaAmaun(lines[i]).lastOrNull { it > 0.0 }
                    if (sameLine != null) return formatAmaun(sameLine)

                    val nextLine = lines.getOrNull(i + 1)
                    if (nextLine != null && NEXT_LINE_EXCL_DISC_WORDS.none { it in nextLine.uppercase(Locale.ROOT) }) {
                        val onNextLine = ekstrakSemuaAmaun(nextLine).lastOrNull { v -> v > 0.0 }
                        if (onNextLine != null) return formatAmaun(onNextLine)
                    }
                }
            }

            for (keyword in SUBTOTAL_KEYWORDS) {
                for (i in lines.indices.reversed()) {
                    val upper = lines[i].uppercase(Locale.ROOT)
                    val matches = cariPadananKataKunci(upper, keyword).toList()
                    if (matches.isEmpty()) continue

                    for (match in matches.asReversed()) {
                        val afterKeyword = lines[i].substring(match.range.last + 1)
                        val afterAmount = ekstrakSemuaAmaun(afterKeyword).lastOrNull { it > 0.0 }
                        if (afterAmount != null) return formatAmaun(afterAmount)
                    }

                    val nextLine = lines.getOrNull(i + 1)
                    if (nextLine != null) {
                        val onNextLine = ekstrakSemuaAmaun(nextLine).lastOrNull { v -> v > 0.0 }
                        if (onNextLine != null) return formatAmaun(onNextLine)
                    }
                }
            }

            val barisTapis = lines.filter { line ->
                val upper = line.uppercase(Locale.ROOT)
                FALLBACK_IGNORE_WORDS.none { it in upper }
            }
            val amaunTapis = barisTapis.flatMap { ekstrakSemuaAmaun(it) }.filter { it > 0.0 }
            if (amaunTapis.isNotEmpty()) {
                return amaunTapis.maxOrNull()?.let(::formatAmaun)
            }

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
                    val upper = lines[i].uppercase(Locale.ROOT)
                    val matches = cariPadananKataKunci(upper, keyword).toList()
                    if (matches.isEmpty()) continue

                    for (match in matches) {
                        val windowStart = maxOf(0, match.range.first - 20)
                        val windowEnd = minOf(upper.length, match.range.last + 21)
                        val konteks = upper.substring(windowStart, windowEnd)
                        if (excludeWords.any { it in konteks }) continue

                        val afterKeyword = lines[i].substring(match.range.last + 1)
                        val sameLine = ekstrakSemuaAmaun(afterKeyword).firstOrNull { it > 0.0 }
                        if (sameLine != null) return sameLine

                        val nextLine = lines.getOrNull(i + 1)
                        if (nextLine != null && excludeWords.none { it in nextLine.uppercase(Locale.ROOT) }) {
                            val nextVal = ekstrakSemuaAmaun(nextLine).firstOrNull { it > 0.0 }
                            if (nextVal != null) return nextVal
                        }
                    }
                }
            }
            return null
        }

        private fun ekstrakSemuaAmaun(text: String): List<Double> {
            val bersih = text
                .replace(DATE_YMD_REGEX, " ")
                .replace(DATE_DMY_REGEX, " ")
                .replace(PERCENT_REGEX, " ")
            return AMOUNT_REGEX.findAll(bersih).mapNotNull { match ->
                val bahagianInteger = match.groupValues[1].replace(",", "")
                val bahagianSen = match.groupValues[2]
                "$bahagianInteger.$bahagianSen".toDoubleOrNull()
            }.toList()
        }

        private fun ekstrakTarikh(text: String): LocalDate? {
            val lines = text.lines()
            for (keyword in DATE_LABEL_KEYWORDS) {
                for (line in lines) {
                    val upper = line.uppercase(Locale.ROOT)
                    val matches = cariPadananKataKunci(upper, keyword).toList()
                    for (match in matches) {
                        val selepas = line.substring(match.range.last + 1)
                        cariTarikhDalamTeks(selepas)?.let { return it }
                    }
                }
            }
            return cariTarikhDalamTeks(text)
        }

        private fun cariTarikhDalamTeks(text: String): LocalDate? {
            for (m in DATE_YMD_REGEX.findAll(text)) {
                val y = m.groupValues[1].toIntOrNull()
                val mo = m.groupValues[2].toIntOrNull()
                val d = m.groupValues[3].toIntOrNull()
                ciptaTarikhSah(y, mo, d)?.let { return it }
            }

            for (m in DATE_DMY_REGEX.findAll(text)) {
                val first = m.groupValues[1].toIntOrNull()
                val second = m.groupValues[2].toIntOrNull()
                val rawY = m.groupValues[3].toIntOrNull()
                val y = rawY?.let { if (it < 100) 2000 + it else it }
                ciptaTarikhSah(y, second, first)?.let { return it }
                if (second != null && first != null && second > 12 && first in 1..12) {
                    ciptaTarikhSah(y, first, second)?.let { return it }
                }
            }

            for (m in DATE_TEXT_DMY_REGEX.findAll(text)) {
                val d = m.groupValues[1].toIntOrNull()
                val mo = parseBulan(m.groupValues[2])
                val rawY = m.groupValues[3].toIntOrNull()
                val y = rawY?.let { if (it < 100) 2000 + it else it }
                ciptaTarikhSah(y, mo, d)?.let { return it }
            }

            for (m in DATE_TEXT_MDY_REGEX.findAll(text)) {
                val mo = parseBulan(m.groupValues[1])
                val d = m.groupValues[2].toIntOrNull()
                val rawY = m.groupValues[3].toIntOrNull()
                val y = rawY?.let { if (it < 100) 2000 + it else it }
                ciptaTarikhSah(y, mo, d)?.let { return it }
            }

            return null
        }

        private fun parseBulan(kod: String): Int? = when (kod.lowercase(Locale.ROOT).take(3)) {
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
