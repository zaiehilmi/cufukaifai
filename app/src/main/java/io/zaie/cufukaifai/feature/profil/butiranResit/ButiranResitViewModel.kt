package io.zaie.cufukaifai.feature.profil.butiranResit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.Resit
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class ButiranResitUiState(
    val isLoading: Boolean = false,
    val resit: Resit? = null,
    val error: String? = null,
    val isDeleted: Boolean = false
)

@KoinViewModel
class ButiranResitViewModel(
    private val resitRepository: ResitRepository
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
                            error = resource.error.asString()
                        )
                    }
                }
            }.launchIn(viewModelScope)
    }

    fun padamResit() {
        val resit = uiState.value.resit ?: return
        val id = resit.id
        val url = resit.gambarUrl
        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true) }
            when (val result = resitRepository.padam(id)) {
                is Resource.Success -> {
                    url?.let { resitRepository.padamFail(it) }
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
