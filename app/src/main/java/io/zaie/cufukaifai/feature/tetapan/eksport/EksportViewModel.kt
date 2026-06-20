package io.zaie.cufukaifai.feature.tetapan.eksport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.TahunTaksiran
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import kotlinx.coroutines.flow.*
import org.koin.core.annotation.KoinViewModel

data class EksportUiState(
    val isLoading: Boolean = true,
    val tahunList: List<TahunTaksiran> = emptyList(),
    val tahunDipilih: TahunTaksiran? = null,
    val formatDipilih: EksportFormat = EksportFormat.PDF,
    val ralat: String? = null
)

@KoinViewModel
class EksportViewModel(
    private val tahunRepo: TahunTaksiranRepository
) : ViewModel() {

    val uiState: StateFlow<EksportUiState>
        field = MutableStateFlow(EksportUiState())

    init {
        dapatkanSenaraiTahun()
    }

    private fun dapatkanSenaraiTahun() {
        tahunRepo.getTahunList()
            .onEach { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        uiState.update { it.copy(isLoading = true) }
                    }

                    is Resource.Success -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                tahunList = resource.data,
                                tahunDipilih = it.tahunDipilih ?: resource.data.firstOrNull()
                            )
                        }
                    }

                    is Resource.Error -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                ralat = resource.error.asString()
                            )
                        }
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun setTahun(tahun: TahunTaksiran) {
        uiState.update { it.copy(tahunDipilih = tahun) }
    }

    fun setFormat(format: EksportFormat) {
        uiState.update { it.copy(formatDipilih = format) }
    }

    fun mulakanEksport() {
        val tahun = uiState.value.tahunDipilih ?: return
        val format = uiState.value.formatDipilih

        // TODO: Implementasi logic eksport (PDF/CSV/ZIP)
        // Ini biasanya akan panggil function dalam repository atau use case
    }
}
