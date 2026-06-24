package io.zaie.cufukaifai.core.domain.usecase.slipgaji

import io.zaie.cufukaifai.core.domain.model.Pekerjaan
import io.zaie.cufukaifai.core.domain.model.SlipGaji
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.PekerjaanRepository
import io.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import org.koin.core.annotation.Factory

data class SenaraiSlipData(
    val senaraiPekerjaan: List<Pekerjaan>,
    val senaraiSlip: List<SlipGaji>
)

@Factory
class DapatkanSenaraiSlipUseCase(
    private val slipRepo: SlipGajiRepository,
    private val pekerjaanRepo: PekerjaanRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(tahunId: String): FlowResource<SenaraiSlipData> {
        return pekerjaanRepo.dapatkanSemua(tahunId).flatMapLatest { pekRes ->
            when (pekRes) {
                is Resource.Loading -> flowOf(Resource.Loading())
                is Resource.Error -> flowOf(Resource.Error(pekRes.error))
                is Resource.Success -> {
                    val senaraiPekerjaan = pekRes.data
                    if (senaraiPekerjaan.isEmpty()) {
                        flowOf(Resource.Success(SenaraiSlipData(emptyList(), emptyList())))
                    } else {
                        val slipFlows = senaraiPekerjaan.map { p -> slipRepo.dapatkanSemua(p.id) }
                        combine(slipFlows) { results ->
                            val allSlips = mutableListOf<SlipGaji>()
                            var isAnyLoading = false
                            var firstError: io.zaie.cufukaifai.core.domain.model.utils.DataError? =
                                null

                            results.forEach { res ->
                                when (res) {
                                    is Resource.Success -> allSlips.addAll(res.data)
                                    is Resource.Loading -> isAnyLoading = true
                                    is Resource.Error -> firstError = firstError ?: res.error
                                }
                            }

                            when {
                                isAnyLoading -> Resource.Loading()
                                firstError != null -> Resource.Error(firstError!!)
                                else -> Resource.Success(
                                    SenaraiSlipData(
                                        senaraiPekerjaan = senaraiPekerjaan,
                                        senaraiSlip = allSlips.sortedByDescending { it.bulan }
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
