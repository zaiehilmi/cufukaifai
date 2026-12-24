package com.zaie.cufukaifai.core.domain.usecase.pelepasan

import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.SlipGaji
import com.zaie.cufukaifai.core.util.sekarang
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class DapatkanRingkasanPelepasanUseCaseTest {

    @Test
    fun `hitungRingkasan menghadkan jumlahDiguna kepada hadMaksimum bagi resit dan socso`() {
        val now = sekarang()
        val kategoriGayaHidup = KategoriPelepasan(
            id = "kat-1",
            tahunId = "t-2025",
            kod = "GAYA_HIDUP",
            nama = "Gaya Hidup",
            hadMaksimum = 2500.0,
            aktif = true,
            isAutoClaim = false,
            susunan = 1,
            createdAt = now,
        )
        val kategoriSocso = KategoriPelepasan(
            id = "kat-2",
            tahunId = "t-2025",
            kod = "SOCSO",
            nama = "PERKESO",
            hadMaksimum = 350.0,
            aktif = true,
            isAutoClaim = true,
            susunan = 2,
            createdAt = now,
        )
        val resit = Resit(
            id = "r-1",
            kategoriId = "kat-1",
            tarikh = LocalDate(2025, 5, 10),
            amaun = 4000.0,
            vendor = "Kedai Komputer",
            createdAt = now,
        )
        val slips = (1..12).map { bulan ->
            SlipGaji(
                id = "s-$bulan",
                tahunId = "t-2025",
                pekerjaanId = "p-1",
                bulan = bulan,
                gajiKasar = 5000.0,
                pcb = 100.0,
                kwsp = 550.0,
                socso = 35.0,
                createdAt = now,
            )
        }

        val ringkasan = DapatkanRingkasanPelepasanUseCase.hitungRingkasan(
            tahunId = "t-2025",
            kategoriList = listOf(kategoriGayaHidup, kategoriSocso),
            rebatList = emptyList(),
            resitList = listOf(resit),
            allSlips = slips,
            profil = ProfilPengguna(),
        )

        val allItems = ringkasan.groups.flatMap { it.items }
        val gayaHidup = allItems.first { it.id == "kat-1" }
        val socso = allItems.first { it.id == "kat-2" }

        assertEquals(2500.0, gayaHidup.jumlahDiguna, 0.01)
        assertEquals(350.0, socso.jumlahDiguna, 0.01)
        assertEquals(9000.0 + 2500.0 + 350.0, ringkasan.jumlahDigunaKeseluruhan, 0.01)
    }
}
