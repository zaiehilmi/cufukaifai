package com.zaie.cufukaifai.core.domain.model

import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.util.sekarang
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class TahunTaksiranTest {

    private fun ciptaTahun(
        tahun: Int,
        status: TahunStatus = TahunStatus.DRAFT,
        deletedAt: Instant? = null,
    ) = TahunTaksiran(
        id = "t-$tahun",
        tahun = tahun,
        tarikhMula = LocalDate(tahun, 1, 1),
        tarikhAkhir = LocalDate(tahun, 12, 31),
        tarikhExpire = LocalDate(tahun + 7, 12, 31),
        status = status,
        createdAt = sekarang(),
        deletedAt = deletedAt,
    )

    @Test
    fun `belumBermula dan sudahBermula tepat pada sempadan 1 Januari`() {
        val ta2027 = ciptaTahun(2027)

        assertTrue(ta2027.belumBermula(LocalDate(2026, 12, 31)))
        assertFalse(ta2027.sudahBermula(LocalDate(2026, 12, 31)))

        assertFalse(ta2027.belumBermula(LocalDate(2027, 1, 1)))
        assertTrue(ta2027.sudahBermula(LocalDate(2027, 1, 1)))
    }

    @Test
    fun `tarikhSahUntukResit hanya menerima lingkungan tahun taksiran`() {
        val ta2027 = ciptaTahun(2027)

        assertFalse(ta2027.tarikhSahUntukResit(LocalDate(2026, 12, 31)))
        assertTrue(ta2027.tarikhSahUntukResit(LocalDate(2027, 1, 1)))
        assertTrue(ta2027.tarikhSahUntukResit(LocalDate(2027, 12, 31)))
        assertFalse(ta2027.tarikhSahUntukResit(LocalDate(2028, 1, 1)))
    }

    @Test
    fun `semakKelayakanMuatNaikResit menyekat tahun belum bermula dan tarikh luar julat`() {
        val ta2027 = ciptaTahun(2027)

        val ralatAwal = ta2027.semakKelayakanMuatNaikResit(
            tarikhResit = LocalDate(2027, 1, 1),
            hariIni = LocalDate(2026, 12, 31),
        )
        assertNotNull(ralatAwal)
        assertTrue(ralatAwal!!.contains("1 Januari 2027"))

        assertNull(
            ta2027.semakKelayakanMuatNaikResit(
                tarikhResit = LocalDate(2027, 1, 1),
                hariIni = LocalDate(2027, 1, 1),
            )
        )

        val ralatLuarJulat = ta2027.semakKelayakanMuatNaikResit(
            tarikhResit = LocalDate(2026, 12, 20),
            hariIni = LocalDate(2027, 2, 15),
        )
        assertNotNull(ralatLuarJulat)
    }

    @Test
    fun `semakKelayakanMuatNaikResit membenarkan tahun finalized dan archived`() {
        val ta2025Final = ciptaTahun(2025, TahunStatus.FINALIZED)
        val ta2024Archived = ciptaTahun(2024, TahunStatus.ARCHIVED)

        assertTrue(ta2025Final.perluAmaranFinalisasi())
        assertTrue(ta2024Archived.perluAmaranFinalisasi())

        assertNull(
            ta2025Final.semakKelayakanMuatNaikResit(
                tarikhResit = LocalDate(2025, 6, 15),
                hariIni = LocalDate(2026, 12, 29),
            )
        )
        assertNull(
            ta2024Archived.semakKelayakanMuatNaikResit(
                tarikhResit = LocalDate(2024, 3, 10),
                hariIni = LocalDate(2026, 12, 29),
            )
        )
    }

    @Test
    fun `pilihTahunLalai mengutamakan tahun semasa kemudian tahun terkini yang sudah bermula`() {
        val hariIni = LocalDate(2026, 12, 29)

        val senaraiPenuh = listOf(2028, 2027, 2026, 2025).map { ciptaTahun(it) }
        assertEquals(2026, senaraiPenuh.pilihTahunLalai(hariIni)?.tahun)

        val tanpaTahunSemasa = listOf(2027, 2025, 2024).map { ciptaTahun(it) }
        assertEquals(2025, tanpaTahunSemasa.pilihTahunLalai(hariIni)?.tahun)

        val hanyaMasaDepan = listOf(2027, 2028).map { ciptaTahun(it) }
        assertEquals(2027, hanyaMasaDepan.pilihTahunLalai(hariIni)?.tahun)
    }

    @Test
    fun `bolehPratontonTahunAkanDatang hanya benar pada bulan Disember`() {
        assertFalse(bolehPratontonTahunAkanDatang(LocalDate(2026, 11, 30)))
        assertTrue(bolehPratontonTahunAkanDatang(LocalDate(2026, 12, 1)))
        assertTrue(bolehPratontonTahunAkanDatang(LocalDate(2026, 12, 31)))
        assertFalse(bolehPratontonTahunAkanDatang(LocalDate(2027, 1, 1)))
    }

    @Test
    fun `adalahDipadam dan sudahTamatTempohPadam tepat pada sempadan 30 hari`() {
        val dipadamPada = Instant.parse("2026-01-01T00:00:00Z")
        val tahunAktif = ciptaTahun(2026, deletedAt = null)
        val tahunDipadam = ciptaTahun(2025, deletedAt = dipadamPada)

        assertFalse(tahunAktif.adalahDipadam)
        assertFalse(tahunAktif.sudahTamatTempohPadam(dipadamPada + 40.days))

        assertTrue(tahunDipadam.adalahDipadam)
        assertFalse(tahunDipadam.sudahTamatTempohPadam(dipadamPada + 29.days + 23.hours))
        assertTrue(tahunDipadam.sudahTamatTempohPadam(dipadamPada + 30.days))
        assertTrue(tahunDipadam.sudahTamatTempohPadam(dipadamPada + 31.days))
    }

    @Test
    fun `bakiHariSebelumPadamKekal membundar ke atas dan sifar selepas tamat tempoh`() {
        val dipadamPada = Instant.parse("2026-01-01T00:00:00Z")
        val tahunAktif = ciptaTahun(2026, deletedAt = null)
        val tahunDipadam = ciptaTahun(2025, deletedAt = dipadamPada)

        assertEquals(0, tahunAktif.bakiHariSebelumPadamKekal(dipadamPada))
        assertEquals(30, tahunDipadam.bakiHariSebelumPadamKekal(dipadamPada))
        assertEquals(29, tahunDipadam.bakiHariSebelumPadamKekal(dipadamPada + 1.days + 1.minutes))
        assertEquals(1, tahunDipadam.bakiHariSebelumPadamKekal(dipadamPada + 29.days + 12.hours))
        assertEquals(0, tahunDipadam.bakiHariSebelumPadamKekal(dipadamPada + 30.days))
        assertEquals(0, tahunDipadam.bakiHariSebelumPadamKekal(dipadamPada + 35.days))
    }
}
