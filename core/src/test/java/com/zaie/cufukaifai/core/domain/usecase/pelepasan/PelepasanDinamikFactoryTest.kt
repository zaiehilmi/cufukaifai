package com.zaie.cufukaifai.core.domain.usecase.pelepasan

import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PelepasanDinamikFactoryTest {

    @Test
    fun `profil bujang tanpa tanggungan menjana pelepasan individu sahaja`() {
        val profil = ProfilPengguna()
        val hasil = PelepasanDinamikFactory.janaKategori(bagiTahunId = "tahun-2025", profil = profil)

        assertEquals(1, hasil.size)
        assertEquals(9000.0, hasil.first().hadMaksimum, 0.01)
        assertTrue(hasil.first().isAutoClaim)
    }

    @Test
    fun `profil berkahwin pasangan tiada pendapatan dengan anak dan oku menjana semua pelepasan`() {
        val profil = ProfilPengguna(
            statusPerkahwinan = StatusPerkahwinan.BERKAHWIN,
            pasanganTiadaPendapatan = true,
            bilanganAnak = 3,
            isOku = true,
        )
        val hasil = PelepasanDinamikFactory.janaKategori(
            bagiTahunId = "tahun-2025",
            profil = profil,
            tahun = 2025,
        )

        assertEquals(4, hasil.size)
        assertEquals(9000.0 + 4000.0 + 6000.0 + 7000.0, hasil.sumOf { it.hadMaksimum }, 0.01)

        val anakId = "dinamik:anak:tahun-2025"
        val kategoriAnak = PelepasanDinamikFactory.dapatkanKategori(anakId, profil, tahun = 2025)
        assertNotNull(kategoriAnak)
        assertEquals(6000.0, kategoriAnak!!.hadMaksimum, 0.01)
    }

    @Test
    fun `had oku berubah mengikut tahun taksiran`() {
        val profil = ProfilPengguna(isOku = true)

        val oku2024 = PelepasanDinamikFactory.dapatkanKategori(
            kategoriId = "dinamik:oku:tahun-2024",
            profil = profil,
            tahun = 2024,
        )
        val oku2025 = PelepasanDinamikFactory.dapatkanKategori(
            kategoriId = "dinamik:oku:tahun-2025",
            profil = profil,
            tahun = 2025,
        )
        val oku2026 = PelepasanDinamikFactory.dapatkanKategori(
            kategoriId = "dinamik:oku:tahun-2026",
            profil = profil,
            tahun = 2026,
        )

        assertEquals(6000.0, oku2024!!.hadMaksimum, 0.01)
        assertEquals(7000.0, oku2025!!.hadMaksimum, 0.01)
        assertEquals(7000.0, oku2026!!.hadMaksimum, 0.01)
    }

    @Test
    fun `had individu berubah mengikut tahun taksiran`() {
        val profil = ProfilPengguna()

        val individu2025 = PelepasanDinamikFactory.dapatkanKategori(
            kategoriId = "dinamik:individu:tahun-2025",
            profil = profil,
            tahun = 2025,
        )
        val individu2026 = PelepasanDinamikFactory.dapatkanKategori(
            kategoriId = "dinamik:individu:tahun-2026",
            profil = profil,
            tahun = 2026,
        )
        val individu2027 = PelepasanDinamikFactory.dapatkanKategori(
            kategoriId = "dinamik:individu:tahun-2027",
            profil = profil,
            tahun = 2027,
        )

        assertEquals(9000.0, individu2025!!.hadMaksimum, 0.01)
        assertEquals(9000.0, individu2026!!.hadMaksimum, 0.01)
        assertEquals(12000.0, individu2027!!.hadMaksimum, 0.01)
    }

    @Test
    fun `mengelak pendua jika kod sudah wujud dalam Supabase`() {
        val profil = ProfilPengguna(bilanganAnak = 2, isOku = true)
        val hasil = PelepasanDinamikFactory.janaKategori(
            bagiTahunId = "tahun-2025",
            profil = profil,
            kodSediaAda = setOf("INDIVIDU", "OKU"),
        )

        assertEquals(1, hasil.size)
        assertEquals("dinamik:anak:tahun-2025", hasil.first().id)
    }
}
