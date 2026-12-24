package com.zaie.cufukaifai.core.domain.usecase.rebat

import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.KategoriRebatRepository
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Factory

data class ButiranRebat(
    val rebat: KategoriRebat,
    val resitList: List<Resit>,
    val jumlahDiguna: Double
)

@Factory
class DapatkanButiranRebatUseCase(
    private val rebatRepo: KategoriRebatRepository,
    private val resitRepo: ResitRepository
) {
    operator fun invoke(rebatId: String): FlowResource<ButiranRebat> {
        return combine(
            flow { emit(rebatRepo.getKategoriRebatById(rebatId)) },
            resitRepo.dapatkanSemuaRebat(rebatId)
        ) { rebatRes, resitRes ->
            when {
                rebatRes is Resource.Loading || resitRes is Resource.Loading -> Resource.Loading()
                rebatRes is Resource.Success && resitRes is Resource.Success -> {
                    val rebat = rebatRes.data
                    val resitList = resitRes.data
                    val total = resitList.sumOf { it.amaun }

                    Resource.Success(
                        ButiranRebat(
                            rebat = rebat,
                            resitList = resitList,
                            jumlahDiguna = total
                        )
                    )
                }

                rebatRes is Resource.Error -> Resource.Error(rebatRes.error)
                resitRes is Resource.Error -> Resource.Error(resitRes.error)
                else -> Resource.Error(
                    com.zaie.cufukaifai.core.domain.model.utils.DataError.Network(
                        "Ralat tidak diketahui"
                    )
                )
            }
        }
    }
}
