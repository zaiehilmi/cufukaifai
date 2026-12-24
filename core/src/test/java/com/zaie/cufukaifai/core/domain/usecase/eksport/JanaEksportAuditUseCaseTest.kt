package com.zaie.cufukaifai.core.domain.usecase.eksport

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.ZipOutputStream

class JanaEksportAuditUseCaseTest {

    @Test
    fun `csvEscape mengendalikan koma dan petikan berganda dengan betul`() {
        assertEquals("\"Kedai \"\"Ali\"\", Sdn Bhd\"", JanaEksportAuditUseCase.csvEscape("Kedai \"Ali\", Sdn Bhd"))
        assertEquals("\"\"", JanaEksportAuditUseCase.csvEscape(""))
    }

    @Test
    fun `sanitizeSegment membuang aksara tidak sah dan fallback ke fail`() {
        assertEquals("GAYA_HIDUP_2025", JanaEksportAuditUseCase.sanitizeSegment(" GAYA/HIDUP: 2025 "))
        assertEquals("fail", JanaEksportAuditUseCase.sanitizeSegment("///   "))
    }

    @Test
    fun `ekstrakSambungan membaca sambungan sah dan abaikan query string`() {
        assertEquals("png", JanaEksportAuditUseCase.ekstrakSambungan("https://cdn.test/a/resit.PNG?token=123", "jpg"))
        assertEquals("jpg", JanaEksportAuditUseCase.ekstrakSambungan("https://cdn.test/a/resit.exe", "jpg"))
    }

    @Test
    fun `tambahFailKeZip mengelak nama pendua dalam arkib`() {
        val baos = ByteArrayOutputStream()
        val used = mutableSetOf<String>()

        ZipOutputStream(baos).use { zos ->
            JanaEksportAuditUseCase.tambahFailKeZip(zos, "GAYA_HIDUP/resit.jpg", byteArrayOf(1), used)
            JanaEksportAuditUseCase.tambahFailKeZip(zos, "GAYA_HIDUP/resit.jpg", byteArrayOf(2), used)
            JanaEksportAuditUseCase.tambahFailKeZip(zos, "GAYA_HIDUP/resit.jpg", byteArrayOf(3), used)
        }

        assertEquals(3, used.size)
        assertTrue("GAYA_HIDUP/resit.jpg" in used)
        assertTrue("GAYA_HIDUP/resit_1.jpg" in used)
        assertTrue("GAYA_HIDUP/resit_2.jpg" in used)
    }
}
