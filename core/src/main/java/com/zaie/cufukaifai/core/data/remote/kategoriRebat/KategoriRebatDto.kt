package com.zaie.cufukaifai.core.data.remote.kategoriRebat

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class KategoriRebatDto(
    val id: String? = null,
    val tahun_id: String,
    val nama: String,
    @EncodeDefault val aktif: Boolean = true,
    @EncodeDefault val susunan: Int = 0,
    val deskripsi_ringkas: String? = null,
    val created_at: Instant? = null
)
