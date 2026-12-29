package com.zaie.cufukaifai.feature.pelepasan.butiranRebat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.belumBermula
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.usecase.rebat.DapatkanButiranRebatUseCase
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class ButiranRebatUiState(
    val isLoading: Boolean = true,
    val rebat: KategoriRebat? = null,
    val tahunTaksiran: TahunTaksiran? = null,
    val resitList: List<Resit> = emptyList(),
    val jumlahDiguna: Double = 0.0,
    val error: UiText? = null
) {
    val tahunBelumBermula: Boolean
        get() = tahunTaksiran?.belumBermula() == true
}

@KoinViewModel
class ButiranRebatViewModel(
    private val dapatkanButiranRebatUseCase: DapatkanButiranRebatUseCase
) : ViewModel() {

    val uiState: StateFlow<ButiranRebatUiState>
        field = MutableStateFlow(ButiranRebatUiState())

    fun loadData(id: String) {
        viewModelScope.launch {
            dapatkanButiranRebatUseCase(id).collect { res ->
                when (res) {
                    is Resource.Success -> {
                        val data = res.data
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                rebat = data.rebat,
                                tahunTaksiran = data.tahunTaksiran,
                                resitList = data.resitList,
                                jumlahDiguna = data.jumlahDiguna
                            )
                        }
                    }

                    is Resource.Error -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                error = res.error.toUiText()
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
