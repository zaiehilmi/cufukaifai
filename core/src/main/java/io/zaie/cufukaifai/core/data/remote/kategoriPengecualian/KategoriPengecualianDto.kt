package io.zaie.cufukaifai.core.data.remote.kategoriPengecualian

import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class KategoriPengecualianDto(
    val id: String? = null,
    val tahun_id: String,
    val nama: String,
    val aktif: Boolean = true,
    val susunan: Int = 0,
    val deskripsi_ringkas: String? = null,
    val created_at: Instant? = null
)
