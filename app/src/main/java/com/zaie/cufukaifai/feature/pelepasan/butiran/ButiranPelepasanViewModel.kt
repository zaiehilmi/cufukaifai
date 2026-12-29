package com.zaie.cufukaifai.feature.pelepasan.butiran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.belumBermula
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.DapatkanButiranPelepasanUseCase
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class ButiranPelepasanUiState(
    val isLoading: Boolean = true,
    val kategori: KategoriPelepasan? = null,
    val tahunTaksiran: TahunTaksiran? = null,
    val resitList: List<Resit> = emptyList(),
    val jumlahDiguna: Double = 0.0,
    val baki: Double = 0.0,
    val peratusan: Float = 0f,
    val error: UiText? = null,
) {
    val tahunBelumBermula: Boolean
        get() = tahunTaksiran?.belumBermula() == true
}

@KoinViewModel
class ButiranPelepasanViewModel(
    private val dapatkanButiranPelepasanUseCase: DapatkanButiranPelepasanUseCase
) : ViewModel() {

    var scrollIndex = 0
    var scrollOffset = 0

    val uiState: StateFlow<ButiranPelepasanUiState>
        field = MutableStateFlow(ButiranPelepasanUiState())

    fun loadData(kategoriId: String) {
        viewModelScope.launch {
            dapatkanButiranPelepasanUseCase(kategoriId).collectLatest { res ->
                when (res) {
                    is Resource.Success -> {
                        val data = res.data
                        uiState.update {
                            it.copy(
                                kategori = data.kategori,
                                tahunTaksiran = data.tahunTaksiran,
                                resitList = data.resitList,
                                jumlahDiguna = data.jumlahDiguna,
                                baki = data.baki,
                                peratusan = data.peratusan,
                                isLoading = false
                            )
                        }
                    }

                    is Resource.Error -> {
                        uiState.update {
                            it.copy(
                                error = res.error.toUiText(),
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
    }
}
