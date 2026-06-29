package io.zaie.cufukaifai.core.domain.usecase.pelepasan

import io.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import io.zaie.cufukaifai.core.domain.model.Resit
import io.zaie.cufukaifai.core.domain.model.SlipGaji
import io.zaie.cufukaifai.core.domain.model.jumlahTerkumpul
import io.zaie.cufukaifai.core.domain.model.utils.DataError
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import io.zaie.cufukaifai.core.domain.repository.PekerjaanRepository
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import io.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import org.koin.core.annotation.Factory

data class ButiranPelepasan(
    val kategori: KategoriPelepasan,
    val resitList: List<Resit>,
    val jumlahDiguna: Double,
    val baki: Double,
    val peratusan: Float
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@Factory
class DapatkanButiranPelepasanUseCase(
    private val kategoriRepo: KategoriPelepasanRepository,
    private val resitRepo: ResitRepository,
    private val pekerjaanRepo: PekerjaanRepository,
    private val slipRepo: SlipGajiRepository
) {
    operator fun invoke(kategoriId: String): FlowResource<ButiranPelepasan> {
        return combine(
            kategoriRepo.dapatkan(kategoriId),
            resitRepo.dapatkanSemua(kategoriId)
        ) { katRes, resitRes ->
            katRes to resitRes
        }.flatMapLatest { (katRes, resitRes) ->
            if (katRes is Resource.Success && katRes.data != null) {
                val kategori = katRes.data
                val tahunId = kategori.tahunId

                pekerjaanRepo.dapatkanSemua(tahunId).flatMapLatest { pekerjaanRes ->
                    if (pekerjaanRes is Resource.Success) {
                        val pekerjaanIds = pekerjaanRes.data.map { it.id }
                        combine(
                            pekerjaanIds.map { slipRepo.dapatkanSemua(it) }
                        ) { slipResources ->
                            val allSlips = slipResources
                                .filterIsInstance<Resource.Success<List<SlipGaji>>>()
                                .flatMap { it.data }

                            calculateButiran(katRes, resitRes, allSlips)
                        }
                    } else {
                        flowOf(calculateButiran(katRes, resitRes, emptyList()))
                    }
                }
            } else {
                flowOf(calculateButiran(katRes, resitRes, emptyList()))
            }
        }
    }

    private fun calculateButiran(
        katRes: Resource<KategoriPelepasan?>,
        resitRes: Resource<List<Resit>>,
        allSlips: List<SlipGaji>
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

                val jumlahDiguna =
                    if (kategori.isAutoClaim && kategori.kod.uppercase() != "SOCSO") {
                        jumlahAuto
                    } else {
                        (jumlahResit + jumlahAuto)
                    }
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
                        peratusan = peratusan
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
