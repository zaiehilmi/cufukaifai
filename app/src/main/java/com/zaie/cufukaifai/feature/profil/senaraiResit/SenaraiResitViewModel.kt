package com.zaie.cufukaifai.feature.profil.senaraiResit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.flow.*
import org.koin.core.annotation.KoinViewModel

data class SenaraiResitUiState(
    val isLoading: Boolean = false,
    val senaraiResit: List<Resit> = emptyList(),
    val error: UiText? = null
)

@KoinViewModel
class SenaraiResitViewModel(
    private val resitRepository: ResitRepository
) : ViewModel() {

    var scrollIndex = 0
    var scrollOffset = 0

    val uiState: StateFlow<SenaraiResitUiState>
        field = MutableStateFlow(SenaraiResitUiState())

    init {
        loadResit()
    }

    private fun loadResit() {
        resitRepository.dapatkanSemua()
            .onEach { resource ->
                when (resource) {
                    is Resource.Loading -> uiState.update { it.copy(isLoading = true) }
                    is Resource.Success -> uiState.update {
                        it.copy(
                            isLoading = false,
                            senaraiResit = resource.data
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
}
