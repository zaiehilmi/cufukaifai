package com.zaie.cufukaifai.core.domain.usecase.pelepasan

import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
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

    @Test
    fun `hitungRingkasan mengasingkan kategori tidak berkaitan profil daripada hadMaksimumKeseluruhan`() {
        val now = sekarang()
        val gayaHidup = KategoriPelepasan(
            id = "kat-gaya",
            tahunId = "t-2025",
            kod = "GAYA_HIDUP",
            nama = "Gaya Hidup",
            hadMaksimum = 2500.0,
            aktif = true,
            susunan = 1,
            createdAt = now,
        )
        val sspn = KategoriPelepasan(
            id = "kat-sspn",
            tahunId = "t-2025",
            kod = "SSPN",
            nama = "Simpanan SSPN",
            hadMaksimum = 8000.0,
            aktif = true,
            susunan = 2,
            createdAt = now,
        )

        val ringkasanTanpaResit = DapatkanRingkasanPelepasanUseCase.hitungRingkasan(
            tahunId = "t-2025",
            kategoriList = listOf(gayaHidup, sspn),
            rebatList = emptyList(),
            resitList = emptyList(),
            allSlips = emptyList(),
            profil = ProfilPengguna(),
        )

        val itemBerkaitan = ringkasanTanpaResit.groups.flatMap { it.items }
        assertEquals(listOf("dinamik:individu:t-2025", "kat-gaya").sorted(), itemBerkaitan.map { it.id }.sorted())
        assertEquals(listOf("kat-sspn"), ringkasanTanpaResit.kategoriTidakBerkaitan.map { it.id })
        assertEquals(9000.0 + 2500.0, ringkasanTanpaResit.hadMaksimumKeseluruhan, 0.01)

        val resitSspn = Resit(
            id = "r-sspn",
            kategoriId = "kat-sspn",
            tarikh = LocalDate(2025, 4, 1),
            amaun = 100.0,
            createdAt = now,
        )
        val ringkasanDenganResit = DapatkanRingkasanPelepasanUseCase.hitungRingkasan(
            tahunId = "t-2025",
            kategoriList = listOf(gayaHidup, sspn),
            rebatList = emptyList(),
            resitList = listOf(resitSspn),
            allSlips = emptyList(),
            profil = ProfilPengguna(),
        )

        assertEquals(0, ringkasanDenganResit.kategoriTidakBerkaitan.size)
        assertEquals(9000.0 + 2500.0 + 8000.0, ringkasanDenganResit.hadMaksimumKeseluruhan, 0.01)
        assertEquals(9000.0 + 100.0, ringkasanDenganResit.jumlahDigunaKeseluruhan, 0.01)
    }

    @Test
    fun `hitungRingkasan mengira bilanganKategoriManual tanpa dinamik dan bilanganResit termasuk rebat`() {
        val now = sekarang()
        val ringkasanKosong = DapatkanRingkasanPelepasanUseCase.hitungRingkasan(
            tahunId = "t-2026",
            kategoriList = emptyList(),
            rebatList = emptyList(),
            resitList = emptyList(),
            allSlips = emptyList(),
            profil = ProfilPengguna(),
        )
        assertEquals(0, ringkasanKosong.bilanganKategoriManual)
        assertEquals(0, ringkasanKosong.bilanganResit)

        val aktif = KategoriPelepasan(
            id = "kat-aktif",
            tahunId = "t-2026",
            kod = "GAYA_HIDUP",
            nama = "Gaya Hidup",
            hadMaksimum = 2500.0,
            aktif = true,
            susunan = 1,
            createdAt = now,
        )
        val tidakAktif = KategoriPelepasan(
            id = "kat-off",
            tahunId = "t-2026",
            kod = "LAIN",
            nama = "Tidak Aktif",
            hadMaksimum = 500.0,
            aktif = false,
            susunan = 2,
            createdAt = now,
        )
        val rebatZakat = KategoriRebat(
            id = "reb-1",
            tahunId = "t-2026",
            nama = "Zakat",
        )
        val resitPelepasan = Resit(
            id = "r-1",
            kategoriId = "kat-aktif",
            tarikh = LocalDate(2026, 2, 1),
            amaun = 120.0,
            createdAt = now,
        )
        val resitRebat = Resit(
            id = "r-2",
            kategoriId = null,
            rebatId = "reb-1",
            tarikh = LocalDate(2026, 3, 1),
            amaun = 250.0,
            createdAt = now,
        )

        val ringkasan = DapatkanRingkasanPelepasanUseCase.hitungRingkasan(
            tahunId = "t-2026",
            kategoriList = listOf(aktif, tidakAktif),
            rebatList = listOf(rebatZakat),
            resitList = listOf(resitPelepasan, resitRebat),
            allSlips = emptyList(),
            profil = ProfilPengguna(),
        )
        assertEquals(1, ringkasan.bilanganKategoriManual)
        assertEquals(2, ringkasan.bilanganResit)
    }
}
