package com.zaie.cufukaifai.core.domain.usecase.cukai

import com.zaie.cufukaifai.core.domain.model.PeluangRebatStatutori
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.model.PelepasanGroupModel
import com.zaie.cufukaifai.core.model.PelepasanItemModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KiraPeluangPenjimatanTest {

    private fun buatItem(
        id: String,
        nama: String,
        had: Double,
        diguna: Double = 0.0,
        isAutoClaim: Boolean = false,
        kod: String = "LAIN",
    ) = PelepasanItemModel(
        id = id,
        kod = kod,
        nama = nama,
        hadMaksimum = had,
        jumlahDiguna = diguna,
        isAutoClaim = isAutoClaim,
    )

    @Test
    fun `cukai bersih sifar memulangkan sudahSifarCukai tanpa potensi penjimatan`() {
        val groups = listOf(
            PelepasanGroupModel(
                nama = "Gaya Hidup",
                items = listOf(buatItem("g1", "Gaya Hidup", had = 2500.0)),
            )
        )

        val hasil = KiraPeluangPenjimatan.kira(
            pendapatanBercukai = 20_000.0,
            cukaiBersih = 0.0,
            rebatZakatDanLain = 0.0,
            profil = ProfilPengguna(),
            groupsRelevan = groups,
        )

        assertTrue(hasil.sudahSifarCukai)
        assertEquals(0.0, hasil.potensiPenjimatanMaksimum, 0.01)
        assertTrue(hasil.senaraiPeluang.isEmpty())
    }

    @Test
    fun `mengecualikan item auto claim dan baki sifar`() {
        val groups = listOf(
            PelepasanGroupModel(
                nama = "Lain",
                items = listOf(
                    buatItem("auto", "Individu", had = 9000.0, diguna = 0.0, isAutoClaim = true),
                    buatItem("penuh", "Perubatan", had = 1000.0, diguna = 1000.0),
                    buatItem("aktif", "Gaya Hidup", had = 2500.0, diguna = 500.0),
                ),
            )
        )

        val hasil = KiraPeluangPenjimatan.kira(
            pendapatanBercukai = 60_000.0,
            cukaiBersih = 2_600.0,
            rebatZakatDanLain = 0.0,
            profil = ProfilPengguna(),
            groupsRelevan = groups,
        )

        assertFalse(hasil.sudahSifarCukai)
        assertEquals(listOf("aktif"), hasil.senaraiPeluang.map { it.kategoriId })
        assertEquals(2000.0, hasil.jumlahBakiBolehTuntut, 0.01)
    }

    @Test
    fun `mengesan pembukaan rebat statutori pada sempadan RM35000`() {
        val cukaiSemasa = KiraAnggaranCukaiUseCase.kiraCukaiBersihDaripadaBercukai(
            pendapatanBercukai = 36_000.0,
            rebatZakatDanLain = 0.0,
            profil = ProfilPengguna(),
        )
        assertEquals(660.0, cukaiSemasa, 0.01)

        val groups = listOf(
            PelepasanGroupModel(
                nama = "Gaya Hidup",
                items = listOf(buatItem("g1", "Gaya Hidup", had = 2500.0, diguna = 1000.0)),
            )
        )

        val hasil = KiraPeluangPenjimatan.kira(
            pendapatanBercukai = 36_000.0,
            cukaiBersih = cukaiSemasa,
            rebatZakatDanLain = 0.0,
            profil = ProfilPengguna(),
            groupsRelevan = groups,
        )

        // 36,000 -> 34,500: cukai kasar 585 - rebat individu 400 = 185; jimat 660 - 185 = 475
        assertEquals(475.0, hasil.senaraiPeluang.single().anggaranPenjimatan, 0.01)
        assertEquals(475.0, hasil.potensiPenjimatanMaksimum, 0.01)
        assertEquals(PeluangRebatStatutori(1_000.0, 400.0), hasil.peluangRebatStatutori)
    }

    @Test
    fun `penjimatan tidak melebihi cukai bersih dan disusun tertinggi dahulu`() {
        val cukaiSemasa = KiraAnggaranCukaiUseCase.kiraCukaiBersihDaripadaBercukai(
            pendapatanBercukai = 35_000.0,
            rebatZakatDanLain = 0.0,
            profil = ProfilPengguna(),
        )
        assertEquals(200.0, cukaiSemasa, 0.01)

        val groups = listOf(
            PelepasanGroupModel(
                nama = "Umum",
                items = listOf(
                    buatItem("kecil", "Sukan", had = 1000.0, diguna = 0.0),
                    buatItem("besar", "Perubatan", had = 8000.0, diguna = 0.0),
                ),
            )
        )

        val hasil = KiraPeluangPenjimatan.kira(
            pendapatanBercukai = 35_000.0,
            cukaiBersih = cukaiSemasa,
            rebatZakatDanLain = 0.0,
            profil = ProfilPengguna(),
            groupsRelevan = groups,
        )

        assertEquals(listOf("besar", "kecil"), hasil.senaraiPeluang.map { it.kategoriId })
        assertEquals(200.0, hasil.senaraiPeluang.first().anggaranPenjimatan, 0.01)
        assertEquals(200.0, hasil.potensiPenjimatanMaksimum, 0.01)
    }
}
