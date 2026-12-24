package com.zaie.cufukaifai.core.domain.model

import kotlinx.datetime.LocalDate
import kotlin.time.Instant

data class Pekerjaan(
    val id: String,
    val tahunId: String,
    val namaMajikan: String,
    val noPendaftaran: String? = null,
    val tarikhMula: LocalDate? = null,
    val tarikhTamat: LocalDate? = null,
    val createdAt: Instant
)
