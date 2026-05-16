package io.zaie.cufukaifai.core.data.remote.tahunTaksiran

import io.zaie.cufukaifai.core.data.remote.enum.TahunStatusDto
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class TahunTaksiranDto(
    val id: String,
    val tahun: Int,
    val tarikh_mula: LocalDate,
    val tarikh_akhir: LocalDate,
    val tarikh_expire: LocalDate,
    val status: TahunStatusDto,
    val created_at: Instant
)
