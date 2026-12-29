package com.zaie.cufukaifai.feature.profil.butiranResit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import com.zaie.cufukaifai.core.domain.usecase.resit.PadamResitUseCase
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class ButiranResitUiState(
    val isLoading: Boolean = false,
    val resit: Resit? = null,
    val error: UiText? = null,
    val isDeleted: Boolean = false
)

@KoinViewModel
class ButiranResitViewModel(
    private val resitRepository: ResitRepository,
    private val padamResitUseCase: PadamResitUseCase
) : ViewModel() {

    val uiState: StateFlow<ButiranResitUiState>
        field = MutableStateFlow(ButiranResitUiState())

    fun loadResit(id: String) {
        resitRepository.dapatkan(id)
            .onEach { resource ->
                when (resource) {
                    is Resource.Loading -> uiState.update { it.copy(isLoading = true) }
                    is Resource.Success -> uiState.update {
                        it.copy(
                            isLoading = false,
                            resit = resource.data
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

    fun padamResit() {
        val resit = uiState.value.resit ?: return
        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true) }
            when (val result = padamResitUseCase(resit.id, resit.gambarUrl)) {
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
