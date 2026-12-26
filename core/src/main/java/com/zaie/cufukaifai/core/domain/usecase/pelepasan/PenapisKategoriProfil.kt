package com.zaie.cufukaifai.core.domain.usecase.pelepasan

import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan

enum class SebabTidakBerkaitan(val label: String) {
    TIADA_ANAK("Memerlukan tanggungan anak"),
    BUKAN_BERKAHWIN("Khusus untuk yang berkahwin"),
    BUKAN_OKU("Khusus untuk individu OKU"),
}

object PenapisKategoriProfil {
    private val KOD_ANAK = setOf(
        "ANAK",
        "SSPN",
        "TASKA",
        "TADIKA",
        "PENYUSUAN",
        "ANAK_IPT",
        "ANAK_OKU",
        "PENJAGAAN_ANAK",
    )
    private val KATA_KUNCI_ANAK = listOf(
        "sspn",
        "simpanan pendidikan",
        "taska",
        "tadika",
        "taman asuhan",
        "prasekolah",
        "penyusuan",
        "susu ibu",
        "breastfeeding",
    )

    private val KOD_PASANGAN = setOf(
        "PASANGAN",
        "SUAMI_ISTERI",
        "ISTERI",
        "SUAMI",
        "PASANGAN_OKU",
        "ALIMONI",
    )
    private val KATA_KUNCI_PASANGAN = listOf(
        "pasangan",
        "suami",
        "isteri",
        "alimoni",
    )

    private val KOD_OKU = setOf(
        "OKU",
        "INDIVIDU_OKU",
        "PERALATAN_OKU",
        "ALAT_OKU",
    )

    private val KATA_UMUM_DIRI = listOf("diri", "sendiri", "ibu bapa", "ibubapa")
    private val KATA_UMUM_CAMPURAN = listOf("perubatan", "insurans", "gaya hidup", "sukan")

    fun nilaiSebabTidakBerkaitan(
        id: String,
        kod: String,
        nama: String,
        jumlahDiguna: Double,
        profil: ProfilPengguna,
    ): SebabTidakBerkaitan? {
        if (PelepasanDinamikFactory.isDinamikId(id) || jumlahDiguna > 0.0) return null

        val kodNorm = kod.uppercase().trim()
        val namaNorm = nama.lowercase().trim()
        val adaKataUmumDiri = KATA_UMUM_DIRI.any { it in namaNorm }
        val kategoriUmumCampuran = KATA_UMUM_CAMPURAN.any { it in namaNorm }

        val isKategoriAnak = kodNorm in KOD_ANAK ||
            kodNorm.startsWith("ANAK_") ||
            KATA_KUNCI_ANAK.any { it in namaNorm } ||
            ("anak" in namaNorm && !adaKataUmumDiri && !kategoriUmumCampuran)
        if (isKategoriAnak && profil.bilanganAnak <= 0) {
            return SebabTidakBerkaitan.TIADA_ANAK
        }

        val isKategoriPasangan = kodNorm in KOD_PASANGAN ||
            (KATA_KUNCI_PASANGAN.any { it in namaNorm } && !adaKataUmumDiri && !kategoriUmumCampuran)
        if (isKategoriPasangan && profil.statusPerkahwinan != StatusPerkahwinan.BERKAHWIN) {
            return SebabTidakBerkaitan.BUKAN_BERKAHWIN
        }

        val isKategoriOku = kodNorm in KOD_OKU ||
            (("oku" in namaNorm || "kurang upaya" in namaNorm) &&
                "ibu bapa" !in namaNorm &&
                "ibubapa" !in namaNorm)
        if (isKategoriOku && !profil.isOku) {
            return SebabTidakBerkaitan.BUKAN_OKU
        }

        return null
    }
}
