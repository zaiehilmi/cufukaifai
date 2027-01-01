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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

class BersihkanTahunTamatTempohUseCaseTest {

    private val masaSemasa = Instant.parse("2026-02-01T00:00:00Z")

    private fun ciptaTahunDipadam(id: String, tahun: Int, umurHari: Int) = TahunTaksiran(
        id = id,
        tahun = tahun,
        tarikhMula = LocalDate(tahun, 1, 1),
        tarikhAkhir = LocalDate(tahun, 12, 31),
        tarikhExpire = LocalDate(tahun + 7, 12, 31),
        status = TahunStatus.DRAFT,
        createdAt = masaSemasa - 60.days,
        deletedAt = masaSemasa - umurHari.days,
    )

    private fun binaUseCase(tahunRepo: FakeTahunRepo) = BersihkanTahunTamatTempohUseCase(
        tahunRepo = tahunRepo,
        padamKekalTahunUseCase = PadamKekalTahunUseCase(
            tahunRepo = tahunRepo,
            kategoriRepo = NoOpKategoriRepo,
            rebatRepo = NoOpRebatRepo,
            resitRepo = NoOpResitRepo,
            slipRepo = NoOpSlipRepo,
            profilRepo = NoOpProfilRepo,
        ),
    )

    @Test
    fun `hanya tahun tamat tempoh 30 hari atau lebih dipadam kekal`() = runBlocking {
        val tahunRepo = FakeTahunRepo(
            senaraiDipadam = listOf(
                ciptaTahunDipadam("t-2023", 2023, umurHari = 35),
                ciptaTahunDipadam("t-2024", 2024, umurHari = 30),
                ciptaTahunDipadam("t-2025", 2025, umurHari = 29),
            )
        )

        val hasil = binaUseCase(tahunRepo).invoke(masaSemasa)

        assertEquals(Resource.Success(2), hasil)
        assertEquals(listOf("t-2023", "t-2024"), tahunRepo.deletedIds)
    }

    @Test
    fun `memulangkan ralat jika sebahagian pemadaman gagal`() = runBlocking {
        val tahunRepo = FakeTahunRepo(
            senaraiDipadam = listOf(
                ciptaTahunDipadam("t-2023", 2023, umurHari = 35),
                ciptaTahunDipadam("t-2024", 2024, umurHari = 31),
            ),
            failDeleteIds = setOf("t-2023"),
        )

        val hasil = binaUseCase(tahunRepo).invoke(masaSemasa)

        assertTrue(hasil is Resource.Error)
        assertEquals(listOf("t-2024"), tahunRepo.deletedIds)
    }

    private class FakeTahunRepo(
        private val senaraiDipadam: List<TahunTaksiran>,
        private val failDeleteIds: Set<String> = emptySet(),
    ) : TahunTaksiranRepository {
        val deletedIds = mutableListOf<String>()
        override fun getTahunList(): FlowResource<List<TahunTaksiran>> = flowOf(Resource.Success(emptyList()))
        override fun getTahunDipadamList(): FlowResource<List<TahunTaksiran>> = flowOf(Resource.Success(senaraiDipadam))
        override suspend fun getTahunById(id: String): Resource<TahunTaksiran?> = Resource.Success(null)
        override suspend fun dapatkanSenaraiTahunDipadam(): Resource<List<TahunTaksiran>> = Resource.Success(senaraiDipadam)
        override suspend fun createTahun(request: CreateTahunRequest): Resource<TahunTaksiran> =
            Resource.Error(DataError.Unknown)
        override suspend fun updateStatus(id: String, status: TahunStatus): Resource<TahunTaksiran> =
            Resource.Error(DataError.Unknown)
        override suspend fun softDeleteTahun(id: String): Resource<TahunTaksiran> =
            Resource.Error(DataError.Unknown)
        override suspend fun pulihkanTahun(id: String): Resource<TahunTaksiran> =
            Resource.Error(DataError.Unknown)
        override suspend fun deleteTahun(id: String): Resource<Unit> {
            return if (id in failDeleteIds) {
                Resource.Error(DataError.Network("delete failed"))
            } else {
                deletedIds.add(id)
                Resource.Success(Unit)
            }
        }
    }

    private object NoOpKategoriRepo : KategoriPelepasanRepository {
        override fun dapatkanSemua(): FlowResource<List<KategoriPelepasan>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkanMengikutTahun(tahunId: String): FlowResource<List<KategoriPelepasan>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkanSejarah(kod: String): FlowResource<List<KategoriPelepasan>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkan(id: String): FlowResource<KategoriPelepasan?> = flowOf(Resource.Success(null))
        override suspend fun tambah(kategori: KategoriPelepasan): Resource<Unit> = Resource.Success(Unit)
        override suspend fun tambahBanyak(senaraiKategori: List<KategoriPelepasan>): Resource<Unit> = Resource.Success(Unit)
        override suspend fun kemaskini(kategori: KategoriPelepasan): Resource<Unit> = Resource.Success(Unit)
        override suspend fun padam(id: String): Resource<Unit> = Resource.Success(Unit)
    }

    private object NoOpRebatRepo : KategoriRebatRepository {
        override fun getKategoriRebat(tahunId: String): FlowResource<List<KategoriRebat>> = flowOf(Resource.Success(emptyList()))
        override suspend fun getKategoriRebatById(id: String): Resource<KategoriRebat> = Resource.Error(DataError.NotFound)
        override suspend fun tambah(item: KategoriRebat): Resource<Unit> = Resource.Success(Unit)
        override suspend fun tambahBanyak(items: List<KategoriRebat>): Resource<Unit> = Resource.Success(Unit)
        override suspend fun kemaskini(item: KategoriRebat): Resource<Unit> = Resource.Success(Unit)
        override suspend fun padam(id: String): Resource<Unit> = Resource.Success(Unit)
        override fun dapatkanSejarah(nama: String): FlowResource<List<KategoriRebat>> = flowOf(Resource.Success(emptyList()))
    }

    private object NoOpResitRepo : ResitRepository {
        override fun dapatkanSemua(): FlowResource<List<Resit>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkanSemua(kategoriId: String): FlowResource<List<Resit>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkanSemuaRebat(rebatId: String): FlowResource<List<Resit>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkanBagiKategoriDanRebat(kategoriIds: List<String>, rebatIds: List<String>): FlowResource<List<Resit>> =
            flowOf(Resource.Success(emptyList()))
        override fun dapatkan(id: String): FlowResource<Resit?> = flowOf(Resource.Success(null))
        override suspend fun tambah(resit: Resit): Resource<Unit> = Resource.Success(Unit)
        override suspend fun kemaskini(resit: Resit): Resource<Unit> = Resource.Success(Unit)
        override suspend fun padam(id: String): Resource<Unit> = Resource.Success(Unit)
        override suspend fun muatNaikFail(tahun: Int, vendor: String, namaFail: String, bytes: ByteArray): Resource<String> =
            Resource.Error(DataError.Unknown)
        override fun muatTurunFail(path: String): FlowResource<ByteArray> = flowOf(Resource.Success(byteArrayOf()))
        override fun muatTurunFailDenganProgress(path: String): FlowResource<ByteArray> = flowOf(Resource.Success(byteArrayOf()))
        override suspend fun padamFail(url: String): Resource<Unit> = Resource.Success(Unit)
    }

    private object NoOpSlipRepo : SlipGajiRepository {
        override fun dapatkanSemua(): FlowResource<List<SlipGaji>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkanSemua(pekerjaanId: String): FlowResource<List<SlipGaji>> = flowOf(Resource.Success(emptyList()))
        override fun dapatkanBagiTahun(tahunId: String): FlowResource<List<SlipGaji>> = flowOf(Resource.Success(emptyList()))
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
        override suspend fun padamFail(url: String): Resource<Unit> = Resource.Success(Unit)
    }

    private object NoOpProfilRepo : ProfilPenggunaRepository {
        override fun dapatkanProfil(bagiTahunId: String?): Flow<ProfilPengguna> = flowOf(ProfilPengguna())
        override suspend fun simpanProfil(bagiTahunId: String?, profil: ProfilPengguna) = Unit
        override suspend fun padamProfil(bagiTahunId: String) = Unit
    }
}
