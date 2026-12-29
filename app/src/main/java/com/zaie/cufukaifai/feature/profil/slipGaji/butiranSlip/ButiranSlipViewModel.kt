package com.zaie.cufukaifai.feature.profil.slipGaji.butiranSlip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.domain.model.SlipGaji
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import com.zaie.cufukaifai.core.domain.usecase.slipgaji.PadamSlipGajiUseCase
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class ButiranSlipUiState(
    val isLoading: Boolean = false,
    val slip: SlipGaji? = null,
    val error: UiText? = null,
    val isDeleted: Boolean = false
)

@KoinViewModel
class ButiranSlipViewModel(
    private val slipGajiRepository: SlipGajiRepository,
    private val padamSlipGajiUseCase: PadamSlipGajiUseCase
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
                            error = resource.error.toUiText()
                        )
                    }
                }
            }.launchIn(viewModelScope)
    }

    fun padamSlip() {
        val slip = uiState.value.slip ?: return
        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true) }
            when (val result = padamSlipGajiUseCase(slip.id, slip.dokumenUrl)) {
                is Resource.Success -> {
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
                        error = result.error.toUiText()
                    )
                }

                else -> {}
            }
        }
    }
}
