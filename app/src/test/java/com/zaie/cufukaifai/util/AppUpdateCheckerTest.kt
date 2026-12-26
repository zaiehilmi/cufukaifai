package com.zaie.cufukaifai.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class AppUpdateCheckerTest {

    @Test
    fun `isVersiLebihBaru mengesan versi semantik dan versionCode lebih baharu`() {
        assertTrue(AppUpdateChecker.isVersiLebihBaru("v1.10.1(1)", "1.10.0", 1))
        assertTrue(AppUpdateChecker.isVersiLebihBaru("v1.10.0(2)", "1.10.0", 1))
        assertTrue(AppUpdateChecker.isVersiLebihBaru("v2.0.0", "1.10.0", 5))
    }

    @Test
    fun `isVersiLebihBaru pulangkan false jika versi sama atau lebih lama`() {
        assertFalse(AppUpdateChecker.isVersiLebihBaru("v1.10.0(1)", "1.10.0", 1))
        assertFalse(AppUpdateChecker.isVersiLebihBaru("v1.9.9(9)", "1.10.0", 1))
        assertFalse(AppUpdateChecker.isVersiLebihBaru("invalid", "1.10.0", 1))
    }

    @Test
    fun `isVersiLebihBaru overload versi nama dan kod berfungsi dengan tepat`() {
        assertTrue(AppUpdateChecker.isVersiLebihBaru("1.10.1", 1L, "1.10.0", 1L))
        assertTrue(AppUpdateChecker.isVersiLebihBaru("1.10.0", 2L, "1.10.0", 1L))
        assertFalse(AppUpdateChecker.isVersiLebihBaru("1.10.0", 1L, "1.10.0", 1L))
        assertFalse(AppUpdateChecker.isVersiLebihBaru("1.10.0", null, "1.10.0", 1L))
        assertFalse(AppUpdateChecker.isVersiLebihBaru("1.9.9", 99L, "1.10.0", 1L))
    }

    @Test
    fun `bersihkanFailCache membuang fail part dan apk lapuk serta memadam folder kosong`() {
        val dir = Files.createTempDirectory("kemaskini-test-empty").toFile()
        val partFile = File(dir, "cufukaifai-update.apk.part").apply { writeText("separa") }
        val oldApk = File(dir, "cufukaifai-update.apk").apply { writeText("lapuk") }

        AppUpdateChecker.bersihkanFailCache(dir) { false }

        assertFalse(partFile.exists())
        assertFalse(oldApk.exists())
        assertFalse(dir.exists())
    }

    @Test
    fun `bersihkanFailCache mengekalkan apk lebih baharu dan membuang fail part`() {
        val dir = Files.createTempDirectory("kemaskini-test-keep").toFile()
        try {
            val partFile = File(dir, "cufukaifai-update.apk.part").apply { writeText("separa") }
            val newApk = File(dir, "cufukaifai-update.apk").apply { writeText("baharu") }

            AppUpdateChecker.bersihkanFailCache(dir) { it.name == newApk.name }

            assertFalse(partFile.exists())
            assertTrue(newApk.exists())
            assertTrue(dir.exists())
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `parseNotaKemaskini mengasingkan pautan Full Changelog dan julat versi`() {
        val nota = "**Full Changelog**: https://github.com/zaiehilmi/cufukaifai/compare/v2.1.1(1)...v2.1.2(1)"

        val hasil = AppUpdateChecker.parseNotaKemaskini(nota)

        assertTrue(hasil.item.isEmpty())
        assertEquals(
            "https://github.com/zaiehilmi/cufukaifai/compare/v2.1.1(1)...v2.1.2(1)",
            hasil.pautanChangelog,
        )
        assertEquals("v2.1.1 → v2.1.2", hasil.julatVersi)
    }

    @Test
    fun `parseNotaKemaskini membersihkan markdown dan menormalkan tajuk serta bullet`() {
        val nota = """
            ## What's Changed
            * **Fix** something important
            - Another change

            **Full Changelog**: https://github.com/zaiehilmi/cufukaifai/compare/v2.1.1(1)...v2.1.2(1)
        """.trimIndent()

        val hasil = AppUpdateChecker.parseNotaKemaskini(nota)

        assertEquals(
            listOf(
                ItemNotaKemaskini.Tajuk("What's Changed"),
                ItemNotaKemaskini.Butiran("• Fix something important"),
                ItemNotaKemaskini.Butiran("• Another change"),
            ),
            hasil.item,
        )
        assertEquals(
            "https://github.com/zaiehilmi/cufukaifai/compare/v2.1.1(1)...v2.1.2(1)",
            hasil.pautanChangelog,
        )
        assertEquals("v2.1.1 → v2.1.2", hasil.julatVersi)
    }

    @Test
    fun `parseNotaKemaskini memproses nota Bahasa Melayu daripada pipeline`() {
        val nota = """
            ### Ciri Baharu
            - Tambah skrin Tentang Aplikasi

            ### Pembaikan
            - Betulkan notifikasi acara

            **Log Perubahan Penuh**: https://github.com/zaiehilmi/cufukaifai/compare/v2.1.2(1)...v2.2.0(1)
        """.trimIndent()

        val hasil = AppUpdateChecker.parseNotaKemaskini(nota)

        assertEquals(
            listOf(
                ItemNotaKemaskini.Tajuk("Ciri Baharu"),
                ItemNotaKemaskini.Butiran("• Tambah skrin Tentang Aplikasi"),
                ItemNotaKemaskini.Tajuk("Pembaikan"),
                ItemNotaKemaskini.Butiran("• Betulkan notifikasi acara"),
            ),
            hasil.item,
        )
        assertEquals(
            "https://github.com/zaiehilmi/cufukaifai/compare/v2.1.2(1)...v2.2.0(1)",
            hasil.pautanChangelog,
        )
        assertEquals("v2.1.2 → v2.2.0", hasil.julatVersi)
    }

    @Test
    fun `parseNotaKemaskini mengendalikan nota kosong`() {
        val hasil = AppUpdateChecker.parseNotaKemaskini("   \n  ")

        assertTrue(hasil.item.isEmpty())
        assertNull(hasil.pautanChangelog)
        assertNull(hasil.julatVersi)
    }

    @Test
    fun `formatLabelVersi membuang versionCode dalam kurungan`() {
        assertEquals("v2.3.0", AppUpdateChecker.formatLabelVersi("v2.3.0(1)"))
        assertEquals("v2.3.0", AppUpdateChecker.formatLabelVersi("2.3.0(12)"))
        assertEquals("v2.3.0", AppUpdateChecker.formatLabelVersi("v2.3.0"))
        assertEquals("custom-tag", AppUpdateChecker.formatLabelVersi("custom-tag"))
    }
}
