package com.zaie.cufukaifai.core.domain.usecase.pelepasan

import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.core.util.sekarang

enum class JenisPelepasanDinamik {
    INDIVIDU,
    PASANGAN,
    ANAK,
    OKU,
}

object PelepasanDinamikFactory {

    private const val PREFIX = "dinamik:"
    private const val TYPE_INDIVIDU = "individu"
    private const val TYPE_PASANGAN = "pasangan"
    private const val TYPE_ANAK = "anak"
    private const val TYPE_OKU = "oku"

    fun jenisBagi(kategoriId: String): JenisPelepasanDinamik? = when {
        kategoriId.startsWith("$PREFIX$TYPE_INDIVIDU:") -> JenisPelepasanDinamik.INDIVIDU
        kategoriId.startsWith("$PREFIX$TYPE_PASANGAN:") -> JenisPelepasanDinamik.PASANGAN
        kategoriId.startsWith("$PREFIX$TYPE_ANAK:") -> JenisPelepasanDinamik.ANAK
        kategoriId.startsWith("$PREFIX$TYPE_OKU:") -> JenisPelepasanDinamik.OKU
        else -> null
    }

    const val HAD_INDIVIDU_SEBELUM_2027 = 9000.0
    const val HAD_INDIVIDU_2027 = 12000.0
    const val HAD_INDIVIDU = HAD_INDIVIDU_SEBELUM_2027
    const val HAD_PASANGAN = 4000.0
    const val HAD_PER_ANAK = 2000.0
    const val HAD_OKU_SEBELUM_2025 = 6000.0
    const val HAD_OKU_2025 = 7000.0
    const val HAD_OKU = HAD_OKU_2025

    fun hadIndividuBagi(tahun: Int?): Double =
        if (tahun != null && tahun >= 2027) HAD_INDIVIDU_2027 else HAD_INDIVIDU_SEBELUM_2027

    fun hadOkuBagi(tahun: Int?): Double =
        if (tahun != null && tahun < 2025) HAD_OKU_SEBELUM_2025 else HAD_OKU_2025

    fun isDinamikId(kategoriId: String): Boolean = kategoriId.startsWith(PREFIX)

    fun isIndividuId(kategoriId: String): Boolean =
        kategoriId.startsWith("$PREFIX$TYPE_INDIVIDU:")

    fun ekstrakTahunId(kategoriId: String): String? {
        if (!isDinamikId(kategoriId)) return null
        val parts = kategoriId.split(":")
        return parts.getOrNull(2)?.takeIf { it.isNotBlank() }
    }

    fun janaKategori(
        bagiTahunId: String,
        profil: ProfilPengguna,
        kodSediaAda: Set<String> = emptySet(),
        tahun: Int? = null,
    ): List<KategoriPelepasan> {
        val now = sekarang()
        val kodUpper = kodSediaAda.map { it.uppercase() }.toSet()
        val result = mutableListOf<KategoriPelepasan>()

        if ("INDIVIDU" !in kodUpper) {
            result += KategoriPelepasan(
                id = "$PREFIX$TYPE_INDIVIDU:$bagiTahunId",
                tahunId = bagiTahunId,
                kod = "PROFIL_INDIVIDU",
                nama = "Individu & Saudara Tanggungan",
                hadMaksimum = hadIndividuBagi(tahun),
                aktif = true,
                isAutoClaim = true,
                susunan = -100,
                deskripsiRingkas = "Pelepasan asas automatik untuk setiap pembayar cukai individu di Malaysia.",
                contohItem = listOf("Layak secara automatik", "Tiada resit diperlukan"),
                createdAt = now,
            )
        }

        if (profil.statusPerkahwinan == StatusPerkahwinan.BERKAHWIN &&
            profil.pasanganTiadaPendapatan &&
            "PASANGAN" !in kodUpper
        ) {
            result += KategoriPelepasan(
                id = "$PREFIX$TYPE_PASANGAN:$bagiTahunId",
                tahunId = bagiTahunId,
                kod = "PROFIL_KELUARGA",
                nama = "Pasangan Tiada Pendapatan",
                hadMaksimum = HAD_PASANGAN,
                aktif = true,
                isAutoClaim = true,
                susunan = -99,
                deskripsiRingkas = "Pelepasan automatik berdasarkan profil peribadi bagi pasangan yang tiada punca pendapatan atau memilih taksiran bersama.",
                contohItem = listOf("Berdasarkan Profil Tahun Taksiran", "Tiada resit diperlukan"),
                createdAt = now,
            )
        }

        if (profil.bilanganAnak > 0 && "ANAK" !in kodUpper) {
            val jumlahAnak = profil.bilanganAnak * HAD_PER_ANAK
            result += KategoriPelepasan(
                id = "$PREFIX$TYPE_ANAK:$bagiTahunId",
                tahunId = bagiTahunId,
                kod = "PROFIL_KELUARGA",
                nama = "Tanggungan Anak (${profil.bilanganAnak} orang)",
                hadMaksimum = jumlahAnak,
                aktif = true,
                isAutoClaim = true,
                susunan = -98,
                deskripsiRingkas = "Pelepasan asas RM2,000 bagi setiap anak yang belum berkahwin dan berumur di bawah 18 tahun (dikira secara dinamik daripada profil anda).",
                contohItem = listOf("${profil.bilanganAnak} × RM2,000", "Berdasarkan Profil Tahun Taksiran"),
                createdAt = now,
            )
        }

        if (profil.isOku && "OKU" !in kodUpper) {
            result += KategoriPelepasan(
                id = "$PREFIX$TYPE_OKU:$bagiTahunId",
                tahunId = bagiTahunId,
                kod = "PROFIL_INDIVIDU",
                nama = "Individu Kurang Upaya (OKU)",
                hadMaksimum = hadOkuBagi(tahun),
                aktif = true,
                isAutoClaim = true,
                susunan = -97,
                deskripsiRingkas = "Pelepasan tambahan automatik untuk pembayar cukai individu yang berdaftar sebagai OKU dengan Jabatan Kebajikan Masyarakat (JKM).",
                contohItem = listOf("Kad OKU JKM", "Berdasarkan Profil Tahun Taksiran"),
                createdAt = now,
            )
        }

        return result
    }

    fun dapatkanKategori(
        kategoriId: String,
        profil: ProfilPengguna,
        tahun: Int? = null,
    ): KategoriPelepasan? {
        val tahunId = ekstrakTahunId(kategoriId) ?: return null
        return janaKategori(bagiTahunId = tahunId, profil = profil, tahun = tahun)
            .find { it.id == kategoriId }
    }
}
