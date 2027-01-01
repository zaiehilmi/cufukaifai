package com.zaie.cufukaifai.core.domain.usecase.cukai

import com.zaie.cufukaifai.core.domain.model.PeluangKategori
import com.zaie.cufukaifai.core.domain.model.PeluangPenjimatan
import com.zaie.cufukaifai.core.domain.model.PeluangRebatStatutori
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.core.model.PelepasanGroupModel

object KiraPeluangPenjimatan {

    fun kira(
        pendapatanBercukai: Double,
        cukaiBersih: Double,
        rebatZakatDanLain: Double,
        profil: ProfilPengguna,
        groupsRelevan: List<PelepasanGroupModel>,
        tahun: Int? = null,
    ): PeluangPenjimatan {
        val itemBolehTuntut = groupsRelevan.flatMap { group ->
            group.items
                .filter { !it.isAutoClaim && it.baki > 0.0 && it.berkaitanProfil }
                .map { item -> group.nama to item }
        }
        val jumlahBakiBolehTuntut = itemBolehTuntut.sumOf { [_, item] -> item.baki }

        if (cukaiBersih <= JadualCukaiLhdn.EPSILON_SEIMBANG) {
            return PeluangPenjimatan(
                sudahSifarCukai = true,
                jumlahBakiBolehTuntut = jumlahBakiBolehTuntut,
                potensiPenjimatanMaksimum = 0.0,
            )
        }

        val senaraiPeluang = itemBolehTuntut
            .map { [namaKumpulan, item] ->
                val bercukaiBaharu = (pendapatanBercukai - item.baki).coerceAtLeast(0.0)
                val cukaiBaharu = KiraAnggaranCukaiUseCase.kiraCukaiBersihDaripadaBercukai(
                    pendapatanBercukai = bercukaiBaharu,
                    rebatZakatDanLain = rebatZakatDanLain,
                    profil = profil,
                    tahun = tahun,
                )
                val jimat = (cukaiBersih - cukaiBaharu).coerceAtLeast(0.0)
                PeluangKategori(
                    kategoriId = item.id,
                    nama = item.nama,
                    namaKumpulan = namaKumpulan,
                    baki = item.baki,
                    hadMaksimum = item.hadMaksimum,
                    jumlahDiguna = item.jumlahDiguna,
                    anggaranPenjimatan = jimat,
                )
            }
            .filter { it.anggaranPenjimatan > JadualCukaiLhdn.EPSILON_SEIMBANG }
            .sortedWith(
                compareByDescending<PeluangKategori> { it.anggaranPenjimatan }
                    .thenByDescending { it.baki }
            )

        val bercukaiMaksimum = (pendapatanBercukai - jumlahBakiBolehTuntut).coerceAtLeast(0.0)
        val cukaiMaksimum = KiraAnggaranCukaiUseCase.kiraCukaiBersihDaripadaBercukai(
            pendapatanBercukai = bercukaiMaksimum,
            rebatZakatDanLain = rebatZakatDanLain,
            profil = profil,
            tahun = tahun,
        )
        val potensiPenjimatanMaksimum = (cukaiBersih - cukaiMaksimum).coerceAtLeast(0.0)

        val peluangRebatStatutori = if (pendapatanBercukai > JadualCukaiLhdn.HAD_PENDAPATAN_REBAT_STATUTORI) {
            val jarak = pendapatanBercukai - JadualCukaiLhdn.HAD_PENDAPATAN_REBAT_STATUTORI
            if (jarak <= jumlahBakiBolehTuntut) {
                val amaunRebat = JadualCukaiLhdn.REBAT_INDIVIDU + if (
                    profil.statusPerkahwinan == StatusPerkahwinan.BERKAHWIN &&
                    profil.pasanganTiadaPendapatan
                ) {
                    JadualCukaiLhdn.REBAT_PASANGAN
                } else {
                    0.0
                }
                PeluangRebatStatutori(
                    perluTambahPelepasan = jarak,
                    amaunRebat = amaunRebat,
                )
            } else {
                null
            }
        } else {
            null
        }

        return PeluangPenjimatan(
            sudahSifarCukai = false,
            jumlahBakiBolehTuntut = jumlahBakiBolehTuntut,
            potensiPenjimatanMaksimum = potensiPenjimatanMaksimum,
            peluangRebatStatutori = peluangRebatStatutori,
            senaraiPeluang = senaraiPeluang,
        )
    }
}
