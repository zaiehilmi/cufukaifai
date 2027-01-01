package com.zaie.cufukaifai.core.domain.usecase.cukai

import com.zaie.cufukaifai.core.domain.model.PecahanBanjaranCukai

/**
 * Jadual kadar cukai pendapatan progresif LHDN Malaysia (Individu Bermastautin,
 * YA 2023–2026 dan YA 2027+ / Belanjawan 2027) dan had statutori berkaitan.
 * Diasingkan di sini supaya mudah diselenggara setiap Belanjawan.
 */
object JadualCukaiLhdn {

    const val HAD_PENDAPATAN_REBAT_STATUTORI = 35_000.0
    const val REBAT_INDIVIDU = 400.0
    const val REBAT_PASANGAN = 400.0
    const val HAD_KWSP_AUTO = 4_000.0
    const val EPSILON_SEIMBANG = 0.005

    data class BanjaranCukai(
        val hadBawah: Double,
        val hadAtas: Double?,
        val kadarPeratus: Double,
    )

    data class HasilJadualCukai(
        val cukaiKasar: Double,
        val kadarMarginal: Double,
        val pecahanBanjaran: List<PecahanBanjaranCukai>,
    )

    val banjaranProgresif: List<BanjaranCukai> = listOf(
        BanjaranCukai(hadBawah = 0.0, hadAtas = 5_000.0, kadarPeratus = 0.0),
        BanjaranCukai(hadBawah = 5_000.0, hadAtas = 20_000.0, kadarPeratus = 1.0),
        BanjaranCukai(hadBawah = 20_000.0, hadAtas = 35_000.0, kadarPeratus = 3.0),
        BanjaranCukai(hadBawah = 35_000.0, hadAtas = 50_000.0, kadarPeratus = 6.0),
        BanjaranCukai(hadBawah = 50_000.0, hadAtas = 70_000.0, kadarPeratus = 11.0),
        BanjaranCukai(hadBawah = 70_000.0, hadAtas = 100_000.0, kadarPeratus = 19.0),
        BanjaranCukai(hadBawah = 100_000.0, hadAtas = 400_000.0, kadarPeratus = 25.0),
        BanjaranCukai(hadBawah = 400_000.0, hadAtas = 600_000.0, kadarPeratus = 26.0),
        BanjaranCukai(hadBawah = 600_000.0, hadAtas = 2_000_000.0, kadarPeratus = 28.0),
        BanjaranCukai(hadBawah = 2_000_000.0, hadAtas = null, kadarPeratus = 30.0),
    )

    val banjaranProgresif2027: List<BanjaranCukai> = listOf(
        BanjaranCukai(hadBawah = 0.0, hadAtas = 5_000.0, kadarPeratus = 0.0),
        BanjaranCukai(hadBawah = 5_000.0, hadAtas = 20_000.0, kadarPeratus = 1.0),
        BanjaranCukai(hadBawah = 20_000.0, hadAtas = 35_000.0, kadarPeratus = 3.0),
        BanjaranCukai(hadBawah = 35_000.0, hadAtas = 50_000.0, kadarPeratus = 6.0),
        BanjaranCukai(hadBawah = 50_000.0, hadAtas = 70_000.0, kadarPeratus = 11.0),
        BanjaranCukai(hadBawah = 70_000.0, hadAtas = 100_000.0, kadarPeratus = 18.0),
        BanjaranCukai(hadBawah = 100_000.0, hadAtas = 150_000.0, kadarPeratus = 24.0),
        BanjaranCukai(hadBawah = 150_000.0, hadAtas = 400_000.0, kadarPeratus = 25.0),
        BanjaranCukai(hadBawah = 400_000.0, hadAtas = 600_000.0, kadarPeratus = 26.0),
        BanjaranCukai(hadBawah = 600_000.0, hadAtas = 1_000_000.0, kadarPeratus = 28.0),
        BanjaranCukai(hadBawah = 1_000_000.0, hadAtas = null, kadarPeratus = 30.0),
    )

    fun banjaranProgresifBagi(tahun: Int? = null): List<BanjaranCukai> =
        if (tahun != null && tahun >= 2027) banjaranProgresif2027 else banjaranProgresif

    fun kiraCukai(pendapatanBercukai: Double, tahun: Int? = null): HasilJadualCukai {
        if (pendapatanBercukai <= 0.0) {
            return HasilJadualCukai(
                cukaiKasar = 0.0,
                kadarMarginal = 0.0,
                pecahanBanjaran = emptyList(),
            )
        }

        val pecahan = mutableListOf<PecahanBanjaranCukai>()
        var cukaiKasar = 0.0
        var kadarMarginal = 0.0

        for (banjaran in banjaranProgresifBagi(tahun)) {
            val jumlahDalamBanjaran = if (banjaran.hadAtas == null) {
                (pendapatanBercukai - banjaran.hadBawah).coerceAtLeast(0.0)
            } else {
                (minOf(pendapatanBercukai, banjaran.hadAtas) - banjaran.hadBawah).coerceAtLeast(0.0)
            }

            if (jumlahDalamBanjaran <= 0.0) continue

            val cukaiBanjaran = jumlahDalamBanjaran * (banjaran.kadarPeratus / 100.0)
            cukaiKasar += cukaiBanjaran
            kadarMarginal = banjaran.kadarPeratus
            pecahan += PecahanBanjaranCukai(
                hadBawah = banjaran.hadBawah,
                hadAtas = banjaran.hadAtas,
                kadarPeratus = banjaran.kadarPeratus,
                jumlahBercukai = jumlahDalamBanjaran,
                cukaiBanjaran = cukaiBanjaran,
            )
        }

        return HasilJadualCukai(
            cukaiKasar = cukaiKasar,
            kadarMarginal = kadarMarginal,
            pecahanBanjaran = pecahan,
        )
    }
}
