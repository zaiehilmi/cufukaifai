package io.zaie.cufukaifai.core.domain.model

data class KategoriPengecualian(
    val id: String,
    val tahunId: String,
    val nama: String,
    val aktif: Boolean = true,
    val susunan: Int = 0,
    val deskripsiRingkas: String? = null,
    val jumlahTerkumpul: Double = 0.0
)
