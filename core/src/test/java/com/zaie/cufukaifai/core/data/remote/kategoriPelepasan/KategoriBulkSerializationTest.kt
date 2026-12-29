package com.zaie.cufukaifai.core.data.remote.kategoriPelepasan

import com.zaie.cufukaifai.core.data.remote.kategoriRebat.KategoriRebatDto
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KategoriBulkSerializationTest {

    private val json = Json { encodeDefaults = false }

    @Test
    fun `KategoriPelepasanDto mengekalkan nilai lalai tanpa id dan created_at`() {
        val dto = KategoriPelepasanDto(
            id = null,
            tahun_id = "t-2027",
            kod = "GAYA_HIDUP",
            nama = "Langganan AI",
            had_maksimum = 0.0,
            aktif = true,
            is_auto_claim = false,
            susunan = 0,
            deskripsi_ringkas = null,
            contoh_item = null,
            created_at = null,
        )

        val encoded = json.encodeToString(dto)

        assertTrue(encoded.contains("\"is_auto_claim\":false"))
        assertTrue(encoded.contains("\"aktif\":true"))
        assertTrue(encoded.contains("\"had_maksimum\":0.0"))
        assertTrue(encoded.contains("\"susunan\":0"))
        assertFalse(encoded.contains("\"id\""))
        assertFalse(encoded.contains("\"created_at\""))
    }

    @Test
    fun `KategoriRebatDto mengekalkan nilai lalai tanpa id dan created_at`() {
        val dto = KategoriRebatDto(
            id = null,
            tahun_id = "t-2027",
            nama = "Zakat",
            aktif = true,
            susunan = 0,
            deskripsi_ringkas = null,
            created_at = null,
        )

        val encoded = json.encodeToString(dto)

        assertTrue(encoded.contains("\"aktif\":true"))
        assertTrue(encoded.contains("\"susunan\":0"))
        assertFalse(encoded.contains("\"id\""))
        assertFalse(encoded.contains("\"created_at\""))
    }
}
