package io.zaie.cufukaifai.core.domain.model

import kotlin.time.Instant

data class KategoriPelepasan(
    val id: String,
    val tahunId: String,
    val kod: String,
    val nama: String,
    val hadMaksimum: Double,
    val aktif: Boolean,
    val isCustom: Boolean,
    val isAutoClaim: Boolean = false,
    val susunan: Int,
    val deskripsiRingkas: String? = null,
    val contohItem: List<String>? = null,
    val createdAt: Instant
)
