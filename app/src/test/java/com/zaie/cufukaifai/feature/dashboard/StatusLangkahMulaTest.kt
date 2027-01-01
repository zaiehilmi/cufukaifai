package com.zaie.cufukaifai.feature.dashboard

import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.SlipGaji
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.feature.dashboard.components.SejarahLangkahMula
import com.zaie.cufukaifai.feature.dashboard.components.StatusLangkahMula
import com.zaie.cufukaifai.feature.dashboard.components.nilaiSejarahLangkahMula
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Instant

class StatusLangkahMulaTest {

    private val masaContoh = Instant.fromEpochSeconds(1_700_000_000)

    private fun buatTahun(id: String, tahun: Int) = TahunTaksiran(
        id = id,
        tahun = tahun,
        tarikhMula = LocalDate(tahun, 1, 1),
        tarikhAkhir = LocalDate(tahun, 12, 31),
        tarikhExpire = LocalDate(tahun + 1, 4, 30),
        status = TahunStatus.DRAFT,
        createdAt = masaContoh,
    )

    private fun buatSlip(id: String, tahunId: String) = SlipGaji(
        id = id,
        tahunId = tahunId,
        pekerjaanId = "kerja-1",
        bulan = 1,
        gajiKasar = 5_000.0,
        pcb = 100.0,
        kwsp = 550.0,
        socso = 25.0,
        createdAt = masaContoh,
    )

    private fun buatResit(id: String, tahun: Int) = Resit(
        id = id,
        kategoriId = "kat-1",
        tarikh = LocalDate(tahun, 3, 15),
        amaun = 120.0,
        createdAt = masaContoh,
    )

    @Test
    fun `statusLangkahMula mengira bilanganSelesai kemajuan dan semuaSelesai dengan tepat`() {
        val kosong = StatusLangkahMula()
        assertEquals(0, kosong.bilanganSelesai)
        assertEquals(0f, kosong.kemajuan, 0.001f)
        assertFalse(kosong.semuaSelesai)

        val separuh = StatusLangkahMula(
            adaTahunTaksiran = true,
            adaKategoriPelepasan = true,
        )
        assertEquals(2, separuh.bilanganSelesai)
        assertEquals(0.5f, separuh.kemajuan, 0.001f)
        assertFalse(separuh.semuaSelesai)

        val penuh = StatusLangkahMula(
            adaTahunTaksiran = true,
            adaKategoriPelepasan = true,
            adaSlipGaji = true,
            adaResitPertama = true,
        )
        assertEquals(4, penuh.bilanganSelesai)
        assertEquals(1f, penuh.kemajuan, 0.001f)
        assertTrue(penuh.semuaSelesai)
    }

    @Test
    fun `tunjukPanduanLangkahMula hanya true untuk pengguna baharu yang siap muat dan belum selesai`() {
        val sedangMuat = DashboardUiState(
            isLoading = true,
            panduanMulaDitutup = false,
            sejarahLangkahMula = SejarahLangkahMula(),
            statusLangkahMula = StatusLangkahMula(),
        )
        assertFalse(sedangMuat.tunjukPanduanLangkahMula)

        val sejarahBelumSiap = DashboardUiState(
            isLoading = false,
            panduanMulaDitutup = false,
            sejarahLangkahMula = null,
            statusLangkahMula = StatusLangkahMula(adaTahunTaksiran = true),
        )
        assertFalse(sejarahBelumSiap.tunjukPanduanLangkahMula)

        val penggunaLama = DashboardUiState(
            isLoading = false,
            panduanMulaDitutup = false,
            sejarahLangkahMula = SejarahLangkahMula(adaRekodTahunLain = true),
            statusLangkahMula = StatusLangkahMula(adaTahunTaksiran = true),
        )
        assertFalse(penggunaLama.tunjukPanduanLangkahMula)

        val sudahDitutup = DashboardUiState(
            isLoading = false,
            panduanMulaDitutup = true,
            sejarahLangkahMula = SejarahLangkahMula(),
            statusLangkahMula = StatusLangkahMula(),
        )
        assertFalse(sudahDitutup.tunjukPanduanLangkahMula)

        val sudahPenuh = DashboardUiState(
            isLoading = false,
            panduanMulaDitutup = false,
            sejarahLangkahMula = SejarahLangkahMula(),
            statusLangkahMula = StatusLangkahMula(
                adaTahunTaksiran = true,
                adaKategoriPelepasan = true,
                adaSlipGaji = true,
                adaResitPertama = true,
            ),
        )
        assertFalse(sudahPenuh.tunjukPanduanLangkahMula)

        val perluTunjuk = DashboardUiState(
            isLoading = false,
            panduanMulaDitutup = false,
            sejarahLangkahMula = SejarahLangkahMula(),
            statusLangkahMula = StatusLangkahMula(adaTahunTaksiran = true),
        )
        assertTrue(perluTunjuk.tunjukPanduanLangkahMula)
    }

    @Test
    fun `nilaiSejarahLangkahMula mengesan pengguna baharu dan pengguna lama dengan tepat`() {
        val tahunList = listOf(
            buatTahun(id = "t-2026", tahun = 2026),
            buatTahun(id = "t-2027", tahun = 2027),
        )

        val kosong = nilaiSejarahLangkahMula(
            slips = emptyList(),
            resits = emptyList(),
            tahunList = tahunList,
            tahunSemasa = 2027,
        )
        assertFalse(kosong.adalahPenggunaLama)
        assertFalse(kosong.adaSlipManaManaTahun)
        assertFalse(kosong.adaResitManaManaTahun)

        val slipTahunLain = nilaiSejarahLangkahMula(
            slips = listOf(buatSlip(id = "s-1", tahunId = "t-2026")),
            resits = emptyList(),
            tahunList = tahunList,
            tahunSemasa = 2027,
        )
        assertTrue(slipTahunLain.adalahPenggunaLama)
        assertTrue(slipTahunLain.adaRekodTahunLain)

        val resitTahunLain = nilaiSejarahLangkahMula(
            slips = emptyList(),
            resits = listOf(buatResit(id = "r-1", tahun = 2026)),
            tahunList = tahunList,
            tahunSemasa = 2027,
        )
        assertTrue(resitTahunLain.adalahPenggunaLama)
        assertTrue(resitTahunLain.adaRekodTahunLain)

        val slipTahunSemasaSahaja = nilaiSejarahLangkahMula(
            slips = listOf(buatSlip(id = "s-2", tahunId = "t-2027")),
            resits = emptyList(),
            tahunList = tahunList,
            tahunSemasa = 2027,
        )
        assertFalse(slipTahunSemasaSahaja.adalahPenggunaLama)
        assertTrue(slipTahunSemasaSahaja.adaSlipManaManaTahun)
        assertFalse(slipTahunSemasaSahaja.adaResitManaManaTahun)

        val resitTahunSemasaSahaja = nilaiSejarahLangkahMula(
            slips = emptyList(),
            resits = listOf(buatResit(id = "r-2", tahun = 2027)),
            tahunList = tahunList,
            tahunSemasa = 2027,
        )
        assertFalse(resitTahunSemasaSahaja.adalahPenggunaLama)
        assertFalse(resitTahunSemasaSahaja.adaSlipManaManaTahun)
        assertTrue(resitTahunSemasaSahaja.adaResitManaManaTahun)

        val lengkapTahunSemasa = nilaiSejarahLangkahMula(
            slips = listOf(buatSlip(id = "s-3", tahunId = "t-2027")),
            resits = listOf(buatResit(id = "r-3", tahun = 2027)),
            tahunList = tahunList,
            tahunSemasa = 2027,
        )
        assertTrue(lengkapTahunSemasa.adalahPenggunaLama)
        assertFalse(lengkapTahunSemasa.adaRekodTahunLain)
    }
}
