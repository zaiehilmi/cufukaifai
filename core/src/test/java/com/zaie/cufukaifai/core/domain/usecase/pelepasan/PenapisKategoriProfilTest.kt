package com.zaie.cufukaifai.core.domain.usecase.pelepasan

import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PenapisKategoriProfilTest {

    private val profilBujang = ProfilPengguna(
        statusPerkahwinan = StatusPerkahwinan.BUJANG,
        pasanganTiadaPendapatan = false,
        bilanganAnak = 0,
        isOku = false,
    )

    @Test
    fun `bujang tiada anak bukan OKU menapis kategori anak pasangan dan OKU`() {
        assertEquals(
            SebabTidakBerkaitan.TIADA_ANAK,
            PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k1", "SSPN", "Simpanan Bersih SSPN", 0.0, profilBujang),
        )
        assertEquals(
            SebabTidakBerkaitan.TIADA_ANAK,
            PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k2", "PENDIDIKAN", "Yuran Taska dan Tadika", 0.0, profilBujang),
        )
        assertEquals(
            SebabTidakBerkaitan.TIADA_ANAK,
            PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k3", "PENYUSUAN", "Peralatan Penyusuan Ibu", 0.0, profilBujang),
        )
        assertEquals(
            SebabTidakBerkaitan.BUKAN_BERKAHWIN,
            PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k4", "PASANGAN_OKU", "Pasangan Kurang Upaya", 0.0, profilBujang),
        )
        assertEquals(
            SebabTidakBerkaitan.BUKAN_BERKAHWIN,
            PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k5", "ALIMONI", "Bayaran Alimoni Bekas Isteri", 0.0, profilBujang),
        )
        assertEquals(
            SebabTidakBerkaitan.BUKAN_OKU,
            PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k6", "PERALATAN_OKU", "Peralatan Sokongan Asas OKU", 0.0, profilBujang),
        )
        assertEquals(
            SebabTidakBerkaitan.BUKAN_OKU,
            PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k7", "LAIN", "Individu OKU", 0.0, profilBujang),
        )
    }

    @Test
    fun `kategori umum dan campuran tidak pernah disembunyikan bagi bujang`() {
        assertNull(
            PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k1", "PERUBATAN", "Perubatan Diri, Pasangan & Anak", 0.0, profilBujang),
        )
        assertNull(
            PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k2", "GAYA_HIDUP", "Gaya Hidup (Diri, Pasangan & Anak)", 0.0, profilBujang),
        )
        assertNull(
            PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k3", "INSURANS", "Insurans Pendidikan & Perubatan", 0.0, profilBujang),
        )
        assertNull(
            PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k4", "IBU_BAPA", "Peralatan Sokongan OKU (Ibu Bapa)", 0.0, profilBujang),
        )
    }

    @Test
    fun `kategori yang sudah mempunyai resit atau amaun sentiasa dianggap relevan`() {
        assertNull(
            PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k1", "SSPN", "Simpanan Bersih SSPN", 500.0, profilBujang),
        )
        assertNull(
            PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k2", "PERALATAN_OKU", "Peralatan Sokongan Asas OKU", 100.0, profilBujang),
        )
    }

    @Test
    fun `profil berkahwin ada anak dan OKU mengekalkan semua kategori berkaitan`() {
        val profilLengkap = ProfilPengguna(
            statusPerkahwinan = StatusPerkahwinan.BERKAHWIN,
            pasanganTiadaPendapatan = true,
            bilanganAnak = 2,
            isOku = true,
        )

        assertNull(PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k1", "SSPN", "Simpanan Bersih SSPN", 0.0, profilLengkap))
        assertNull(PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k2", "TASKA", "Yuran Taska", 0.0, profilLengkap))
        assertNull(PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k3", "PASANGAN", "Pasangan OKU", 0.0, profilLengkap))
        assertNull(PenapisKategoriProfil.nilaiSebabTidakBerkaitan("k4", "PERALATAN_OKU", "Peralatan Sokongan OKU", 0.0, profilLengkap))
    }
}
