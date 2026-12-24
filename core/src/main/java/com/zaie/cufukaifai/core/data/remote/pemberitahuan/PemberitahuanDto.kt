package com.zaie.cufukaifai.core.data.remote.pemberitahuan

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class PemberitahuanDto(
    val id: String? = null,
    val tajuk: String,
    val sub_tajuk: String? = null,
    val kandungan: String,
    val tarikh_mula: LocalDate,
    val tarikh_akhir: LocalDate,
    val jenis: String,
    val hantar_notifikasi_sistem: Boolean = false,
    val created_at: Instant? = null
)
