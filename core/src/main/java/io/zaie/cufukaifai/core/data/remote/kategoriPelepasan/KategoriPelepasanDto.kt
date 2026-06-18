package io.zaie.cufukaifai.core.data.remote.kategoriPelepasan

import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class KategoriPelepasanDto(
    val id: String? = null,
    val tahun_id: String,
    val kod: String,
    val nama: String,
    val had_maksimum: Double = 0.00,
    val aktif: Boolean = true,
    val is_custom: Boolean = false,
    val is_auto_claim: Boolean = false,
    val susunan: Int = 0,
    val deskripsi_ringkas: String? = null,
    val contoh_item: List<String>? = null,
    val created_at: Instant? = null
)
