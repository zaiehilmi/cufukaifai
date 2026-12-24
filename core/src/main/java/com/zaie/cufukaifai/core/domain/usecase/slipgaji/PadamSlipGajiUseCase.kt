package com.zaie.cufukaifai.core.domain.usecase.slipgaji

import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import org.koin.core.annotation.Factory

@Factory
class PadamSlipGajiUseCase(
    private val slipGajiRepository: SlipGajiRepository
) {
    suspend operator fun invoke(id: String, dokumenUrl: String?): Resource<Unit> {
        return when (val result = slipGajiRepository.padam(id)) {
            is Resource.Success -> {
                dokumenUrl?.let { slipGajiRepository.padamFail(it) }
                Resource.Success(Unit)
            }

            is Resource.Error -> Resource.Error(result.error)
            else -> Resource.Error(com.zaie.cufukaifai.core.domain.model.utils.DataError.Network("Ralat tidak diketahui"))
        }
    }
}
