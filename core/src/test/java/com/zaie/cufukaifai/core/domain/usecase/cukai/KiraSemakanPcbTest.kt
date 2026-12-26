package com.zaie.cufukaifai.core.domain.usecase.cukai

import com.zaie.cufukaifai.core.domain.model.ModPengiraanCukai
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.PuncaSemakanPcb
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.core.domain.model.StatusSemakanPcb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KiraSemakanPcbTest {

    @Test
    fun `mod SEBENAR dengan kurang 12 bulan memulangkan null`() {
        val hasil = KiraSemakanPcb.kira(
            modAktif = ModPengiraanCukai.SEBENAR,
            bilBulanSlipUnik = 6,
            pcbTahunan = 3_000.0,
            cukaiBersih = 1_000.0,
            pelepasanResitDanSocso = 0.0,
            rebatZakatDanLain = 0.0,
            profil = ProfilPengguna(),
        )
        assertNull(hasil)
    }

    @Test
    fun `mod SEBENAR dengan 12 bulan penuh memulangkan hasil tepat bukan unjuran`() {
        val hasil = KiraSemakanPcb.kira(
            modAktif = ModPengiraanCukai.SEBENAR,
            bilBulanSlipUnik = 12,
            pcbTahunan = 3_600.0,
            cukaiBersih = 1_800.0,
            pelepasanResitDanSocso = 0.0,
            rebatZakatDanLain = 0.0,
            profil = ProfilPengguna(),
        )
        assertNotNull(hasil)
        assertEquals(StatusSemakanPcb.TERLEBIH_POTONG, hasil!!.status)
        assertFalse(hasil.adalahUnjuran)
        assertEquals(12, hasil.bilBulanRujukan)
        assertEquals(300.0, hasil.pcbBulananPurata, 0.01)
        assertEquals(150.0, hasil.cukaiBulananAnggaran, 0.01)
        assertEquals(150.0, hasil.bezaBulanan, 0.01)
        assertEquals(1_800.0, hasil.bezaTahunan, 0.01)
    }

    @Test
    fun `sempadan RM599_99 selaras manakala RM600 terlebih potong`() {
        val selaras = KiraSemakanPcb.kira(
            modAktif = ModPengiraanCukai.UNJURAN,
            bilBulanSlipUnik = 6,
            pcbTahunan = 2_599.99,
            cukaiBersih = 2_000.0,
            pelepasanResitDanSocso = 0.0,
            rebatZakatDanLain = 0.0,
            profil = ProfilPengguna(),
        )!!
        assertEquals(StatusSemakanPcb.SELARAS, selaras.status)
        assertNull(selaras.punca)

        val terlebih = KiraSemakanPcb.kira(
            modAktif = ModPengiraanCukai.UNJURAN,
            bilBulanSlipUnik = 6,
            pcbTahunan = 2_600.0,
            cukaiBersih = 2_000.0,
            pelepasanResitDanSocso = 0.0,
            rebatZakatDanLain = 0.0,
            profil = ProfilPengguna(),
        )!!
        assertEquals(StatusSemakanPcb.TERLEBIH_POTONG, terlebih.status)
        assertTrue(terlebih.adalahUnjuran)
    }

    @Test
    fun `nisbah kurang 25 peratus kekal selaras walaupun beza lebih RM600`() {
        val hasil = KiraSemakanPcb.kira(
            modAktif = ModPengiraanCukai.SEBENAR,
            bilBulanSlipUnik = 12,
            pcbTahunan = 10_800.0,
            cukaiBersih = 10_000.0,
            pelepasanResitDanSocso = 0.0,
            rebatZakatDanLain = 0.0,
            profil = ProfilPengguna(),
        )!!
        assertEquals(StatusSemakanPcb.SELARAS, hasil.status)
        assertNull(hasil.punca)
    }

    @Test
    fun `mengesan punca cukai sifar profil keluarga dan pelepasan TP1 dengan tepat`() {
        val cukaiSifar = KiraSemakanPcb.kira(
            modAktif = ModPengiraanCukai.UNJURAN,
            bilBulanSlipUnik = 4,
            pcbTahunan = 1_200.0,
            cukaiBersih = 0.0,
            pelepasanResitDanSocso = 0.0,
            rebatZakatDanLain = 0.0,
            profil = ProfilPengguna(bilanganAnak = 2),
        )!!
        assertEquals(StatusSemakanPcb.TERLEBIH_POTONG, cukaiSifar.status)
        assertEquals(PuncaSemakanPcb.CUKAI_SIFAR_PCB_MASIH_DIPOTONG, cukaiSifar.punca)

        val keluarga = KiraSemakanPcb.kira(
            modAktif = ModPengiraanCukai.UNJURAN,
            bilBulanSlipUnik = 4,
            pcbTahunan = 3_000.0,
            cukaiBersih = 1_500.0,
            pelepasanResitDanSocso = 0.0,
            rebatZakatDanLain = 0.0,
            profil = ProfilPengguna(statusPerkahwinan = StatusPerkahwinan.BERKAHWIN),
        )!!
        assertEquals(StatusSemakanPcb.TERLEBIH_POTONG, keluarga.status)
        assertEquals(PuncaSemakanPcb.PROFIL_KELUARGA_OKU_BELUM_KEMASKINI, keluarga.punca)

        val bujang = KiraSemakanPcb.kira(
            modAktif = ModPengiraanCukai.UNJURAN,
            bilBulanSlipUnik = 4,
            pcbTahunan = 3_000.0,
            cukaiBersih = 1_500.0,
            pelepasanResitDanSocso = 1_500.0,
            rebatZakatDanLain = 300.0,
            profil = ProfilPengguna(),
        )!!
        assertEquals(StatusSemakanPcb.TERLEBIH_POTONG, bujang.status)
        assertEquals(PuncaSemakanPcb.PELEPASAN_ATAU_ZAKAT_TP1, bujang.punca)
    }

    @Test
    fun `mengesan PCB terkurang potong`() {
        val hasil = KiraSemakanPcb.kira(
            modAktif = ModPengiraanCukai.UNJURAN,
            bilBulanSlipUnik = 5,
            pcbTahunan = 600.0,
            cukaiBersih = 2_400.0,
            pelepasanResitDanSocso = 0.0,
            rebatZakatDanLain = 0.0,
            profil = ProfilPengguna(),
        )!!
        assertEquals(StatusSemakanPcb.TERKURANG_POTONG, hasil.status)
        assertEquals(PuncaSemakanPcb.PCB_KURANG_DARIPADA_ANGGARAN, hasil.punca)
        assertEquals(-1_800.0, hasil.bezaTahunan, 0.01)
    }
}
