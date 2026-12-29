package com.zaie.cufukaifai.core.domain.usecase.pelepasan

import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.SlipGaji
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.jumlahTerkumpul
import com.zaie.cufukaifai.core.domain.model.utils.DataError
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import com.zaie.cufukaifai.core.domain.repository.ProfilPenggunaRepository
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import com.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Factory

data class ButiranPelepasan(
    val kategori: KategoriPelepasan,
    val resitList: List<Resit>,
    val jumlahDiguna: Double,
    val baki: Double,
    val peratusan: Float,
    val tahunTaksiran: TahunTaksiran? = null,
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@Factory
class DapatkanButiranPelepasanUseCase(
    private val kategoriRepo: KategoriPelepasanRepository,
    private val resitRepo: ResitRepository,
    private val slipRepo: SlipGajiRepository,
    private val profilRepo: ProfilPenggunaRepository,
    private val tahunRepo: TahunTaksiranRepository,
) {
    operator fun invoke(kategoriId: String): FlowResource<ButiranPelepasan> {
        if (PelepasanDinamikFactory.isDinamikId(kategoriId)) {
            val tahunId = PelepasanDinamikFactory.ekstrakTahunId(kategoriId)
                ?: return flowOf(Resource.Error(DataError.NotFound))
            return flow {
                val tahunObj = (tahunRepo.getTahunById(tahunId) as? Resource.Success)?.data
                emitAll(
                    profilRepo.dapatkanProfil(bagiTahunId = tahunId).map { profil ->
                        val kategori = PelepasanDinamikFactory.dapatkanKategori(
                            kategoriId = kategoriId,
                            profil = profil,
                            tahun = tahunObj?.tahun,
                        ) ?: return@map Resource.Error(DataError.NotFound)
                        calculateButiran(
                            katRes = Resource.Success(kategori),
                            resitRes = Resource.Success(emptyList()),
                            allSlips = emptyList(),
                            tahunTaksiran = tahunObj,
                        )
                    }
                )
            }
        }

        return kategoriRepo.dapatkan(kategoriId).flatMapLatest { katRes ->
            if (katRes is Resource.Success && katRes.data != null) {
                val kategori = katRes.data
                val tahunId = kategori.tahunId

                combine(
                    resitRepo.dapatkanSemua(kategoriId),
                    slipRepo.dapatkanBagiTahun(tahunId),
                    flow { emit((tahunRepo.getTahunById(tahunId) as? Resource.Success)?.data) },
                ) { resitRes, slipRes, tahunObj ->
                    val allSlips = if (slipRes is Resource.Success) slipRes.data else emptyList()
                    calculateButiran(katRes, resitRes, allSlips, tahunObj)
                }
            } else if (katRes is Resource.Loading) {
                flowOf(Resource.Loading())
            } else {
                flowOf(calculateButiran(katRes, Resource.Success(emptyList()), emptyList()))
            }
        }
    }

    private fun calculateButiran(
        katRes: Resource<KategoriPelepasan?>,
        resitRes: Resource<List<Resit>>,
        allSlips: List<SlipGaji>,
        tahunTaksiran: TahunTaksiran? = null,
    ): Resource<ButiranPelepasan> {
        return when {
            katRes is Resource.Loading || resitRes is Resource.Loading -> Resource.Loading()
            katRes is Resource.Success && resitRes is Resource.Success -> {
                val kategori = katRes.data
                    ?: return Resource.Error(DataError.NotFound)
                val resitList = resitRes.data

                val jumlahResit = resitList.sumOf { it.amaun }
                val jumlahAuto = if (kategori.isAutoClaim) {
                    if (kategori.kod.uppercase() == "SOCSO") {
                        allSlips.jumlahTerkumpul("SOCSO")
                    } else {
                        kategori.hadMaksimum
                    }
                } else 0.0

                val jumlahDiguna = (
                    if (kategori.isAutoClaim && kategori.kod.uppercase() != "SOCSO") {
                        jumlahAuto
                    } else {
                        jumlahResit + jumlahAuto
                    }
                    ).coerceAtMost(kategori.hadMaksimum)
                val baki = (kategori.hadMaksimum - jumlahDiguna).coerceAtLeast(0.0)
                val peratusan =
                    if (kategori.hadMaksimum > 0) (jumlahDiguna / kategori.hadMaksimum).toFloat()
                        .coerceIn(0f, 1f) else 0f

                Resource.Success(
                    ButiranPelepasan(
                        kategori = kategori,
                        resitList = resitList,
                        jumlahDiguna = jumlahDiguna,
                        baki = baki,
                        peratusan = peratusan,
                        tahunTaksiran = tahunTaksiran,
                    )
                )
            }

            katRes is Resource.Error -> Resource.Error(katRes.error)
            resitRes is Resource.Error -> Resource.Error(resitRes.error)
            else -> Resource.Error(
                DataError.Network("Ralat tidak diketahui")
            )
        }
    }
}
