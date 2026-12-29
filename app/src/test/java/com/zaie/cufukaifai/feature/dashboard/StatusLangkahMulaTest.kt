package com.zaie.cufukaifai.feature.dashboard

import com.zaie.cufukaifai.feature.dashboard.components.StatusLangkahMula
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StatusLangkahMulaTest {

    @Test
    fun `statusLangkahMula mengira bilanganSelesai kemajuan dan semuaSelesai dengan tepat`() {
        val kosong = StatusLangkahMula()
        assertEquals(0, kosong.bilanganSelesai)
        assertEquals(0f, kosong.kemajuan, 0.001f)
        assertFalse(kosong.semuaSelesai)

        val separuh = StatusLangkahMula(
            adaTahunTaksiran = true,
            adaKategoriPelepasan = true,
        )
        assertEquals(2, separuh.bilanganSelesai)
        assertEquals(0.5f, separuh.kemajuan, 0.001f)
        assertFalse(separuh.semuaSelesai)

        val penuh = StatusLangkahMula(
            adaTahunTaksiran = true,
            adaKategoriPelepasan = true,
            adaSlipGaji = true,
            adaResitPertama = true,
        )
        assertEquals(4, penuh.bilanganSelesai)
        assertEquals(1f, penuh.kemajuan, 0.001f)
        assertTrue(penuh.semuaSelesai)
    }

    @Test
    fun `tunjukPanduanLangkahMula hanya true apabila siap muat belum ditutup dan belum semua selesai`() {
        val sedangMuat = DashboardUiState(
            isLoading = true,
            panduanMulaDitutup = false,
            statusLangkahMula = StatusLangkahMula(),
        )
        assertFalse(sedangMuat.tunjukPanduanLangkahMula)

        val sudahDitutup = DashboardUiState(
            isLoading = false,
            panduanMulaDitutup = true,
            statusLangkahMula = StatusLangkahMula(),
        )
        assertFalse(sudahDitutup.tunjukPanduanLangkahMula)

        val sudahPenuh = DashboardUiState(
            isLoading = false,
            panduanMulaDitutup = false,
            statusLangkahMula = StatusLangkahMula(
                adaTahunTaksiran = true,
                adaKategoriPelepasan = true,
                adaSlipGaji = true,
                adaResitPertama = true,
            ),
        )
        assertFalse(sudahPenuh.tunjukPanduanLangkahMula)

        val perluTunjuk = DashboardUiState(
            isLoading = false,
            panduanMulaDitutup = false,
            statusLangkahMula = StatusLangkahMula(adaTahunTaksiran = true),
        )
        assertTrue(perluTunjuk.tunjukPanduanLangkahMula)
    }
}
