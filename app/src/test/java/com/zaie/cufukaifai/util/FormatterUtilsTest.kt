package com.zaie.cufukaifai.util

import com.zaie.cufukaifai.core.util.formatInput
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatterUtilsTest {

    @Test
    fun `formatInput patut membuang dot kosong untuk nombor bulat`() {
        val nilai = 3000.0
        assertEquals("3000", nilai.formatInput())
    }

    @Test
    fun `formatInput patut kekalkan perpuluhan jika ada nilai`() {
        val nilai = 3000.55
        assertEquals("3000.55", nilai.formatInput())
    }

    @Test
    fun `formatInput patut kembalikan string kosong jika null`() {
        val nilai: Double? = null
        assertEquals("", nilai.formatInput())
    }
}
