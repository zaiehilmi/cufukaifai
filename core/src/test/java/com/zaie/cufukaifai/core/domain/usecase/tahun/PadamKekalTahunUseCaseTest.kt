package com.zaie.cufukaifai.core.domain.usecase.tahun

import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.SlipGaji
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.utils.DataError
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import com.zaie.cufukaifai.core.domain.repository.KategoriRebatRepository
import com.zaie.cufukaifai.core.domain.repository.ProfilPenggunaRepository
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import com.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import com.zaie.cufukaifai.core.model.CreateTahunRequest
import com.zaie.cufukaifai.core.util.sekarang
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PadamKekalTahunUseCaseTest {

    private val now = sekarang()
    private val tahunId = "t-2025"

    @Test
    fun `berjaya padam fail storage rekod DB dan profil lokal`() = runBlocking {
        val tahunRepo = FakeTahunRepo()
        val katRepo = FakeKategoriRepo(
            Resource.Success(
                listOf(
                    KategoriPelepasan(
                        id = "k-1",
                        tahunId = tahunId,
                        kod = "GAYA_HIDUP",
                        nama = "Gaya Hidup",
                        hadMaksimum = 2500.0,
                        aktif = true,
                        susunan = 1,
                        createdAt = now,
                    )
                )
            )
        )
        val rebatRepo = FakeRebatRepo(
            Resource.Success(
                listOf(
                    KategoriRebat(
                        id = "r-1",
                        tahunId = tahunId,
                        nama = "Zakat",
                        aktif = true,
                        susunan = 1,
                    )
                )
            )
        )
        val resitRepo = FakeResitRepo(
            Resource.Success(
                listOf(
                    Resit(
                        id = "res-1",
                        kategoriId = "k-1",
                        tarikh = LocalDate(2025, 4, 1),
                        amaun = 50.0,
                        gambarUrl = "https://example.com/resit1.jpg",
                        createdAt = now,
                    ),
                    Resit(
                        id = "res-2",
                        rebatId = "r-1",
                        tarikh = LocalDate(2025, 5, 1),
                        amaun = 20.0,
                        gambarUrl = null,
                        createdAt = now,
                    ),
                )
            )
        )
        val slipRepo = FakeSlipRepo(
            Resource.Success(
                listOf(
                    SlipGaji(
                        id = "s-1",
                        tahunId = tahunId,
                        pekerjaanId = "p-1",
                        bulan = 1,
                        gajiKasar = 5000.0,
                        pcb = 100.0,
                        kwsp = 550.0,
                        socso = 20.0,
                        dokumenUrl = "https://example.com/slip1.pdf",
                        createdAt = now,
                    )
                )
            )
        )
        val profilRepo = FakeProfilRepo()

        val useCase = PadamKekalTahunUseCase(tahunRepo, katRepo, rebatRepo, resitRepo, slipRepo, profilRepo)
        val hasil = useCase(tahunId)

        assertTrue(hasil is Resource.Success)
        assertEquals(listOf("https://example.com/resit1.jpg"), resitRepo.deletedUrls)
        assertEquals(listOf("https://example.com/slip1.pdf"), slipRepo.deletedUrls)
        assertEquals(listOf(tahunId), tahunRepo.deletedIds)
        assertEquals(listOf(tahunId), profilRepo.deletedTahunIds)
    }

    @Test
    fun `tidak padam DB apabila carian kategori gagal`() = runBlocking {
        val tahunRepo = FakeTahunRepo()
        val profilRepo = FakeProfilRepo()
        val useCase = PadamKekalTahunUseCase(
            tahunRepo = tahunRepo,
            kategoriRepo = FakeKategoriRepo(Resource.Error(DataError.Network("timeout"))),
            rebatRepo = FakeRebatRepo(Resource.Success(emptyList())),
            resitRepo = FakeResitRepo(Resource.Success(emptyList())),
            slipRepo = FakeSlipRepo(Resource.Success(emptyList())),
            profilRepo = profilRepo,
        )

        val hasil = useCase(tahunId)

        assertTrue(hasil is Resource.Error)
        assertTrue(tahunRepo.deletedIds.isEmpty())
        assertTrue(profilRepo.deletedTahunIds.isEmpty())
    }

    @Test
    fun `tidak padam DB apabila carian rebat gagal`() = runBlocking {
        val tahunRepo = FakeTahunRepo()
        val profilRepo = FakeProfilRepo()
        val useCase = PadamKekalTahunUseCase(
            tahunRepo = tahunRepo,
            kategoriRepo = FakeKategoriRepo(Resource.Success(emptyList())),
            rebatRepo = FakeRebatRepo(Resource.Error(DataError.Network("timeout"))),
            resitRepo = FakeResitRepo(Resource.Success(emptyList())),
            slipRepo = FakeSlipRepo(Resource.Success(emptyList())),
            profilRepo = profilRepo,
        )

        val hasil = useCase(tahunId)

        assertTrue(hasil is Resource.Error)
        assertTrue(tahunRepo.deletedIds.isEmpty())
        assertTrue(profilRepo.deletedTahunIds.isEmpty())
    }

    @Test
    fun `tidak padam DB apabila carian resit gagal`() = runBlocking {
        val tahunRepo = FakeTahunRepo()
        val profilRepo = FakeProfilRepo()
        val useCase = PadamKekalTahunUseCase(
            tahunRepo = tahunRepo,
            kategoriRepo = FakeKategoriRepo(
                Resource.Success(
                    listOf(
                        KategoriPelepasan(
                            id = "k-1",
                            tahunId = tahunId,
                            kod = "GAYA_HIDUP",
                            nama = "Gaya Hidup",
                            hadMaksimum = 2500.0,
                            aktif = true,
                            susunan = 1,
                            createdAt = now,
                        )
                    )
                )
            ),
            rebatRepo = FakeRebatRepo(Resource.Success(emptyList())),
            resitRepo = FakeResitRepo(Resource.Error(DataError.Network("timeout"))),
            slipRepo = FakeSlipRepo(Resource.Success(emptyList())),
            profilRepo = profilRepo,
        )

        val hasil = useCase(tahunId)

        assertTrue(hasil is Resource.Error)
        assertTrue(tahunRepo.deletedIds.isEmpty())
        assertTrue(profilRepo.deletedTahunIds.isEmpty())
    }

    @Test
    fun `tidak padam DB apabila carian slip gaji gagal`() = runBlocking {
        val tahunRepo = FakeTahunRepo()
        val profilRepo = FakeProfilRepo()
        val useCase = PadamKekalTahunUseCase(
            tahunRepo = tahunRepo,
            kategoriRepo = FakeKategoriRepo(Resource.Success(emptyList())),
            rebatRepo = FakeRebatRepo(Resource.Success(emptyList())),
            resitRepo = FakeResitRepo(Resource.Success(emptyList())),
            slipRepo = FakeSlipRepo(Resource.Error(DataError.Network("timeout"))),
            profilRepo = profilRepo,
        )

        val hasil = useCase(tahunId)

        assertTrue(hasil is Resource.Error)
        assertTrue(tahunRepo.deletedIds.isEmpty())
        assertTrue(profilRepo.deletedTahunIds.isEmpty())
    }

    private class FakeTahunRepo : TahunTaksiranRepository {
        val deletedIds = mutableListOf<String>()
        override fun getTahunList(): FlowResource<List<TahunTaksiran>> = flowOf(Resource.Success(emptyList()))
        override fun getTahunDipadamList(): FlowResource<List<TahunTaksiran>> = flowOf(Resource.Success(emptyList()))
        override suspend fun getTahunById(id: String): Resource<TahunTaksiran?> = Resource.Success(null)
        override suspend fun dapatkanSenaraiTahunDipadam(): Resource<List<TahunTaksiran>> = Resource.Success(emptyList())
        override suspend fun createTahun(request: CreateTahunRequest): Resource<TahunTaksiran> =
            Resource.Error(DataError.Unknown)
        override suspend fun updateStatus(id: String, status: TahunStatus): Resource<TahunTaksiran> =
            Resource.Error(DataError.Unknown)
        override suspend fun softDeleteTahun(id: String): Resource<TahunTaksiran> =
            Resource.Error(DataError.Unknown)
        override suspend fun pulihkanTahun(id: String): Resource<TahunTaksiran> =
            Resource.Error(DataError.Unknown)
        override suspend fun deleteTahun(id: String): Resource<Unit> {
            deletedIds.add(id)
            return Resource.Success(Unit)
        }
    }

    private class FakeKategoriRepo(
        private val response: Resource<List<KategoriPelepasan>>,
    ) : KategoriPelepasanRepository {
        override fun dapatkanSemua(): FlowResource<List<KategoriPelepasan>> = flowOf(response)
        override fun dapatkanMengikutTahun(tahunId: String): FlowResource<List<KategoriPelepasan>> = flowOf(response)
        override fun dapatkanSejarah(kod: String): FlowResource<List<KategoriPelepasan>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkan(id: String): FlowResource<KategoriPelepasan?> = flowOf(Resource.Success(null))
        override suspend fun tambah(kategori: KategoriPelepasan): Resource<Unit> = Resource.Success(Unit)
        override suspend fun tambahBanyak(senaraiKategori: List<KategoriPelepasan>): Resource<Unit> = Resource.Success(Unit)
        override suspend fun kemaskini(kategori: KategoriPelepasan): Resource<Unit> = Resource.Success(Unit)
        override suspend fun padam(id: String): Resource<Unit> = Resource.Success(Unit)
    }

    private class FakeRebatRepo(
        private val response: Resource<List<KategoriRebat>>,
    ) : KategoriRebatRepository {
        override fun getKategoriRebat(tahunId: String): FlowResource<List<KategoriRebat>> = flowOf(response)
        override suspend fun getKategoriRebatById(id: String): Resource<KategoriRebat> = Resource.Error(DataError.NotFound)
        override suspend fun tambah(item: KategoriRebat): Resource<Unit> = Resource.Success(Unit)
        override suspend fun tambahBanyak(items: List<KategoriRebat>): Resource<Unit> = Resource.Success(Unit)
        override suspend fun kemaskini(item: KategoriRebat): Resource<Unit> = Resource.Success(Unit)
        override suspend fun padam(id: String): Resource<Unit> = Resource.Success(Unit)
        override fun dapatkanSejarah(nama: String): FlowResource<List<KategoriRebat>> = flowOf(Resource.Success(emptyList()))
    }

    private class FakeResitRepo(
        private val response: Resource<List<Resit>>,
    ) : ResitRepository {
        val deletedUrls = mutableListOf<String>()
        override fun dapatkanSemua(): FlowResource<List<Resit>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkanSemua(kategoriId: String): FlowResource<List<Resit>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkanSemuaRebat(rebatId: String): FlowResource<List<Resit>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkanBagiKategoriDanRebat(kategoriIds: List<String>, rebatIds: List<String>): FlowResource<List<Resit>> =
            flowOf(response)
        override fun dapatkan(id: String): FlowResource<Resit?> = flowOf(Resource.Success(null))
        override suspend fun tambah(resit: Resit): Resource<Unit> = Resource.Success(Unit)
        override suspend fun kemaskini(resit: Resit): Resource<Unit> = Resource.Success(Unit)
        override suspend fun padam(id: String): Resource<Unit> = Resource.Success(Unit)
        override suspend fun muatNaikFail(tahun: Int, vendor: String, namaFail: String, bytes: ByteArray): Resource<String> =
            Resource.Error(DataError.Unknown)
        override fun muatTurunFail(path: String): FlowResource<ByteArray> = flowOf(Resource.Success(byteArrayOf()))
        override fun muatTurunFailDenganProgress(path: String): FlowResource<ByteArray> = flowOf(Resource.Success(byteArrayOf()))
        override suspend fun padamFail(url: String): Resource<Unit> {
            deletedUrls.add(url)
            return Resource.Success(Unit)
        }
    }

    private class FakeSlipRepo(
        private val response: Resource<List<SlipGaji>>,
    ) : SlipGajiRepository {
        val deletedUrls = mutableListOf<String>()
        override fun dapatkanSemua(): FlowResource<List<SlipGaji>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkanSemua(pekerjaanId: String): FlowResource<List<SlipGaji>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkanBagiTahun(tahunId: String): FlowResource<List<SlipGaji>> = flowOf(response)
        override fun dapatkan(id: String): FlowResource<SlipGaji?> = flowOf(Resource.Success(null))
        override suspend fun tambah(slipGaji: SlipGaji): Resource<Unit> = Resource.Success(Unit)
        override suspend fun kemaskini(slipGaji: SlipGaji): Resource<Unit> = Resource.Success(Unit)
        override suspend fun padam(id: String): Resource<Unit> = Resource.Success(Unit)
        override suspend fun muatNaikFail(
            pekerjaanId: String,
            namaMajikan: String,
            tahun: Int,
            bulan: Int,
            namaFail: String,
            bytes: ByteArray,
        ): Resource<String> = Resource.Error(DataError.Unknown)
        override fun muatTurunFail(path: String): FlowResource<ByteArray> = flowOf(Resource.Success(byteArrayOf()))
        override fun muatTurunFailDenganProgress(path: String): FlowResource<ByteArray> = flowOf(Resource.Success(byteArrayOf()))
        override suspend fun padamFail(url: String): Resource<Unit> {
            deletedUrls.add(url)
            return Resource.Success(Unit)
        }
    }

    private class FakeProfilRepo : ProfilPenggunaRepository {
        val deletedTahunIds = mutableListOf<String>()
        override fun dapatkanProfil(bagiTahunId: String?): Flow<ProfilPengguna> = flowOf(ProfilPengguna())
        override suspend fun simpanProfil(bagiTahunId: String?, profil: ProfilPengguna) = Unit
        override suspend fun padamProfil(bagiTahunId: String) {
            deletedTahunIds.add(bagiTahunId)
        }
    }
}
