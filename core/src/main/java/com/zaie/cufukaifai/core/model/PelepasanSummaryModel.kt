package com.zaie.cufukaifai.core.model

import com.zaie.cufukaifai.core.util.formatKod

data class PelepasanItemModel(
    val id: String,
    val kod: String,
    val nama: String,
    val hadMaksimum: Double,
    val jumlahDiguna: Double,
    val isAutoClaim: Boolean = false,
    val deskripsi: String = "",
    val contohItem: List<String> = emptyList(),
    val sebabTidakBerkaitan: String? = null,
) {
    val kodFormat: String get() = kod.formatKod()
    val berkaitanProfil: Boolean get() = sebabTidakBerkaitan == null

    val baki: Double get() = (hadMaksimum - jumlahDiguna).coerceAtLeast(0.0)
    val peratusan: Float
        get() = if (hadMaksimum > 0) (jumlahDiguna / hadMaksimum).toFloat().coerceIn(0f, 1f) else 0f
}

data class PelepasanGroupModel(
    val nama: String,
    val items: List<PelepasanItemModel>,
) {
    val jumlahDiguna: Double get() = items.sumOf { it.jumlahDiguna }
    val hadMaksimum: Double get() = items.sumOf { it.hadMaksimum }
}
