package io.zaie.cufukaifai.core.domain.model

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

data class Pemberitahuan(
    val id: String,
    val tajuk: String,
    val subTajuk: String?,
    val kandungan: String,
    val tarikhMula: LocalDate,
    val tarikhAkhir: LocalDate,
    val jenis: JenisPemberitahuan,
    val createdAt: Instant
)

enum class JenisPemberitahuan {
    PENGUMUMAN,
    DEADLINE,
    SISTEM,
    PROMO
}
