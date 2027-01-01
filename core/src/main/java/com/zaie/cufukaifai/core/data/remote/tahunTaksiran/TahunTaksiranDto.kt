package com.zaie.cufukaifai.core.data.remote.tahunTaksiran

import com.zaie.cufukaifai.core.data.remote.enum.TahunStatusDto
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class TahunTaksiranDto(
    val id: String? = null,
    val tahun: Int,
    val tarikh_mula: LocalDate,
    val tarikh_akhir: LocalDate,
    val tarikh_expire: LocalDate,
    val tarikh_akhir_tuntutan: LocalDate? = null,
    val status: TahunStatusDto,
    val created_at: Instant? = null,
    val deleted_at: Instant? = null,
)
