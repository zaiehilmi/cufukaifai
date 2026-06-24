package io.zaie.cufukaifai.feature.pelepasan.butiranRebat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.KategoriRebat
import io.zaie.cufukaifai.core.domain.model.Resit
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.KategoriRebatRepository
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class ButiranRebatUiState(
    val isLoading: Boolean = true,
    val rebat: KategoriRebat? = null,
    val resitList: List<Resit> = emptyList(),
    val jumlahDiguna: Double = 0.0,
    val error: String? = null
)

@KoinViewModel
class ButiranRebatViewModel(
    private val rebatRepo: KategoriRebatRepository,
    private val resitRepo: ResitRepository
) : ViewModel() {

    val uiState: StateFlow<ButiranRebatUiState>
        field = MutableStateFlow(ButiranRebatUiState())

    fun loadData(id: String) {
        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true) }

            combine(
                flow { emit(rebatRepo.getKategoriRebatById(id)) },
                resitRepo.dapatkanSemuaRebat(id)
            ) { rebatRes, resitRes ->
                Pair(rebatRes, resitRes)
            }.collect { (rebatRes, resitRes) ->
                when {
                    rebatRes is Resource.Success && resitRes is Resource.Success -> {
                        val total = resitRes.data.sumOf { it.amaun }
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                rebat = rebatRes.data,
                                resitList = resitRes.data,
                                jumlahDiguna = total
                            )
                        }
                    }

                    rebatRes is Resource.Error -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                error = rebatRes.error.asString()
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
