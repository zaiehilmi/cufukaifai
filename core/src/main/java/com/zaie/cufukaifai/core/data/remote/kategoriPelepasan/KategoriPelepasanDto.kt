package com.zaie.cufukaifai.core.data.remote.kategoriPelepasan

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class KategoriPelepasanDto(
    val id: String? = null,
    val tahun_id: String,
    val kod: String,
    val nama: String,
    @EncodeDefault val had_maksimum: Double = 0.00,
    @EncodeDefault val aktif: Boolean = true,
    @EncodeDefault val is_auto_claim: Boolean = false,
    @EncodeDefault val susunan: Int = 0,
    val deskripsi_ringkas: String? = null,
    val contoh_item: List<String>? = null,
    val created_at: Instant? = null
)
