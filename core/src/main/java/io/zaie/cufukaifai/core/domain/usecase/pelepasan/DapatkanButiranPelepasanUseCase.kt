package io.zaie.cufukaifai.core.domain.usecase.pelepasan

import io.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import io.zaie.cufukaifai.core.domain.model.Resit
import io.zaie.cufukaifai.core.domain.model.utils.DataError
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import kotlinx.coroutines.flow.combine
import org.koin.core.annotation.Factory

data class ButiranPelepasan(
    val kategori: KategoriPelepasan,
    val resitList: List<Resit>,
    val jumlahDiguna: Double,
    val baki: Double,
    val peratusan: Float
)

@Factory
class DapatkanButiranPelepasanUseCase(
    private val kategoriRepo: KategoriPelepasanRepository,
    private val resitRepo: ResitRepository
) {
    operator fun invoke(kategoriId: String): FlowResource<ButiranPelepasan> {
        return combine(
            kategoriRepo.dapatkan(kategoriId),
            resitRepo.dapatkanSemua(kategoriId)
        ) { katRes, resitRes ->
            when {
                katRes is Resource.Loading || resitRes is Resource.Loading -> Resource.Loading()
                katRes is Resource.Success && resitRes is Resource.Success -> {
                    val kategori = katRes.data
                        ?: return@combine Resource.Error(DataError.NotFound)
                    val resitList = resitRes.data

                    val jumlahDiguna =
                        if (kategori.isAutoClaim) kategori.hadMaksimum else resitList.sumOf { it.amaun }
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
}
