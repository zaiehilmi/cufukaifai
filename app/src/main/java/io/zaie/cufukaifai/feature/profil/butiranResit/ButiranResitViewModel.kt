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

    private val _uiState = MutableStateFlow(ButiranResitUiState())
    val uiState = _uiState.asStateFlow()

    fun loadResit(id: String) {
        resitRepository.dapatkan(id)
            .onEach { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update { it.copy(isLoading = true) }
                    is Resource.Success -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            resit = resource.data
                        )
                    }

                    is Resource.Error -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = resource.error.asString()
                        )
                    }
                }
            }.launchIn(viewModelScope)
    }

    fun padamResit() {
        val id = uiState.value.resit?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = resitRepository.padam(id)) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isDeleted = true
                    )
                }

                is Resource.Error -> _uiState.update {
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
