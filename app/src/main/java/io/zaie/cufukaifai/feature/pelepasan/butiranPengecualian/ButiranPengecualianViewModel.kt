package io.zaie.cufukaifai.feature.pelepasan.butiranPengecualian

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.KategoriPengecualian
import io.zaie.cufukaifai.core.domain.model.Resit
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.KategoriPengecualianRepository
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class ButiranPengecualianUiState(
    val isLoading: Boolean = true,
    val pengecualian: KategoriPengecualian? = null,
    val resitList: List<Resit> = emptyList(),
    val jumlahDiguna: Double = 0.0,
    val error: String? = null
)

@KoinViewModel
class ButiranPengecualianViewModel(
    private val pengecualianRepo: KategoriPengecualianRepository,
    private val resitRepo: ResitRepository
) : ViewModel() {

    val uiState: StateFlow<ButiranPengecualianUiState>
        field = MutableStateFlow(ButiranPengecualianUiState())

    fun loadData(id: String) {
        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true) }

            combine(
                flow { emit(pengecualianRepo.getKategoriPengecualianById(id)) },
                resitRepo.dapatkanSemuaPengecualian(id)
            ) { pengecualianRes, resitRes ->
                Pair(pengecualianRes, resitRes)
            }.collect { (pengecualianRes, resitRes) ->
                when {
                    pengecualianRes is Resource.Success && resitRes is Resource.Success -> {
                        val total = resitRes.data.sumOf { it.amaun }
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                pengecualian = pengecualianRes.data,
                                resitList = resitRes.data,
                                jumlahDiguna = total
                            )
                        }
                    }

                    pengecualianRes is Resource.Error -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                error = pengecualianRes.error.asString()
                            )
                        }
                    }

                    resitRes is Resource.Error -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                error = resitRes.error.asString()
                            )
                        }
                    }
                }
            }
        }
    }
}
