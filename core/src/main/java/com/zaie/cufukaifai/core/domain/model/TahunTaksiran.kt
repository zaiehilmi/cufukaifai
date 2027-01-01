package com.zaie.cufukaifai.core.domain.model

import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.utils.DataError
import com.zaie.cufukaifai.core.util.sekarang
import com.zaie.cufukaifai.core.util.tarikhHariIni
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

const val TEMPOH_SIMPANAN_PADAM_HARI: Int = 30

data class TahunTaksiran(
    val id: String,
    val tahun: Int,
    val tarikhMula: LocalDate,
    val tarikhAkhir: LocalDate,
    val tarikhExpire: LocalDate,
    val tarikhAkhirTuntutan: LocalDate? = null,
    val status: TahunStatus,
    val createdAt: Instant,
    val deletedAt: Instant? = null,
)

val TahunTaksiran.adalahDipadam: Boolean
    get() = deletedAt != null

fun TahunTaksiran.tarikhPadamKekal(): Instant? =
    deletedAt?.plus(TEMPOH_SIMPANAN_PADAM_HARI.days)

fun TahunTaksiran.sudahTamatTempohPadam(masaSemasa: Instant = sekarang()): Boolean =
    tarikhPadamKekal()?.let { masaSemasa >= it } == true

fun TahunTaksiran.bakiHariSebelumPadamKekal(masaSemasa: Instant = sekarang()): Int {
    val tarikhTamat = tarikhPadamKekal() ?: return 0
    val baki = tarikhTamat - masaSemasa
    if (baki <= Duration.ZERO) return 0
    val sehariMs = 1.days.inWholeMilliseconds
    return (((baki.inWholeMilliseconds + sehariMs - 1L) / sehariMs).toInt())
        .coerceIn(1, TEMPOH_SIMPANAN_PADAM_HARI)
}

fun TahunTaksiran.belumBermula(hariIni: LocalDate = tarikhHariIni()): Boolean =
    hariIni < tarikhMula

fun TahunTaksiran.sudahBermula(hariIni: LocalDate = tarikhHariIni()): Boolean =
    !belumBermula(hariIni)

fun TahunTaksiran.perluAmaranFinalisasi(): Boolean =
    status == TahunStatus.FINALIZED || status == TahunStatus.ARCHIVED

fun TahunTaksiran.tarikhSahUntukResit(tarikhResit: LocalDate): Boolean =
    tarikhResit in tarikhMula..tarikhAkhir

fun TahunTaksiran.semakRalatMuatNaikResit(
    tarikhResit: LocalDate,
    hariIni: LocalDate = tarikhHariIni(),
): DataError? = when {
    belumBermula(hariIni) -> DataError.ReceiptYearNotStarted(tahun)
    !tarikhSahUntukResit(tarikhResit) -> DataError.ReceiptDateOutOfRange(tahun)
    else -> null
}

fun TahunTaksiran.semakKelayakanMuatNaikResit(
    tarikhResit: LocalDate,
    hariIni: LocalDate = tarikhHariIni(),
): String? = semakRalatMuatNaikResit(tarikhResit, hariIni)?.asString()

fun List<TahunTaksiran>.pilihTahunLalai(hariIni: LocalDate = tarikhHariIni()): TahunTaksiran? =
    find { it.tahun == hariIni.year }
        ?: filter { it.sudahBermula(hariIni) }.maxByOrNull { it.tahun }
        ?: minByOrNull { it.tahun }

fun bolehPratontonTahunAkanDatang(hariIni: LocalDate = tarikhHariIni()): Boolean =
    hariIni.month.number == 12
