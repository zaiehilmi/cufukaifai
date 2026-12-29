package com.zaie.cufukaifai.feature.tetapan.eksport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.pilihTahunLalai
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import com.zaie.cufukaifai.core.domain.usecase.eksport.HasilEksport
import com.zaie.cufukaifai.core.domain.usecase.eksport.JanaEksportAuditUseCase
import com.zaie.cufukaifai.core.domain.usecase.eksport.JenisEksport
import com.zaie.cufukaifai.core.domain.usecase.eksport.LabelEksport
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class EksportUiState(
    val isLoading: Boolean = true,
    val isExporting: Boolean = false,
    val tahunList: List<TahunTaksiran> = emptyList(),
    val tahunDipilih: TahunTaksiran? = null,
    val formatDipilih: EksportFormat = EksportFormat.PDF,
    val hasilEksport: HasilEksport? = null,
    val ralat: UiText? = null,
)

@KoinViewModel
class EksportViewModel(
    private val tahunRepo: TahunTaksiranRepository,
    private val janaEksportAuditUseCase: JanaEksportAuditUseCase,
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
                                tahunDipilih = it.tahunDipilih ?: resource.data.pilihTahunLalai()
                            )
                        }
                    }

                    is Resource.Error -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                ralat = resource.error.toUiText()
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

    fun mulakanEksport(label: LabelEksport = LabelEksport()) {
        val state = uiState.value
        val tahun = state.tahunDipilih ?: return
        if (state.isExporting) return

        val jenis = when (state.formatDipilih) {
            EksportFormat.PDF -> JenisEksport.PDF
            EksportFormat.CSV -> JenisEksport.CSV
            EksportFormat.ZIP -> JenisEksport.ZIP
        }

        viewModelScope.launch {
            uiState.update { it.copy(isExporting = true, ralat = null, hasilEksport = null) }
            when (val res = janaEksportAuditUseCase(bagiTahun = tahun, format = jenis, label = label)) {
                is Resource.Success -> {
                    uiState.update {
                        it.copy(
                            isExporting = false,
                            hasilEksport = res.data,
                        )
                    }
                }

                is Resource.Error -> {
                    uiState.update {
                        it.copy(
                            isExporting = false,
                            ralat = res.error.toUiText(),
                        )
                    }
                }

                is Resource.Loading -> Unit
            }
        }
    }

    fun selesaiKongsi() {
        uiState.update { it.copy(hasilEksport = null) }
    }

    fun clearRalat() {
        uiState.update { it.copy(ralat = null) }
    }
}
