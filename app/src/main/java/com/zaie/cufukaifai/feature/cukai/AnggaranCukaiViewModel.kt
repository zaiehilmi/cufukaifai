package com.zaie.cufukaifai.feature.cukai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.domain.model.AnggaranCukai
import com.zaie.cufukaifai.core.domain.model.ModPengiraanCukai
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.usecase.cukai.KiraAnggaranCukaiUseCase
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class AnggaranCukaiUiState(
    val isLoading: Boolean = true,
    val tahun: Int = 0,
    val anggaran: AnggaranCukai? = null,
    val modDipilih: ModPengiraanCukai? = null,
    val isBanjaranExpanded: Boolean = false,
    val error: UiText? = null,
)

@KoinViewModel
class AnggaranCukaiViewModel(
    private val kiraAnggaranCukaiUseCase: KiraAnggaranCukaiUseCase,
) : ViewModel() {

    val uiState: StateFlow<AnggaranCukaiUiState>
        field = MutableStateFlow(AnggaranCukaiUiState())

    private val modFlow = MutableStateFlow<ModPengiraanCukai?>(null)
    private var muatDataJob: Job? = null
    private var tahunIdSemasa: String? = null
    private var tahunSemasa: Int? = null

    fun muatData(tahunId: String, tahun: Int) {
        if (tahunIdSemasa == tahunId && tahunSemasa == tahun && muatDataJob?.isActive == true) {
            return
        }
        tahunIdSemasa = tahunId
        tahunSemasa = tahun
        uiState.update { it.copy(tahun = tahun, isLoading = true, error = null) }

        muatDataJob?.cancel()
        muatDataJob = viewModelScope.launch {
            kiraAnggaranCukaiUseCase(
                tahunId = tahunId,
                tahun = tahun,
                modFlow = modFlow,
            ).collect { res ->
                    when (res) {
                        is Resource.Loading -> {
                            uiState.update {
                                it.copy(isLoading = true, error = null)
                            }
                        }

                        is Resource.Success -> {
                            uiState.update {
                                it.copy(
                                    isLoading = false,
                                    anggaran = res.data,
                                    error = null,
                                )
                            }
                        }

                        is Resource.Error -> {
                            uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = res.error.toUiText(),
                                )
                            }
                        }
                    }
                }
        }
    }

    fun pilihMod(mod: ModPengiraanCukai) {
        modFlow.value = mod
        uiState.update { it.copy(modDipilih = mod) }
    }

    fun toggleBanjaran() {
        uiState.update { it.copy(isBanjaranExpanded = !it.isBanjaranExpanded) }
    }
}
