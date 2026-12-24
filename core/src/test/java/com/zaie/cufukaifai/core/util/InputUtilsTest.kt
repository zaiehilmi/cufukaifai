package com.zaie.cufukaifai.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class InputUtilsTest {

    @Test
    fun `hitungEkspresi mengira operasi asas dengan betul`() {
        assertEquals("25", "10+15".hitungEkspresi())
        assertEquals("30", "10x3".hitungEkspresi())
        assertEquals("12.5", "25÷2".hitungEkspresi())
    }

    @Test
    fun `hitungEkspresi mengendalikan bahagi sifar dan ekspresi tidak lengkap`() {
        assertEquals("", "5/0".hitungEkspresi())
        assertEquals("10*", "10*".hitungEkspresi())
        assertEquals("1+", "1+".hitungEkspresi())
    }
}
