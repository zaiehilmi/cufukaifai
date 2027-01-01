package com.zaie.cufukaifai.core.domain.usecase.resit

import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.utils.DataError
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import com.zaie.cufukaifai.core.domain.repository.KategoriRebatRepository
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import com.zaie.cufukaifai.core.model.CreateTahunRequest
import com.zaie.cufukaifai.core.util.sekarang
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SimpanResitUseCaseTest {

    private val now = sekarang()
    private val ta2025Final = TahunTaksiran(
        id = "t-2025",
        tahun = 2025,
        tarikhMula = LocalDate(2025, 1, 1),
        tarikhAkhir = LocalDate(2025, 12, 31),
        tarikhExpire = LocalDate(2032, 12, 31),
        status = TahunStatus.FINALIZED,
        createdAt = now,
    )
    private val ta2027 = TahunTaksiran(
        id = "t-2027",
        tahun = 2027,
        tarikhMula = LocalDate(2027, 1, 1),
        tarikhAkhir = LocalDate(2027, 12, 31),
        tarikhExpire = LocalDate(2034, 12, 31),
        status = TahunStatus.DRAFT,
        createdAt = now,
    )
    private val kat2025 = KategoriPelepasan(
        id = "k-2025",
        tahunId = "t-2025",
        kod = "GAYA_HIDUP",
        nama = "Gaya Hidup",
        hadMaksimum = 2500.0,
        aktif = true,
        susunan = 1,
        createdAt = now,
    )
    private val kat2027 = KategoriPelepasan(
        id = "k-2027",
        tahunId = "t-2027",
        kod = "GAYA_HIDUP",
        nama = "Langganan AI",
        hadMaksimum = 2500.0,
        aktif = true,
        susunan = 1,
        createdAt = now,
    )
    private val rebat2027 = KategoriRebat(
        id = "r-2027",
        tahunId = "t-2027",
        nama = "Zakat",
        aktif = true,
        susunan = 1,
    )

    private fun ciptaUseCase(resitRepo: FakeResitRepository) = SimpanResitUseCase(
        repository = resitRepo,
        kategoriRepo = FakeKategoriRepository(mapOf(kat2025.id to kat2025, kat2027.id to kat2027)),
        rebatRepo = FakeRebatRepository(mapOf(rebat2027.id to rebat2027)),
        tahunRepo = FakeTahunRepository(mapOf(ta2025Final.id to ta2025Final, ta2027.id to ta2027)),
    )

    @Test
    fun `pelepasan dan rebat tahun 2027 disekat sebelum 1 Januari tanpa muat naik atau simpan`() = runBlocking {
        val fakeResit = FakeResitRepository()
        val useCase = ciptaUseCase(fakeResit)

        val resKat = useCase(
            editResitId = null,
            kategoriId = kat2027.id,
            isRebat = false,
            tarikh = LocalDate(2027, 1, 1),
            amaun = 99.0,
            vendor = "AI Studio",
            nota = "",
            gambarNama = "resit.jpg",
            bytes = byteArrayOf(1, 2, 3),
            existingGambarUrl = null,
            urlAsal = null,
            hariIni = LocalDate(2026, 12, 31),
        )
        assertTrue(resKat is Resource.Error)

        val resRebat = useCase(
            editResitId = null,
            kategoriId = rebat2027.id,
            isRebat = true,
            tarikh = LocalDate(2027, 1, 1),
            amaun = 50.0,
            vendor = "Lembaga Zakat",
            nota = "",
            gambarNama = "zakat.jpg",
            bytes = byteArrayOf(1, 2, 3),
            existingGambarUrl = null,
            urlAsal = null,
            hariIni = LocalDate(2026, 12, 31),
        )
        assertTrue(resRebat is Resource.Error)

        assertEquals(0, fakeResit.uploadCount)
        assertEquals(0, fakeResit.insertCount)
    }

    @Test
    fun `pelepasan dan rebat tahun 2027 dibenarkan bermula 1 Januari 2027`() = runBlocking {
        val fakeResit = FakeResitRepository()
        val useCase = ciptaUseCase(fakeResit)

        val resKat = useCase(
            editResitId = null,
            kategoriId = kat2027.id,
            isRebat = false,
            tarikh = LocalDate(2027, 1, 1),
            amaun = 99.0,
            vendor = "AI Studio",
            nota = "",
            gambarNama = "resit.jpg",
            bytes = byteArrayOf(1, 2, 3),
            existingGambarUrl = null,
            urlAsal = null,
            hariIni = LocalDate(2027, 1, 1),
        )
        assertTrue(resKat is Resource.Success)

        val resRebat = useCase(
            editResitId = null,
            kategoriId = rebat2027.id,
            isRebat = true,
            tarikh = LocalDate(2027, 1, 1),
            amaun = 50.0,
            vendor = "Lembaga Zakat",
            nota = "",
            gambarNama = "zakat.jpg",
            bytes = byteArrayOf(1, 2, 3),
            existingGambarUrl = null,
            urlAsal = null,
            hariIni = LocalDate(2027, 1, 1),
        )
        assertTrue(resRebat is Resource.Success)

        assertEquals(2, fakeResit.uploadCount)
        assertEquals(2, fakeResit.insertCount)
    }

    @Test
    fun `tarikh resit di luar tahun taksiran ditolak sebelum muat naik`() = runBlocking {
        val fakeResit = FakeResitRepository()
        val useCase = ciptaUseCase(fakeResit)

        val res = useCase(
            editResitId = null,
            kategoriId = kat2027.id,
            isRebat = false,
            tarikh = LocalDate(2026, 12, 31),
            amaun = 99.0,
            vendor = "AI Studio",
            nota = "",
            gambarNama = "resit.jpg",
            bytes = byteArrayOf(1, 2, 3),
            existingGambarUrl = null,
            urlAsal = null,
            hariIni = LocalDate(2027, 1, 5),
        )
        assertTrue(res is Resource.Error)
        assertEquals(0, fakeResit.uploadCount)
        assertEquals(0, fakeResit.insertCount)
    }

    @Test
    fun `tahun finalized masih membenarkan muat naik resit sebagai backup`() = runBlocking {
        val fakeResit = FakeResitRepository()
        val useCase = ciptaUseCase(fakeResit)

        val res = useCase(
            editResitId = null,
            kategoriId = kat2025.id,
            isRebat = false,
            tarikh = LocalDate(2025, 6, 15),
            amaun = 120.0,
            vendor = "Kedai Buku",
            nota = "Backup",
            gambarNama = "buku.jpg",
            bytes = byteArrayOf(1, 2, 3),
            existingGambarUrl = null,
            urlAsal = null,
            hariIni = LocalDate(2026, 12, 29),
        )
        assertTrue(res is Resource.Success)
        assertEquals(1, fakeResit.uploadCount)
        assertEquals(1, fakeResit.insertCount)
    }

    private class FakeResitRepository : ResitRepository {
        var uploadCount = 0
        var insertCount = 0

        override fun dapatkanSemua(): FlowResource<List<Resit>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkanSemua(kategoriId: String): FlowResource<List<Resit>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkanSemuaRebat(rebatId: String): FlowResource<List<Resit>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkanBagiKategoriDanRebat(kategoriIds: List<String>, rebatIds: List<String>): FlowResource<List<Resit>> =
            flowOf(Resource.Success(emptyList()))
        override fun dapatkan(id: String): FlowResource<Resit?> = flowOf(Resource.Success(null))
        override suspend fun tambah(resit: Resit): Resource<Unit> {
            insertCount++
            return Resource.Success(Unit)
        }
        override suspend fun kemaskini(resit: Resit): Resource<Unit> = Resource.Success(Unit)
        override suspend fun padam(id: String): Resource<Unit> = Resource.Success(Unit)
        override suspend fun muatNaikFail(tahun: Int, vendor: String, namaFail: String, bytes: ByteArray): Resource<String> {
            uploadCount++
            return Resource.Success("https://example.com/$tahun/$namaFail")
        }
        override fun muatTurunFail(path: String): FlowResource<ByteArray> = flowOf(Resource.Success(byteArrayOf()))
        override fun muatTurunFailDenganProgress(path: String): FlowResource<ByteArray> = flowOf(Resource.Success(byteArrayOf()))
        override suspend fun padamFail(url: String): Resource<Unit> = Resource.Success(Unit)
    }

    private class FakeKategoriRepository(
        private val items: Map<String, KategoriPelepasan>,
    ) : KategoriPelepasanRepository {
        override fun dapatkanSemua(): FlowResource<List<KategoriPelepasan>> = flowOf(Resource.Success(items.values.toList()))
        override fun dapatkanMengikutTahun(tahunId: String): FlowResource<List<KategoriPelepasan>> =
            flowOf(Resource.Success(items.values.filter { it.tahunId == tahunId }))
        override fun dapatkanSejarah(kod: String): FlowResource<List<KategoriPelepasan>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkan(id: String): FlowResource<KategoriPelepasan?> = flowOf(Resource.Success(items[id]))
        override suspend fun tambah(kategori: KategoriPelepasan): Resource<Unit> = Resource.Success(Unit)
        override suspend fun tambahBanyak(senaraiKategori: List<KategoriPelepasan>): Resource<Unit> = Resource.Success(Unit)
        override suspend fun kemaskini(kategori: KategoriPelepasan): Resource<Unit> = Resource.Success(Unit)
        override suspend fun padam(id: String): Resource<Unit> = Resource.Success(Unit)
    }

    private class FakeRebatRepository(
        private val items: Map<String, KategoriRebat>,
    ) : KategoriRebatRepository {
        override fun getKategoriRebat(tahunId: String): FlowResource<List<KategoriRebat>> =
            flowOf(Resource.Success(items.values.filter { it.tahunId == tahunId }))
        override suspend fun getKategoriRebatById(id: String): Resource<KategoriRebat> =
            items[id]?.let { Resource.Success(it) } ?: Resource.Error(DataError.NotFound)
        override suspend fun tambah(item: KategoriRebat): Resource<Unit> = Resource.Success(Unit)
        override suspend fun tambahBanyak(items: List<KategoriRebat>): Resource<Unit> = Resource.Success(Unit)
        override suspend fun kemaskini(item: KategoriRebat): Resource<Unit> = Resource.Success(Unit)
        override suspend fun padam(id: String): Resource<Unit> = Resource.Success(Unit)
        override fun dapatkanSejarah(nama: String): FlowResource<List<KategoriRebat>> = flowOf(Resource.Success(emptyList()))
    }

    private class FakeTahunRepository(
        private val items: Map<String, TahunTaksiran>,
    ) : TahunTaksiranRepository {
        override fun getTahunList(): FlowResource<List<TahunTaksiran>> = flowOf(Resource.Success(items.values.toList()))
        override fun getTahunDipadamList(): FlowResource<List<TahunTaksiran>> = flowOf(Resource.Success(emptyList()))
        override suspend fun getTahunById(id: String): Resource<TahunTaksiran?> = Resource.Success(items[id])
        override suspend fun dapatkanSenaraiTahunDipadam(): Resource<List<TahunTaksiran>> = Resource.Success(emptyList())
        override suspend fun createTahun(request: CreateTahunRequest): Resource<TahunTaksiran> =
            Resource.Error(DataError.Network("unused"))
        override suspend fun updateStatus(id: String, status: TahunStatus): Resource<TahunTaksiran> =
            Resource.Error(DataError.Network("unused"))
        override suspend fun softDeleteTahun(id: String): Resource<TahunTaksiran> =
            Resource.Error(DataError.Network("unused"))
        override suspend fun pulihkanTahun(id: String): Resource<TahunTaksiran> =
            Resource.Error(DataError.Network("unused"))
        override suspend fun deleteTahun(id: String): Resource<Unit> = Resource.Success(Unit)
    }
}
