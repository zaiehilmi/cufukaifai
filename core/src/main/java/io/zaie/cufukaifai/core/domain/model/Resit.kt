package io.zaie.cufukaifai.core.domain.model

import kotlinx.datetime.LocalDate
import kotlin.time.Instant

data class Resit(
    val id: String,
    val kategoriId: String? = null,
    val pengecualianId: String? = null,
    val tarikh: LocalDate,
    val amaun: Double,
    val vendor: String? = null,
    val nota: String? = null,
    val gambarUrl: String? = null,
    val createdAt: Instant
)
