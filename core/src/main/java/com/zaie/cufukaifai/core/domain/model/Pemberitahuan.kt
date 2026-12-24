package com.zaie.cufukaifai.core.domain.model

import kotlinx.datetime.LocalDate
import kotlin.time.Instant

data class Pemberitahuan(
    val id: String,
    val tajuk: String,
    val subTajuk: String?,
    val kandungan: String,
    val tarikhMula: LocalDate,
    val tarikhAkhir: LocalDate,
    val jenis: JenisPemberitahuan,
    val hantarNotifikasiSistem: Boolean = false,
    val createdAt: Instant
)

enum class JenisPemberitahuan {
    PENGUMUMAN,
    DEADLINE,
    SISTEM,
    PROMO
}
