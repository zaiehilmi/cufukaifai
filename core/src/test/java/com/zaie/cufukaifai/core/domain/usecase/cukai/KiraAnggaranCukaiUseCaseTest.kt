package com.zaie.cufukaifai.core.domain.usecase.cukai

import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.ModPengiraanCukai
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.SlipGaji
import com.zaie.cufukaifai.core.domain.model.StatusBakiCukai
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.core.domain.model.StatusSemakanPcb
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.DapatkanRingkasanPelepasanUseCase
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.RingkasanPelepasan
import com.zaie.cufukaifai.core.util.sekarang
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KiraAnggaranCukaiUseCaseTest {

    private fun buatSlip(
        bulan: Int,
        gajiKasar: Double,
        pcb: Double = 0.0,
        kwsp: Double = 0.0,
        socso: Double = 0.0,
        id: String = "s-$bulan",
    ): SlipGaji = SlipGaji(
        id = id,
        tahunId = "t-2025",
        pekerjaanId = "p-1",
        bulan = bulan,
        gajiKasar = gajiKasar,
        pcb = pcb,
        kwsp = kwsp,
        socso = socso,
        createdAt = sekarang(),
    )

    private fun buatRingkasan(
        slips: List<SlipGaji>,
        profil: ProfilPengguna = ProfilPengguna(),
        kategoriList: List<KategoriPelepasan> = emptyList(),
        resitList: List<Resit> = emptyList(),
        jumlahRebat: Double = 0.0,
        tahun: Int = 2025,
    ): RingkasanPelepasan = DapatkanRingkasanPelepasanUseCase.hitungRingkasan(
        tahunId = "t-2025",
        kategoriList = kategoriList,
        rebatList = emptyList(),
        resitList = resitList,
        allSlips = slips,
        profil = profil,
        tahun = tahun,
    ).copy(jumlahRebatKeseluruhan = jumlahRebat)

    @Test
    fun `tiada slip gaji menghasilkan null`() {
        val ringkasan = buatRingkasan(slips = emptyList())
        val hasil = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = ringkasan,
            slips = emptyList(),
            profil = ProfilPengguna(),
        )
        assertNull(hasil)
    }

    @Test
    fun `slip kurang 12 bulan lalai ke mod unjuran dan boleh tukar ke sebenar`() {
        val resit = Resit(
            id = "r-1",
            kategoriId = "kat-gaya",
            tarikh = LocalDate(2025, 2, 1),
            amaun = 2000.0,
            createdAt = sekarang(),
        )
        val kategori = KategoriPelepasan(
            id = "kat-gaya",
            tahunId = "t-2025",
            kod = "GAYA_HIDUP",
            nama = "Gaya Hidup",
            hadMaksimum = 2500.0,
            aktif = true,
            susunan = 1,
            createdAt = sekarang(),
        )
        val slips = (1..3).map { buatSlip(bulan = it, gajiKasar = 5000.0, pcb = 150.0, kwsp = 550.0) }
        val ringkasan = buatRingkasan(slips = slips, kategoriList = listOf(kategori), resitList = listOf(resit))

        val unjuran = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = ringkasan,
            slips = slips,
            profil = ProfilPengguna(),
        )!!
        assertEquals(ModPengiraanCukai.UNJURAN, unjuran.modAktif)
        assertTrue(unjuran.bolehTukarMod)
        assertEquals(60_000.0, unjuran.pendapatanTahunan, 0.01)
        assertEquals(1_800.0, unjuran.pcbTahunan, 0.01)
        // KWSP unjuran = 550 * 12 = 6600 -> dihadkan RM4,000
        assertEquals(4_000.0, unjuran.pelepasanKwspAuto, 0.01)
        // Resit tidak diunjurkan -> kekal RM2,000
        assertEquals(2_000.0, unjuran.pelepasanResitDanSocso, 0.01)

        val sebenar = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = ringkasan,
            slips = slips,
            profil = ProfilPengguna(),
            modDipilih = ModPengiraanCukai.SEBENAR,
        )!!
        assertEquals(ModPengiraanCukai.SEBENAR, sebenar.modAktif)
        assertEquals(15_000.0, sebenar.pendapatanTahunan, 0.01)
        assertEquals(450.0, sebenar.pcbTahunan, 0.01)
        assertEquals(1_650.0, sebenar.pelepasanKwspAuto, 0.01)
    }

    @Test
    fun `dua slip bulan sama dikira sebagai satu bulan unik`() {
        val slips = listOf(
            buatSlip(bulan = 3, gajiKasar = 3000.0, pcb = 50.0, kwsp = 300.0, id = "s-3a"),
            buatSlip(bulan = 3, gajiKasar = 2000.0, pcb = 30.0, kwsp = 200.0, id = "s-3b"),
        )
        val ringkasan = buatRingkasan(slips = slips)
        val hasil = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = ringkasan,
            slips = slips,
            profil = ProfilPengguna(),
        )!!
        assertEquals(1, hasil.bilBulanSlipUnik)
        assertEquals(60_000.0, hasil.pendapatanTahunan, 0.01)
        assertEquals(960.0, hasil.pcbTahunan, 0.01)
    }

    @Test
    fun `12 bulan unik guna mod sebenar tanpa toggle`() {
        val slips = (1..12).map { buatSlip(bulan = it, gajiKasar = 5000.0, pcb = 100.0, kwsp = 300.0) }
        val ringkasan = buatRingkasan(slips = slips)
        val hasil = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = ringkasan,
            slips = slips,
            profil = ProfilPengguna(),
            modDipilih = ModPengiraanCukai.UNJURAN,
        )!!
        assertEquals(ModPengiraanCukai.SEBENAR, hasil.modAktif)
        assertFalse(hasil.bolehTukarMod)
        assertEquals(3_600.0, hasil.pelepasanKwspAuto, 0.01)
    }

    @Test
    fun `auto kwsp sifar jika kategori KWSP atau EPF sudah wujud`() {
        val slips = (1..12).map { buatSlip(bulan = it, gajiKasar = 5000.0, kwsp = 500.0) }
        val katKwsp = KategoriPelepasan(
            id = "kat-kwsp",
            tahunId = "t-2025",
            kod = "kwsp",
            nama = "KWSP & Insurans",
            hadMaksimum = 7000.0,
            aktif = true,
            susunan = 1,
            createdAt = sekarang(),
        )
        val katEpf = katKwsp.copy(id = "kat-epf", kod = "EPF")

        val hasilKwsp = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = buatRingkasan(slips = slips, kategoriList = listOf(katKwsp)),
            slips = slips,
            profil = ProfilPengguna(),
        )!!
        val hasilEpf = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = buatRingkasan(slips = slips, kategoriList = listOf(katEpf)),
            slips = slips,
            profil = ProfilPengguna(),
        )!!

        assertEquals(0.0, hasilKwsp.pelepasanKwspAuto, 0.01)
        assertEquals(0.0, hasilEpf.pelepasanKwspAuto, 0.01)
    }

    @Test
    fun `sempadan rebat statutori RM35000 dan RM35000_01`() {
        val profil = ProfilPengguna(
            statusPerkahwinan = StatusPerkahwinan.BERKAHWIN,
            pasanganTiadaPendapatan = true,
        )
        // Individu 9000 + Pasangan 4000 = 13000 pelepasan
        val slipsTepat = (1..12).map { buatSlip(bulan = it, gajiKasar = 4000.0) } // 48,000 - 13,000 = 35,000
        val hasilTepat = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = buatRingkasan(slips = slipsTepat, profil = profil),
            slips = slipsTepat,
            profil = profil,
        )!!
        assertEquals(35_000.0, hasilTepat.pendapatanBercukai, 0.01)
        assertEquals(400.0, hasilTepat.rebatIndividu, 0.01)
        assertEquals(400.0, hasilTepat.rebatPasangan, 0.01)
        // Cukai kasar 600, rebat 800 -> cukaiBersih dikekang kepada 0.0
        assertEquals(0.0, hasilTepat.cukaiBersih, 0.01)
        assertEquals(600.0, hasilTepat.jumlahRebatDipakai, 0.01)

        val slipsLebih = (1..11).map { buatSlip(bulan = it, gajiKasar = 4000.0) } +
            buatSlip(bulan = 12, gajiKasar = 4000.01)
        val hasilLebih = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = buatRingkasan(slips = slipsLebih, profil = profil),
            slips = slipsLebih,
            profil = profil,
        )!!
        assertEquals(35_000.01, hasilLebih.pendapatanBercukai, 0.001)
        assertEquals(0.0, hasilLebih.rebatIndividu, 0.01)
        assertEquals(0.0, hasilLebih.rebatPasangan, 0.01)
        assertEquals(600.0006, hasilLebih.cukaiBersih, 0.001)
    }

    @Test
    fun `pendapatan bercukai sifar dengan PCB memberi pulangan penuh`() {
        val slips = (1..12).map { buatSlip(bulan = it, gajiKasar = 500.0, pcb = 20.0) }
        val hasil = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = buatRingkasan(slips = slips),
            slips = slips,
            profil = ProfilPengguna(),
        )!!
        assertEquals(0.0, hasil.pendapatanBercukai, 0.01)
        assertEquals(0.0, hasil.rebatIndividu, 0.01)
        assertEquals(0.0, hasil.cukaiBersih, 0.01)
        assertEquals(StatusBakiCukai.PULANGAN, hasil.statusBaki)
        assertEquals(240.0, hasil.amaunBakiAtauPulangan, 0.01)
    }

    @Test
    fun `status baki cukai pulangan baki bayar dan seimbang termasuk epsilon`() {
        // Gaji 50,000, pelepasan 9,000 -> bercukai 41,000
        // Cukai kasar: 1,500 (50k?) -> 35k=600 + 6k*6%=360 => 960.0
        val baseGaji = 50_000.0 / 12.0

        val slipsPulangan = (1..12).map { buatSlip(bulan = it, gajiKasar = baseGaji, pcb = 100.0) } // pcb 1200
        val resPulangan = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = buatRingkasan(slips = slipsPulangan),
            slips = slipsPulangan,
            profil = ProfilPengguna(),
        )!!
        assertEquals(StatusBakiCukai.PULANGAN, resPulangan.statusBaki)
        assertEquals(240.0, resPulangan.amaunBakiAtauPulangan, 0.01)

        val slipsBaki = (1..12).map { buatSlip(bulan = it, gajiKasar = baseGaji, pcb = 50.0) } // pcb 600
        val resBaki = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = buatRingkasan(slips = slipsBaki),
            slips = slipsBaki,
            profil = ProfilPengguna(),
        )!!
        assertEquals(StatusBakiCukai.BAKI_BAYAR, resBaki.statusBaki)
        assertEquals(360.0, resBaki.amaunBakiAtauPulangan, 0.01)

        // PCB = 960.003 -> diff 0.003 < 0.005 => SEIMBANG
        val slipsSeimbang = (1..12).map { buatSlip(bulan = it, gajiKasar = baseGaji, pcb = 960.003 / 12.0) }
        val resSeimbang = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = buatRingkasan(slips = slipsSeimbang),
            slips = slipsSeimbang,
            profil = ProfilPengguna(),
        )!!
        assertEquals(StatusBakiCukai.SEIMBANG, resSeimbang.statusBaki)
        assertEquals(0.0, resSeimbang.amaunBakiAtauPulangan, 0.001)
    }

    @Test
    fun `penjimatan profil mengira impak pasangan anak dan oku serta sifar untuk bujang`() {
        val slips = (1..12).map { buatSlip(bulan = it, gajiKasar = 6000.0) } // 72,000 setahun

        val bujang = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = buatRingkasan(slips = slips, profil = ProfilPengguna()),
            slips = slips,
            profil = ProfilPengguna(),
        )!!
        assertEquals(0.0, bujang.penjimatanProfil, 0.01)

        val profilKeluarga = ProfilPengguna(
            statusPerkahwinan = StatusPerkahwinan.BERKAHWIN,
            pasanganTiadaPendapatan = true,
            bilanganAnak = 2,
            isOku = true,
        )
        val keluarga = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = buatRingkasan(slips = slips, profil = profilKeluarga),
            slips = slips,
            profil = profilKeluarga,
        )!!
        assertTrue(keluarga.penjimatanProfil > 0.0)
        assertEquals(bujang.cukaiBersih - keluarga.cukaiBersih, keluarga.penjimatanProfil, 0.01)

        // Uji juga kiraDenganProfilGantian daripada ringkasan bujang
        val pratonton = KiraAnggaranCukaiUseCase.kiraDenganProfilGantian(
            tahunId = "t-2025",
            tahun = 2025,
            ringkasanAsal = buatRingkasan(slips = slips, profil = ProfilPengguna()),
            profilGantian = profilKeluarga,
        )
        assertNotNull(pratonton)
        assertEquals(keluarga.cukaiBersih, pratonton!!.cukaiBersih, 0.01)
        assertEquals(keluarga.pelepasanProfil, pratonton.pelepasanProfil, 0.01)
    }

    @Test
    fun `gaji kasar sifar tidak menghasilkan NaN`() {
        val slips = listOf(buatSlip(bulan = 1, gajiKasar = 0.0))
        val hasil = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = buatRingkasan(slips = slips),
            slips = slips,
            profil = ProfilPengguna(),
        )!!
        assertEquals(0.0, hasil.kadarEfektif, 0.001)
        assertFalse(hasil.kadarEfektif.isNaN())
    }

    @Test
    fun `kira mengisi semakanPcb secara automatik`() {
        val slips = (1..6).map {
            buatSlip(bulan = it, gajiKasar = 6_000.0, pcb = 350.0, kwsp = 660.0)
        }
        val hasil = KiraAnggaranCukaiUseCase.kira(
            tahun = 2025,
            ringkasan = buatRingkasan(slips = slips, profil = ProfilPengguna()),
            slips = slips,
            profil = ProfilPengguna(),
            modDipilih = ModPengiraanCukai.UNJURAN,
        )!!
        assertNotNull(hasil.semakanPcb)
        assertEquals(StatusSemakanPcb.TERLEBIH_POTONG, hasil.semakanPcb!!.status)
        assertTrue(hasil.semakanPcb.adalahUnjuran)
    }

    @Test
    fun `tahun taksiran 2027 guna pelepasan individu RM12000 dan kadar cukai baharu tanpa menjejaskan 2026`() {
        val slips = (1..12).map { buatSlip(bulan = it, gajiKasar = 10_000.0, kwsp = 0.0) }

        val hasil2026 = KiraAnggaranCukaiUseCase.kira(
            tahun = 2026,
            ringkasan = buatRingkasan(slips = slips, profil = ProfilPengguna(), tahun = 2026),
            slips = slips,
            profil = ProfilPengguna(),
        )!!
        assertEquals(9_000.0, hasil2026.jumlahPelepasan, 0.01)
        assertEquals(111_000.0, hasil2026.pendapatanBercukai, 0.01)
        assertEquals(12_150.0, hasil2026.cukaiKasar, 0.01)
        assertEquals(25.0, hasil2026.kadarMarginal, 0.001)

        val hasil2027 = KiraAnggaranCukaiUseCase.kira(
            tahun = 2027,
            ringkasan = buatRingkasan(slips = slips, profil = ProfilPengguna(), tahun = 2027),
            slips = slips,
            profil = ProfilPengguna(),
        )!!
        assertEquals(12_000.0, hasil2027.jumlahPelepasan, 0.01)
        assertEquals(108_000.0, hasil2027.pendapatanBercukai, 0.01)
        assertEquals(11_020.0, hasil2027.cukaiKasar, 0.01)
        assertEquals(24.0, hasil2027.kadarMarginal, 0.001)
    }
}
