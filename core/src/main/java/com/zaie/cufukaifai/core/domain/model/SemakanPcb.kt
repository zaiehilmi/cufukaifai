package com.zaie.cufukaifai.core.domain.model

enum class StatusSemakanPcb {
    SELARAS,
    TERLEBIH_POTONG,
    TERKURANG_POTONG,
}

enum class PuncaSemakanPcb {
    CUKAI_SIFAR_PCB_MASIH_DIPOTONG,
    PROFIL_KELUARGA_OKU_BELUM_KEMASKINI,
    PELEPASAN_ATAU_ZAKAT_TP1,
    PCB_KURANG_DARIPADA_ANGGARAN,
}

data class SemakanPcb(
    val status: StatusSemakanPcb,
    val pcbBulananPurata: Double,
    val cukaiBulananAnggaran: Double,
    val bezaBulanan: Double,
    val bezaTahunan: Double,
    val punca: PuncaSemakanPcb?,
    val bilBulanRujukan: Int,
    val adalahUnjuran: Boolean,
)
