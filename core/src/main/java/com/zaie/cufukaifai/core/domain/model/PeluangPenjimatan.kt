package com.zaie.cufukaifai.core.domain.model

data class PeluangKategori(
    val kategoriId: String,
    val nama: String,
    val namaKumpulan: String,
    val baki: Double,
    val hadMaksimum: Double,
    val jumlahDiguna: Double,
    val anggaranPenjimatan: Double,
)

data class PeluangRebatStatutori(
    val perluTambahPelepasan: Double,
    val amaunRebat: Double,
)

data class PeluangPenjimatan(
    val sudahSifarCukai: Boolean,
    val jumlahBakiBolehTuntut: Double,
    val potensiPenjimatanMaksimum: Double,
    val peluangRebatStatutori: PeluangRebatStatutori? = null,
    val senaraiPeluang: List<PeluangKategori> = emptyList(),
)
