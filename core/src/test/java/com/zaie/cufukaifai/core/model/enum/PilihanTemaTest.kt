package com.zaie.cufukaifai.core.model.enum

import org.junit.Assert.assertEquals
import org.junit.Test

class PilihanTemaTest {

    @Test
    fun nilaiLalaiPilihanTemaBetul() {
        val lalai = PilihanTema()
        assertEquals(ModTema.IKUT_SISTEM, lalai.modTema)
        assertEquals(SumberWarnaTema.WARNA_BULANAN, lalai.sumberWarna)
    }

    @Test
    fun modTemaDariNamaSahDanFallback() {
        assertEquals(ModTema.IKUT_SISTEM, ModTema.dariNama(null))
        assertEquals(ModTema.IKUT_SISTEM, ModTema.dariNama(""))
        assertEquals(ModTema.IKUT_SISTEM, ModTema.dariNama("TIDAK_WUJUD"))
        assertEquals(ModTema.IKUT_SISTEM, ModTema.dariNama("IKUT_SISTEM"))
        assertEquals(ModTema.CERAH, ModTema.dariNama("CERAH"))
        assertEquals(ModTema.GELAP, ModTema.dariNama("GELAP"))
    }

    @Test
    fun sumberWarnaDariNamaSahDanFallback() {
        assertEquals(SumberWarnaTema.WARNA_BULANAN, SumberWarnaTema.dariNama(null))
        assertEquals(SumberWarnaTema.WARNA_BULANAN, SumberWarnaTema.dariNama(""))
        assertEquals(SumberWarnaTema.WARNA_BULANAN, SumberWarnaTema.dariNama("TIDAK_WUJUD"))
        assertEquals(SumberWarnaTema.WARNA_BULANAN, SumberWarnaTema.dariNama("WARNA_BULANAN"))
        assertEquals(SumberWarnaTema.DINAMIK, SumberWarnaTema.dariNama("DINAMIK"))
        assertEquals(SumberWarnaTema.JENAMA, SumberWarnaTema.dariNama("JENAMA"))
    }
}
