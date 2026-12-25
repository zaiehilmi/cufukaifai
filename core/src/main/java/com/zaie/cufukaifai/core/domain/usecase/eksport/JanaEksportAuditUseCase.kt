package com.zaie.cufukaifai.core.domain.usecase.eksport

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.util.Log
import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.domain.model.Pekerjaan
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.SlipGaji
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.utils.DataError
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import com.zaie.cufukaifai.core.domain.repository.KategoriRebatRepository
import com.zaie.cufukaifai.core.domain.repository.PekerjaanRepository
import com.zaie.cufukaifai.core.domain.repository.ProfilPenggunaRepository
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import com.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.DapatkanRingkasanPelepasanUseCase
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.RingkasanPelepasan
import com.zaie.cufukaifai.core.util.sekarang
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import org.koin.core.annotation.Factory
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

enum class JenisEksport {
    PDF,
    CSV,
    ZIP,
}

data class HasilEksport(
    val fail: File,
    val mimeType: String,
    val bilFailLampiran: Int = 0,
)

private data class DataAuditTahunan(
    val tahun: TahunTaksiran,
    val profil: ProfilPengguna,
    val ringkasan: RingkasanPelepasan,
    val kategoriMap: Map<String, KategoriPelepasan>,
    val rebatMap: Map<String, KategoriRebat>,
    val resitTahunIni: List<Resit>,
    val slipGajiList: List<SlipGaji>,
    val pekerjaanMap: Map<String, Pekerjaan>,
)

@Factory
class JanaEksportAuditUseCase(
    private val context: Context,
    private val kategoriRepo: KategoriPelepasanRepository,
    private val rebatRepo: KategoriRebatRepository,
    private val resitRepo: ResitRepository,
    private val slipRepo: SlipGajiRepository,
    private val pekerjaanRepo: PekerjaanRepository,
    private val profilRepo: ProfilPenggunaRepository,
) {
    private val tag = "JanaEksportAuditUseCase"

    suspend operator fun invoke(
        bagiTahun: TahunTaksiran,
        format: JenisEksport,
    ): Resource<HasilEksport> = withContext(Dispatchers.IO) {
        try {
            val dataRes = kumpulDataAudit(bagiTahun)
            if (dataRes is Resource.Error) {
                return@withContext Resource.Error(dataRes.error)
            }
            val data = (dataRes as Resource.Success).data

            val eksportDir = File(context.cacheDir, "eksport").apply { mkdirs() }

            val hasil = when (format) {
                JenisEksport.PDF -> {
                    val pdfFile = File(eksportDir, "Ringkasan_eFiling_${bagiTahun.tahun}.pdf")
                    janaPdf(data, pdfFile)
                    HasilEksport(fail = pdfFile, mimeType = "application/pdf")
                }

                JenisEksport.CSV -> {
                    val csvFile = File(eksportDir, "Rekod_Cufukaifai_${bagiTahun.tahun}.csv")
                    janaCsv(data, csvFile)
                    HasilEksport(fail = csvFile, mimeType = "text/csv")
                }

                JenisEksport.ZIP -> {
                    val zipFile = File(eksportDir, "Pakej_Audit_LHDN_${bagiTahun.tahun}.zip")
                    val bilLampiran = janaZipAudit(data, eksportDir, zipFile)
                    HasilEksport(
                        fail = zipFile,
                        mimeType = "application/zip",
                        bilFailLampiran = bilLampiran,
                    )
                }
            }

            Resource.Success(hasil)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(tag, "Gagal menjana eksport: ${e.message}", e)
            Resource.Error(DataError.Network("Gagal menjana eksport: ${e.message ?: "Ralat tidak diketahui"}"))
        }
    }

    private suspend fun kumpulDataAudit(tahun: TahunTaksiran): Resource<DataAuditTahunan> = coroutineScope {
        val kategoriDeferred = async { kategoriRepo.dapatkanMengikutTahun(tahun.id).first { it !is Resource.Loading } }
        val rebatDeferred = async { rebatRepo.getKategoriRebat(tahun.id).first { it !is Resource.Loading } }
        val slipDeferred = async { slipRepo.dapatkanBagiTahun(tahun.id).first { it !is Resource.Loading } }
        val pekerjaanDeferred = async { pekerjaanRepo.dapatkanSemua().first { it !is Resource.Loading } }
        val profilDeferred = async { profilRepo.dapatkanProfil(bagiTahunId = tahun.id).first() }

        val kategoriRes = kategoriDeferred.await()
        val rebatRes = rebatDeferred.await()
        val slipRes = slipDeferred.await()
        val pekerjaanRes = pekerjaanDeferred.await()
        val profil = profilDeferred.await()

        val earlyError = listOf(kategoriRes, rebatRes, slipRes, pekerjaanRes)
            .filterIsInstance<Resource.Error>()
            .firstOrNull()
        if (earlyError != null) {
            return@coroutineScope Resource.Error(earlyError.error)
        }

        val kategoriList = (kategoriRes as Resource.Success).data
        val rebatList = (rebatRes as Resource.Success).data
        val resitRes = resitRepo.dapatkanBagiKategoriDanRebat(
            kategoriIds = kategoriList.map { it.id },
            rebatIds = rebatList.map { it.id },
        ).first { it !is Resource.Loading }
        if (resitRes is Resource.Error) {
            return@coroutineScope Resource.Error(resitRes.error)
        }
        val allResit = (resitRes as Resource.Success).data
        val slipList = (slipRes as Resource.Success).data.sortedBy { it.bulan }
        val pekerjaanList = (pekerjaanRes as Resource.Success).data

        val ringkasan = DapatkanRingkasanPelepasanUseCase.hitungRingkasan(
            tahunId = tahun.id,
            kategoriList = kategoriList,
            rebatList = rebatList,
            resitList = allResit,
            allSlips = slipList,
            profil = profil,
            tahun = tahun.tahun,
        )

        val kategoriMap = kategoriList.associateBy { it.id }
        val rebatMap = rebatList.associateBy { it.id }
        val resitTahunIni = allResit.filter { resit ->
            (resit.kategoriId != null && resit.kategoriId in kategoriMap) ||
                (resit.rebatId != null && resit.rebatId in rebatMap)
        }.sortedBy { it.tarikh }

        Resource.Success(
            DataAuditTahunan(
                tahun = tahun,
                profil = profil,
                ringkasan = ringkasan,
                kategoriMap = kategoriMap,
                rebatMap = rebatMap,
                resitTahunIni = resitTahunIni,
                slipGajiList = slipList,
                pekerjaanMap = pekerjaanList.associateBy { it.id },
            )
        )
    }

    private fun janaPdf(data: DataAuditTahunan, outputFile: File) {
        val document = PdfDocument()
        val pageWidth = 595 // A4 width in points (72 dpi)
        val pageHeight = 842 // A4 height in points
        val margin = 40f
        val contentWidth = pageWidth - (margin * 2)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(0, 105, 107)
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 10f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(0, 79, 81)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headerRowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(33, 33, 33)
            textSize = 9.5f
        }
        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 0.8f
        }

        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas: Canvas = page.canvas
        var y = margin

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > pageHeight - margin) {
                document.finishPage(page)
                pageNumber++
                page = document.startPage(
                    PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                )
                canvas = page.canvas
                y = margin
            }
        }

        val tarikhJana = sekarang().toLocalDateTime(TimeZoneContext.System.currentTimeZone()).date.toString()

        // ── Header ──
        canvas.drawText("CUFUKAIFAI — RINGKASAN e-FILING LHDN", margin, y + 16f, titlePaint)
        y += 24f
        canvas.drawText(
            "Tahun Taksiran: ${data.tahun.tahun}   |   Dijana pada: $tarikhJana",
            margin,
            y + 10f,
            subtitlePaint,
        )
        y += 18f
        val statusKahwin = when (data.profil.statusPerkahwinan) {
            StatusPerkahwinan.BUJANG -> "Bujang"
            StatusPerkahwinan.BERKAHWIN -> if (data.profil.pasanganTiadaPendapatan) {
                "Berkahwin (Pasangan Tiada Pendapatan)"
            } else {
                "Berkahwin"
            }
        }
        val okuText = if (data.profil.isOku) "Ya" else "Tidak"
        canvas.drawText(
            "Profil: $statusKahwin  •  Anak: ${data.profil.bilanganAnak}  •  OKU: $okuText",
            margin,
            y + 10f,
            subtitlePaint,
        )
        y += 18f
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        y += 18f

        // ── Seksyen 1: Ringkasan Keseluruhan ──
        canvas.drawText("1. RINGKASAN PELEPASAN & REBAT", margin, y, sectionPaint)
        y += 16f
        canvas.drawText(
            "Jumlah Pelepasan Dituntut: ${formatRm(data.ringkasan.jumlahDigunaKeseluruhan)} / ${formatRm(data.ringkasan.hadMaksimumKeseluruhan)}",
            margin,
            y,
            bodyPaint,
        )
        y += 14f
        canvas.drawText(
            "Jumlah Rebat Cukai (Zakat/Fitrah dll): ${formatRm(data.ringkasan.jumlahRebatKeseluruhan)}",
            margin,
            y,
            bodyPaint,
        )
        y += 14f
        if (data.slipGajiList.isNotEmpty()) {
            val jumlahGaji = data.slipGajiList.sumOf { it.gajiKasar }
            val jumlahKwsp = data.slipGajiList.sumOf { it.kwsp }
            val jumlahSocso = data.slipGajiList.sumOf { it.socso }
            val jumlahPcb = data.slipGajiList.sumOf { it.pcb }
            canvas.drawText(
                "Rekod Slip Gaji (${data.slipGajiList.size} bulan): Kasar ${formatRm(jumlahGaji)} | KWSP ${formatRm(jumlahKwsp)} | SOCSO ${formatRm(jumlahSocso)} | PCB ${formatRm(jumlahPcb)}",
                margin,
                y,
                bodyPaint,
            )
            y += 14f
        }
        y += 10f

        // ── Seksyen 2: Perincian Pelepasan Cukai ──
        ensureSpace(40f)
        canvas.drawText("2. PERINCIAN PELEPASAN CUKAI", margin, y, sectionPaint)
        y += 16f
        canvas.drawText("Kategori", margin, y, headerRowPaint)
        canvas.drawText("Dituntut", margin + 310f, y, headerRowPaint)
        canvas.drawText("Had Maks.", margin + 390f, y, headerRowPaint)
        canvas.drawText("Baki", margin + 465f, y, headerRowPaint)
        y += 6f
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        y += 12f

        data.ringkasan.groups.forEach { group ->
            ensureSpace(28f)
            canvas.drawText(group.nama.uppercase(), margin, y, headerRowPaint)
            y += 13f
            group.items.forEach { item ->
                ensureSpace(16f)
                val label = truncate(
                    if (item.isAutoClaim) "${item.nama} [Auto]" else item.nama,
                    48,
                )
                canvas.drawText(label, margin + 6f, y, bodyPaint)
                canvas.drawText(formatRm(item.jumlahDiguna), margin + 310f, y, bodyPaint)
                canvas.drawText(formatRm(item.hadMaksimum), margin + 390f, y, bodyPaint)
                canvas.drawText(formatRm(item.baki), margin + 465f, y, bodyPaint)
                y += 14f
            }
            y += 4f
        }

        // ── Seksyen 3: Rebat Cukai ──
        if (data.ringkasan.rebat.isNotEmpty()) {
            y += 8f
            ensureSpace(36f)
            canvas.drawText("3. REBAT CUKAI", margin, y, sectionPaint)
            y += 16f
            data.ringkasan.rebat.forEach { rebat ->
                ensureSpace(16f)
                canvas.drawText(truncate(rebat.nama, 52), margin, y, bodyPaint)
                canvas.drawText(formatRm(rebat.jumlahTerkumpul), margin + 390f, y, bodyPaint)
                y += 14f
            }
        }

        // ── Seksyen 4: Senarai Resit ──
        y += 10f
        ensureSpace(40f)
        canvas.drawText("4. SENARAI RESIT (${data.resitTahunIni.size} rekod)", margin, y, sectionPaint)
        y += 16f
        if (data.resitTahunIni.isEmpty()) {
            canvas.drawText("Tiada resit direkodkan bagi tahun ini.", margin, y, bodyPaint)
            y += 14f
        } else {
            canvas.drawText("Tarikh", margin, y, headerRowPaint)
            canvas.drawText("Vendor", margin + 72f, y, headerRowPaint)
            canvas.drawText("Kategori", margin + 240f, y, headerRowPaint)
            canvas.drawText("Amaun", margin + 435f, y, headerRowPaint)
            y += 6f
            canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
            y += 12f

            data.resitTahunIni.forEach { resit ->
                ensureSpace(16f)
                val kategoriNama = resit.kategoriId?.let { data.kategoriMap[it]?.nama }
                    ?: resit.rebatId?.let { "Rebat: ${data.rebatMap[it]?.nama.orEmpty()}" }
                    ?: "-"
                canvas.drawText(resit.tarikh.toString(), margin, y, bodyPaint)
                canvas.drawText(truncate(resit.vendor ?: "-", 26), margin + 72f, y, bodyPaint)
                canvas.drawText(truncate(kategoriNama, 30), margin + 240f, y, bodyPaint)
                canvas.drawText(formatRm(resit.amaun), margin + 435f, y, bodyPaint)
                y += 14f
            }
        }

        // ── Footer Nota Audit ──
        y += 16f
        ensureSpace(24f)
        canvas.drawLine(margin, y, margin + contentWidth, y, linePaint)
        y += 12f
        canvas.drawText(
            "Nota: Simpan dokumen & resit sokongan sekurang-kurangnya 7 tahun mengikut keperluan audit LHDN.",
            margin,
            y,
            subtitlePaint,
        )

        document.finishPage(page)
        FileOutputStream(outputFile).use { fos ->
            document.writeTo(fos)
        }
        document.close()
    }

    private fun janaCsv(data: DataAuditTahunan, outputFile: File) {
        val sb = StringBuilder()
        // UTF-8 BOM supaya Excel buka dengan aksara betul
        sb.append('\uFEFF')

        sb.appendLine("BAHAGIAN,KOD,NAMA / VENDOR,TARIKH / BULAN,AMAUN (RM),HAD MAKSIMUM (RM),NOTA")

        data.ringkasan.groups.forEach { group ->
            group.items.forEach { item ->
                val nota = if (item.isAutoClaim) "Auto-claim" else "Resit"
                sb.appendLine(
                    listOf(
                        "PELEPASAN",
                        csvEscape(item.kod),
                        csvEscape(item.nama),
                        data.tahun.tahun.toString(),
                        formatDecimal(item.jumlahDiguna),
                        formatDecimal(item.hadMaksimum),
                        csvEscape(nota),
                    ).joinToString(",")
                )
            }
        }

        data.ringkasan.rebat.forEach { rebat ->
            sb.appendLine(
                listOf(
                    "REBAT",
                    csvEscape(sanitizeSegment(rebat.nama).uppercase()),
                    csvEscape(rebat.nama),
                    data.tahun.tahun.toString(),
                    formatDecimal(rebat.jumlahTerkumpul),
                    "",
                    "Rebat Cukai",
                ).joinToString(",")
            )
        }

        data.resitTahunIni.forEach { resit ->
            val kod = resit.kategoriId?.let { data.kategoriMap[it]?.kod }
                ?: resit.rebatId?.let { "REBAT_${sanitizeSegment(data.rebatMap[it]?.nama.orEmpty()).uppercase()}" }
                ?: "LAIN"
            sb.appendLine(
                listOf(
                    "RESIT",
                    csvEscape(kod),
                    csvEscape(resit.vendor ?: "-"),
                    resit.tarikh.toString(),
                    formatDecimal(resit.amaun),
                    "",
                    csvEscape(resit.nota ?: ""),
                ).joinToString(",")
            )
        }

        data.slipGajiList.forEach { slip ->
            val majikan = data.pekerjaanMap[slip.pekerjaanId]?.namaMajikan ?: "Majikan"
            sb.appendLine(
                listOf(
                    "SLIP_GAJI",
                    "SLIP_GAJI",
                    csvEscape(majikan),
                    "Bulan ${slip.bulan}",
                    formatDecimal(slip.gajiKasar),
                    "",
                    csvEscape("KWSP: ${formatDecimal(slip.kwsp)} | SOCSO: ${formatDecimal(slip.socso)} | PCB: ${formatDecimal(slip.pcb)}"),
                ).joinToString(",")
            )
        }

        outputFile.writeText(sb.toString(), Charsets.UTF_8)
    }

    private fun janaZipAudit(data: DataAuditTahunan, tempDir: File, zipFile: File): Int {
        val pdfTemp = File(tempDir, "Ringkasan_eFiling_${data.tahun.tahun}.pdf")
        val csvTemp = File(tempDir, "Rekod_Cufukaifai_${data.tahun.tahun}.csv")
        var bilLampiran = 0
        val usedPaths = mutableSetOf<String>()

        try {
            janaPdf(data, pdfTemp)
            janaCsv(data, csvTemp)

            ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { zos ->
                // 1. Fail ringkasan di folder utama
                tambahFailKeZip(zos, pdfTemp.name, pdfTemp.readBytes(), usedPaths)
                tambahFailKeZip(zos, csvTemp.name, csvTemp.readBytes(), usedPaths)

                // 2. Resit disusun mengikut Kod Kategori (cth: GAYA_HIDUP/, PERUBATAN/, REBAT/ZAKAT/)
                data.resitTahunIni.forEachIndexed { idx, resit ->
                    val url = resit.gambarUrl?.takeIf { it.isNotBlank() } ?: return@forEachIndexed
                    val bytes = muatTurunFail(url) ?: return@forEachIndexed
                    val ext = ekstrakSambungan(url, defaultExt = "jpg")
                    val folder = when {
                        resit.kategoriId != null -> sanitizeSegment(
                            data.kategoriMap[resit.kategoriId]?.kod ?: "LAIN_LAIN"
                        ).uppercase()

                        resit.rebatId != null -> "REBAT/" + sanitizeSegment(
                            data.rebatMap[resit.rebatId]?.nama ?: "REBAT"
                        ).uppercase()

                        else -> "LAIN_LAIN"
                    }
                    val vendorClean = sanitizeSegment(resit.vendor ?: "resit").take(30)
                    val namaFail = "${resit.tarikh}_${vendorClean}_RM${formatDecimal(resit.amaun)}_${idx + 1}.$ext"
                    tambahFailKeZip(zos, "$folder/$namaFail", bytes, usedPaths)
                    bilLampiran++
                }

                // 3. Slip Gaji dalam folder SLIP_GAJI/
                data.slipGajiList.forEach { slip ->
                    val url = slip.dokumenUrl?.takeIf { it.isNotBlank() } ?: return@forEach
                    val bytes = muatTurunFail(url) ?: return@forEach
                    val ext = ekstrakSambungan(url, defaultExt = "pdf")
                    val majikan = sanitizeSegment(
                        data.pekerjaanMap[slip.pekerjaanId]?.namaMajikan ?: "majikan"
                    ).take(30)
                    val bulanStr = slip.bulan.toString().padStart(2, '0')
                    val namaFail = "${data.tahun.tahun}_${bulanStr}_${majikan}.$ext"
                    tambahFailKeZip(zos, "SLIP_GAJI/$namaFail", bytes, usedPaths)
                    bilLampiran++
                }
            }
        } finally {
            pdfTemp.delete()
            csvTemp.delete()
        }

        return bilLampiran
    }

    private fun muatTurunFail(urlString: String): ByteArray? {
        return try {
            val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 20_000
                requestMethod = "GET"
            }
            connection.inputStream.use { it.readBytes() }
        } catch (e: Exception) {
            Log.w(tag, "Gagal muat turun lampiran $urlString: ${e.message}")
            null
        }
    }

    companion object {
        internal fun tambahFailKeZip(
            zos: ZipOutputStream,
            entryPath: String,
            bytes: ByteArray,
            usedPaths: MutableSet<String>,
        ) {
            var finalPath = entryPath
            var counter = 1
            while (finalPath in usedPaths) {
                val dot = entryPath.lastIndexOf('.')
                finalPath = if (dot > 0) {
                    "${entryPath.substring(0, dot)}_$counter${entryPath.substring(dot)}"
                } else {
                    "${entryPath}_$counter"
                }
                counter++
            }
            usedPaths.add(finalPath)
            zos.putNextEntry(ZipEntry(finalPath))
            zos.write(bytes)
            zos.closeEntry()
        }

        internal fun ekstrakSambungan(url: String, defaultExt: String): String {
            val clean = url.substringBefore('?').substringAfterLast('/')
            val ext = clean.substringAfterLast('.', "").lowercase()
            return if (ext in setOf("jpg", "jpeg", "png", "webp", "pdf")) ext else defaultExt
        }

        internal fun sanitizeSegment(raw: String): String {
            return raw.trim()
                .replace(Regex("[^a-zA-Z0-9_-]+"), "_")
                .trim('_')
                .ifBlank { "fail" }
        }

        internal fun csvEscape(value: String): String {
            val first = value.firstOrNull()
            val safe = if (first != null && first in charArrayOf('=', '+', '-', '@')) "'$value" else value
            val escaped = safe.replace("\"", "\"\"")
            return "\"$escaped\""
        }

        private fun formatRm(amount: Double): String =
            String.format(Locale.US, "RM %.2f", amount)

        private fun formatDecimal(amount: Double): String =
            String.format(Locale.US, "%.2f", amount)

        private fun truncate(text: String, maxLen: Int): String =
            if (text.length <= maxLen) text else text.take(maxLen - 1) + "…"
    }
}
