package com.zaie.cufukaifai.core.data.remote.pekerjaan

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class PekerjaanDto(
    val id: String? = null,
    val tahun_id: String,
    val nama_majikan: String,
    val no_pendaftaran: String? = null,
    val tarikh_mula: LocalDate? = null,
    val tarikh_tamat: LocalDate? = null,
    val created_at: Instant? = null
)
