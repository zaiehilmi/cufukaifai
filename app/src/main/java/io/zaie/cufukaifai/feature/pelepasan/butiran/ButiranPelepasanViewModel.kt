package io.zaie.cufukaifai.feature.pelepasan.butiran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import io.zaie.cufukaifai.core.domain.model.Resit
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class ButiranPelepasanUiState(
    val isLoading: Boolean = true,
    val kategori: KategoriPelepasan? = null,
    val resitList: List<Resit> = emptyList(),
    val error: String? = null,
) {
    val baki: Double
        get() {
            if (kategori?.isAutoClaim == true) return 0.0
            return ((kategori?.hadMaksimum ?: 0.0) - jumlahDiguna).coerceAtLeast(0.0)
        }

    val jumlahDiguna: Double
        get() {
            if (kategori?.isAutoClaim == true) return kategori.hadMaksimum
            return resitList.sumOf { it.amaun }
        }

    val peratusan: Float
        get() {
            if (kategori?.isAutoClaim == true) return 1f
            val had = kategori?.hadMaksimum ?: 0.0
            return if (had > 0) (jumlahDiguna / had).toFloat().coerceIn(0f, 1f) else 0f
        }
}

@KoinViewModel
class ButiranPelepasanViewModel(
    private val kategoriRepo: KategoriPelepasanRepository,
    private val resitRepo: ResitRepository
) : ViewModel() {

    val uiState: StateFlow<ButiranPelepasanUiState>
        field = MutableStateFlow(ButiranPelepasanUiState())

    fun loadData(kategoriId: String) {
        viewModelScope.launch {
            // 1. Load Kategori
            launch {
                kategoriRepo.dapatkan(kategoriId).collectLatest { res ->
                    when (res) {
                        is Resource.Success -> {
                            uiState.update { it.copy(kategori = res.data, isLoading = false) }
                        }

                        is Resource.Error -> {
                            uiState.update {
                                it.copy(
                                    error = res.error.asString(),
                                    isLoading = false
                                )
                            }
                        }

                        is Resource.Loading -> {
                            uiState.update { it.copy(isLoading = true) }
                        }
                    }
                }
            }

            // 2. Load Resit list
            launch {
                resitRepo.dapatkanSemua(kategoriId).collectLatest { res ->
                    if (res is Resource.Success) {
                        uiState.update { it.copy(resitList = res.data) }
                    }
                }
            }
        }
    }
}
