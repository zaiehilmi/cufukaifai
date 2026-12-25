package com.zaie.cufukaifai.core.data.remote.migration

import com.zaie.cufukaifai.core.domain.model.utils.DataError
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MigrationManagerTest {

    @Test
    fun `nilaiRalatMigrasi membenarkan sambungan jika jalankan_migrasi dikunci dan bolehSambung benar`() {
        val hasilPermission = MigrationManager.nilaiRalatMigrasi(
            mesejRalat = "permission denied for function jalankan_migrasi",
            bolehSambung = true,
        )
        val hasilKod = MigrationManager.nilaiRalatMigrasi(
            mesejRalat = "PostgreSQL error 42501",
            bolehSambung = true,
        )

        assertEquals(Resource.Success(false), hasilPermission)
        assertEquals(Resource.Success(false), hasilKod)
    }

    @Test
    fun `nilaiRalatMigrasi memulangkan ralat bagi ralat SQL lain walaupun bolehSambung benar`() {
        val hasil = MigrationManager.nilaiRalatMigrasi(
            mesejRalat = "syntax error at or near SELECT",
            bolehSambung = true,
        )

        assertTrue(hasil is Resource.Error)
    }

    @Test
    fun `nilaiRalatMigrasi menyebut jalankan_migrasi bagi ralat PGRST202`() {
        val hasil = MigrationManager.nilaiRalatMigrasi(
            mesejRalat = "PGRST202: Could not find the function public.jalankan_migrasi",
            bolehSambung = false,
        )

        assertTrue(hasil is Resource.Error)
        val error = (hasil as Resource.Error).error as DataError.Network
        assertTrue(error.message.contains("jalankan_migrasi"))
    }

    @Test
    fun `nilaiRalatMigrasi memulangkan ralat URL dan Publishable Key bagi ralat rangkaian`() {
        val hasil = MigrationManager.nilaiRalatMigrasi(
            mesejRalat = "Unable to resolve host",
            bolehSambung = false,
        )

        assertTrue(hasil is Resource.Error)
        val error = (hasil as Resource.Error).error as DataError.Network
        assertTrue(error.message.contains("URL"))
        assertTrue(error.message.contains("Publishable Key"))
    }
}
