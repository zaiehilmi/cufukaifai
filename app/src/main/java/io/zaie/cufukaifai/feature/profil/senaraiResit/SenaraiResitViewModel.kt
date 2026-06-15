package io.zaie.cufukaifai.feature.profil.senaraiResit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.Resit
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import kotlinx.coroutines.flow.*
import org.koin.core.annotation.KoinViewModel

data class SenaraiResitUiState(
    val isLoading: Boolean = false,
    val senaraiResit: List<Resit> = emptyList(),
    val error: String? = null
)

@KoinViewModel
class SenaraiResitViewModel(
    private val resitRepository: ResitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SenaraiResitUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadResit()
    }

    private fun loadResit() {
        resitRepository.dapatkanSemua()
            .onEach { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update { it.copy(isLoading = true) }
                    is Resource.Success -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            senaraiResit = resource.data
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
}
