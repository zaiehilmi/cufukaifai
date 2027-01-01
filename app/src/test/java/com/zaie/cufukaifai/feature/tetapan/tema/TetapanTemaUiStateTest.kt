package com.zaie.cufukaifai.feature.tetapan.tema

import com.zaie.cufukaifai.core.model.enum.ModTema
import com.zaie.cufukaifai.core.model.enum.PilihanTema
import com.zaie.cufukaifai.core.model.enum.SumberWarnaTema
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TetapanTemaUiStateTest {

    @Test
    fun adaPerubahanFalseSebelumDimuatkan() {
        val state = TetapanTemaUiState(
            pilihanTersimpan = PilihanTema(ModTema.CERAH, SumberWarnaTema.WARNA_BULANAN),
            drafModTema = ModTema.GELAP,
            drafSumberWarna = SumberWarnaTema.JENAMA,
            sudahDimuatkan = false,
        )
        assertFalse(state.adaPerubahan)
    }

    @Test
    fun adaPerubahanFalseBilaDrafSamaDenganTersimpan() {
        val state = TetapanTemaUiState(
            pilihanTersimpan = PilihanTema(ModTema.GELAP, SumberWarnaTema.DINAMIK),
            drafModTema = ModTema.GELAP,
            drafSumberWarna = SumberWarnaTema.DINAMIK,
            sudahDimuatkan = true,
        )
        assertFalse(state.adaPerubahan)
    }

    @Test
    fun adaPerubahanTrueBilaModAtauSumberBerbeza() {
        val tukarMod = TetapanTemaUiState(
            pilihanTersimpan = PilihanTema(ModTema.IKUT_SISTEM, SumberWarnaTema.WARNA_BULANAN),
            drafModTema = ModTema.CERAH,
            drafSumberWarna = SumberWarnaTema.WARNA_BULANAN,
            sudahDimuatkan = true,
        )
        assertTrue(tukarMod.adaPerubahan)

        val tukarSumber = TetapanTemaUiState(
            pilihanTersimpan = PilihanTema(ModTema.IKUT_SISTEM, SumberWarnaTema.WARNA_BULANAN),
            drafModTema = ModTema.IKUT_SISTEM,
            drafSumberWarna = SumberWarnaTema.JENAMA,
            sudahDimuatkan = true,
        )
        assertTrue(tukarSumber.adaPerubahan)
    }

    @Test
    fun adaPerubahanFalseSemulaSelepasTersimpanSamaDenganDraf() {
        val asal = TetapanTemaUiState(
            pilihanTersimpan = PilihanTema(ModTema.IKUT_SISTEM, SumberWarnaTema.WARNA_BULANAN),
            drafModTema = ModTema.GELAP,
            drafSumberWarna = SumberWarnaTema.JENAMA,
            sudahDimuatkan = true,
        )
        assertTrue(asal.adaPerubahan)

        val selepasSimpan = asal.copy(pilihanTersimpan = asal.drafPilihan)
        assertFalse(selepasSimpan.adaPerubahan)
    }
}
