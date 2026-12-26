package com.zaie.cufukaifai.core.domain.model

enum class ModPengiraanCukai {
    UNJURAN,
    SEBENAR,
}

enum class StatusBakiCukai {
    PULANGAN,
    BAKI_BAYAR,
    SEIMBANG,
}

data class PecahanBanjaranCukai(
    val hadBawah: Double,
    val hadAtas: Double?, // null untuk banjaran tertinggi (> RM2,000,000)
    val kadarPeratus: Double, // cth: 0.0, 1.0, 3.0, ..., 30.0
    val jumlahBercukai: Double,
    val cukaiBanjaran: Double,
)

data class AnggaranCukai(
    val tahun: Int,
    val bilBulanSlipUnik: Int,
    val modAktif: ModPengiraanCukai,
    val bolehTukarMod: Boolean,
    val pendapatanTahunan: Double,
    val pelepasanProfil: Double,
    val pelepasanResitDanSocso: Double,
    val pelepasanKwspAuto: Double,
    val jumlahPelepasan: Double,
    val pendapatanBercukai: Double,
    val cukaiKasar: Double,
    val pecahanBanjaran: List<PecahanBanjaranCukai>,
    val rebatIndividu: Double,
    val rebatPasangan: Double,
    val rebatZakatDanLain: Double,
    val jumlahRebatDipakai: Double,
    val cukaiBersih: Double,
    val pcbTahunan: Double,
    val statusBaki: StatusBakiCukai,
    val amaunBakiAtauPulangan: Double,
    val kadarMarginal: Double,
    val kadarEfektif: Double,
    val penjimatanProfil: Double,
    val profil: ProfilPengguna,
    val peluangPenjimatan: PeluangPenjimatan? = null,
    val semakanPcb: SemakanPcb? = null,
)
