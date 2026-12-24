package com.zaie.cufukaifai.core.domain.usecase.slipgaji

import com.zaie.cufukaifai.core.domain.model.Pekerjaan
import com.zaie.cufukaifai.core.domain.model.SlipGaji
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.PekerjaanRepository
import com.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.combine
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
        return combine(
            pekerjaanRepo.dapatkanSemua(tahunId),
            slipRepo.dapatkanBagiTahun(tahunId)
        ) { pekRes, slipRes ->
            when {
                pekRes is Resource.Loading || slipRes is Resource.Loading -> Resource.Loading()
                pekRes is Resource.Error -> Resource.Error(pekRes.error)
                slipRes is Resource.Error -> Resource.Error(slipRes.error)
                pekRes is Resource.Success && slipRes is Resource.Success -> {
                    Resource.Success(
                        SenaraiSlipData(
                            senaraiPekerjaan = pekRes.data,
                            senaraiSlip = slipRes.data.sortedByDescending { it.bulan }
                        )
                    )
                }

                else -> Resource.Error(
                    com.zaie.cufukaifai.core.domain.model.utils.DataError.Network(
                        "Ralat tidak diketahui"
                    )
                )
            }
        }
    }
}
