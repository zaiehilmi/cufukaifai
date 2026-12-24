package com.zaie.cufukaifai.core.domain.usecase.resit

import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import org.koin.core.annotation.Factory

@Factory
class PadamResitUseCase(
    private val resitRepository: ResitRepository
) {
    suspend operator fun invoke(id: String, gambarUrl: String?): Resource<Unit> {
        return when (val result = resitRepository.padam(id)) {
            is Resource.Success -> {
                gambarUrl?.let { resitRepository.padamFail(it) }
                Resource.Success(Unit)
            }

            is Resource.Error -> Resource.Error(result.error)
            else -> Resource.Error(com.zaie.cufukaifai.core.domain.model.utils.DataError.Network("Ralat tidak diketahui"))
        }
    }
}
