package io.zaie.cufukaifai.core.data.remote.resit

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class ResitDto(
    val id: String? = null,
    val kategori_id: String? = null,
    val kategori_pengecualian_id: String? = null,
    val tarikh: LocalDate,
    val amaun: Double = 0.00,
    val vendor: String? = null,
    val nota: String? = null,
    val gambar_url: String? = null,
    val created_at: Instant? = null
)
