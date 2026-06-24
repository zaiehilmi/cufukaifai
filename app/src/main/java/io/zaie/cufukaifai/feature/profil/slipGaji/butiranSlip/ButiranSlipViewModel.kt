package io.zaie.cufukaifai.feature.profil.slipGaji.butiranSlip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.SlipGaji
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class ButiranSlipUiState(
    val isLoading: Boolean = false,
    val slip: SlipGaji? = null,
    val error: String? = null,
    val isDeleted: Boolean = false
)

@KoinViewModel
class ButiranSlipViewModel(
    private val slipGajiRepository: SlipGajiRepository
) : ViewModel() {

    val uiState: StateFlow<ButiranSlipUiState>
        field = MutableStateFlow(ButiranSlipUiState())

    fun loadSlip(id: String) {
        slipGajiRepository.dapatkan(id)
            .onEach { resource ->
                when (resource) {
                    is Resource.Loading -> uiState.update { it.copy(isLoading = true) }
                    is Resource.Success -> uiState.update {
                        it.copy(
                            isLoading = false,
                            slip = resource.data
                        )
                    }

                    is Resource.Error -> uiState.update {
                        it.copy(
                            isLoading = false,
                            error = resource.error.asString()
                        )
                    }
                }
            }.launchIn(viewModelScope)
    }

    fun padamSlip() {
        val slip = uiState.value.slip ?: return
        val id = slip.id
        val url = slip.dokumenUrl
        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true) }
            when (val result = slipGajiRepository.padam(id)) {
                is Resource.Success -> {
                    url?.let { slipGajiRepository.padamFail(it) }
                    uiState.update {
                        it.copy(
                            isLoading = false,
                            isDeleted = true
                        )
                    }
                }

                is Resource.Error -> uiState.update {
                    it.copy(
                        isLoading = false,
                        error = result.error.asString()
                    )
                }

                else -> {}
            }
        }
    }
}
