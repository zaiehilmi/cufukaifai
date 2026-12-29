package com.zaie.cufukaifai.core.domain.model

import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.util.tarikhHariIni
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlin.time.Instant

data class TahunTaksiran(
    val id: String,
    val tahun: Int,
    val tarikhMula: LocalDate,
    val tarikhAkhir: LocalDate,
    val tarikhExpire: LocalDate,
    val tarikhAkhirTuntutan: LocalDate? = null,
    val status: TahunStatus,
    val createdAt: Instant
)

fun TahunTaksiran.belumBermula(hariIni: LocalDate = tarikhHariIni()): Boolean =
    hariIni < tarikhMula

fun TahunTaksiran.sudahBermula(hariIni: LocalDate = tarikhHariIni()): Boolean =
    !belumBermula(hariIni)

fun TahunTaksiran.perluAmaranFinalisasi(): Boolean =
    status == TahunStatus.FINALIZED || status == TahunStatus.ARCHIVED

fun TahunTaksiran.tarikhSahUntukResit(tarikhResit: LocalDate): Boolean =
    tarikhResit in tarikhMula..tarikhAkhir

fun TahunTaksiran.semakKelayakanMuatNaikResit(
    tarikhResit: LocalDate,
    hariIni: LocalDate = tarikhHariIni(),
): String? = when {
    belumBermula(hariIni) ->
        "Tahun Taksiran $tahun belum bermula. Muat naik resit dibuka mulai 1 Januari $tahun."
    !tarikhSahUntukResit(tarikhResit) ->
        "Tarikh resit mestilah antara 1 Januari $tahun hingga 31 Disember $tahun."
    else -> null
}

fun List<TahunTaksiran>.pilihTahunLalai(hariIni: LocalDate = tarikhHariIni()): TahunTaksiran? =
    find { it.tahun == hariIni.year }
        ?: filter { it.sudahBermula(hariIni) }.maxByOrNull { it.tahun }
        ?: minByOrNull { it.tahun }

fun bolehPratontonTahunAkanDatang(hariIni: LocalDate = tarikhHariIni()): Boolean =
    hariIni.month.number == 12
