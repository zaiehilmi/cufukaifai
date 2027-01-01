package com.zaie.cufukaifai.feature.tetapan.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.data.session.AppSession
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import com.zaie.cufukaifai.core.domain.usecase.tahun.PadamKekalTahunUseCase
import com.zaie.cufukaifai.core.model.CreateTahunRequest
import com.zaie.cufukaifai.core.util.tarikhHariIni
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class UrusTahunUiState(
    val isLoading: Boolean = false,
    val tahunList: List<TahunTaksiran> = emptyList(),
    val tahunDipadamList: List<TahunTaksiran> = emptyList(),
    val isBaruDipadamExpanded: Boolean = false,
    val sedangProsesId: String? = null,
    val error: UiText? = null,
    val mesejMakluman: UiText? = null,
    val selectedYear: Int? = null,
    val availableYears: List<Int> = emptyList(),
    val formTahun: String = "",
    val formTarikhMula: String = "",
    val formTarikhAkhir: String = "",
    val formTarikhExpire: String = "",
    val formTarikhAkhirTuntutan: String? = null,
    val isSubmitting: Boolean = false,
) {
    val isFormValid: Boolean
        get() = selectedYear != null
}

@KoinViewModel
class UrusTahunViewModel(
    private val repository: TahunTaksiranRepository,
    private val padamKekalTahunUseCase: PadamKekalTahunUseCase,
    private val appSession: AppSession,
) : ViewModel() {

    val uiState: StateFlow<UrusTahunUiState>
        field = MutableStateFlow(UrusTahunUiState())

    init {
        loadTahunList()
        calculateAvailableYears()
    }

    private fun calculateAvailableYears() {
        val currentYear = tarikhHariIni().year
        val years = ((currentYear - 7)..(currentYear + 2)).toList().reversed()
        uiState.update { it.copy(availableYears = years) }
    }

    fun loadTahunList() {
        viewModelScope.launch {
            combine(
                repository.getTahunList(),
                repository.getTahunDipadamList(),
            ) { aktifRes, dipadamRes ->
                Pair(aktifRes, dipadamRes)
            }
                .onStart {
                    uiState.update { it.copy(isLoading = true, error = null) }
                }
                .catch { e ->
                    uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message?.takeIf { m -> m.isNotBlank() }?.let(UiText::Dynamic)
                                ?: UiText.of(R.string.error_unknown),
                        )
                    }
                }
                .collect { [aktifRes, dipadamRes] ->
                    val sedangLoading = aktifRes is Resource.Loading || dipadamRes is Resource.Loading
                    val ralat = (aktifRes as? Resource.Error)?.error
                        ?: (dipadamRes as? Resource.Error)?.error

                    uiState.update { state ->
                        state.copy(
                            isLoading = sedangLoading,
                            tahunList = (aktifRes as? Resource.Success)?.data ?: state.tahunList,
                            tahunDipadamList = (dipadamRes as? Resource.Success)?.data
                                ?: state.tahunDipadamList,
                            error = ralat?.toUiText() ?: state.error,
                        )
                    }
                }
        }
    }

    // ── Form inputs ──
    fun setFormTahun(year: Int) {
        val tarikhMula = "$year-01-01"
        val tarikhAkhir = "$year-12-31"
        val expireYear = year + 7
        val tarikhExpireFinal = "$expireYear-12-31"

        uiState.update {
            it.copy(
                selectedYear = year,
                formTahun = year.toString(),
                formTarikhMula = tarikhMula,
                formTarikhAkhir = tarikhAkhir,
                formTarikhExpire = tarikhExpireFinal
            )
        }
    }

    fun setFormTarikhMula(value: String) =
        uiState.update { it.copy(formTarikhMula = value) }

    fun setFormTarikhAkhir(value: String) =
        uiState.update { it.copy(formTarikhAkhir = value) }

    fun setFormTarikhExpire(value: String) =
        uiState.update { it.copy(formTarikhExpire = value) }

    fun setFormTarikhAkhirTuntutan(value: String?) =
        uiState.update { it.copy(formTarikhAkhirTuntutan = value) }

    fun resetForm() {
        uiState.update {
            it.copy(
                selectedYear = null,
                formTahun = "",
                formTarikhMula = "",
                formTarikhAkhir = "",
                formTarikhExpire = "",
                formTarikhAkhirTuntutan = null,
            )
        }
    }

    // ── Actions ──
    fun tambahTahun(onSuccess: (TahunTaksiran) -> Unit) {
        val state = uiState.value
        if (!state.isFormValid) return

        viewModelScope.launch {
            uiState.update { it.copy(isSubmitting = true, error = null) }

            val result = repository.createTahun(
                CreateTahunRequest(
                    tahun = state.formTahun.toInt(),
                    tarikhMula = state.formTarikhMula,
                    tarikhAkhir = state.formTarikhAkhir,
                    tarikhExpire = state.formTarikhExpire,
                    tarikhAkhirTuntutan = state.formTarikhAkhirTuntutan
                )
            )

            result.fold(
                onSuccess = { tahunBaru ->
                    uiState.update { it.copy(isSubmitting = false) }
                    resetForm()
                    onSuccess(tahunBaru)
                },
                onError = { error ->
                    uiState.update {
                        it.copy(
                            isSubmitting = false,
                            error = error.toUiText(),
                        )
                    }
                }
            )
        }
    }

    fun finalizeTahun(id: String) {
        updateStatus(id, TahunStatus.FINALIZED)
    }

    fun archiveTahun(id: String) {
        updateStatus(id, TahunStatus.ARCHIVED)
    }

    fun revertToDraft(id: String) {
        updateStatus(id, TahunStatus.DRAFT)
    }

    private fun updateStatus(id: String, status: TahunStatus) {
        viewModelScope.launch {
            uiState.update { it.copy(error = null) }
            val result = repository.updateStatus(id, status)
            result.fold(
                onSuccess = {},
                onError = { error ->
                    uiState.update {
                        it.copy(error = error.toUiText())
                    }
                }
            )
        }
    }

    fun softDeleteTahun(tahun: TahunTaksiran) {
        if (uiState.value.sedangProsesId != null) return
        viewModelScope.launch {
            uiState.update { it.copy(sedangProsesId = tahun.id, error = null) }
            val result = repository.softDeleteTahun(tahun.id)
            result.fold(
                onSuccess = {
                    if (appSession.tahunAktif.value?.id == tahun.id) {
                        appSession.setTahunAktif(null)
                    }
                    uiState.update {
                        it.copy(
                            sedangProsesId = null,
                            mesejMakluman = UiText.of(
                                R.string.admin_tahun_dipadam_sementara_msg,
                                tahun.tahun,
                            ),
                        )
                    }
                },
                onError = { error ->
                    uiState.update {
                        it.copy(
                            sedangProsesId = null,
                            error = error.toUiText(),
                        )
                    }
                },
            )
        }
    }

    fun pulihkanTahun(tahun: TahunTaksiran) {
        if (uiState.value.sedangProsesId != null) return
        viewModelScope.launch {
            uiState.update { it.copy(sedangProsesId = tahun.id, error = null) }
            val result = repository.pulihkanTahun(tahun.id)
            result.fold(
                onSuccess = {
                    uiState.update {
                        it.copy(
                            sedangProsesId = null,
                            mesejMakluman = UiText.of(
                                R.string.admin_tahun_dipulihkan_msg,
                                tahun.tahun,
                            ),
                        )
                    }
                },
                onError = { error ->
                    uiState.update {
                        it.copy(
                            sedangProsesId = null,
                            error = error.toUiText(),
                        )
                    }
                },
            )
        }
    }

    fun padamKekalTahun(tahun: TahunTaksiran) {
        if (uiState.value.sedangProsesId != null) return
        viewModelScope.launch {
            uiState.update { it.copy(sedangProsesId = tahun.id, error = null) }
            val result = padamKekalTahunUseCase(tahun.id)
            result.fold(
                onSuccess = {
                    uiState.update {
                        it.copy(
                            sedangProsesId = null,
                            mesejMakluman = UiText.of(
                                R.string.admin_tahun_dipadam_kekal_msg,
                                tahun.tahun,
                            ),
                        )
                    }
                },
                onError = { error ->
                    uiState.update {
                        it.copy(
                            sedangProsesId = null,
                            error = error.toUiText(),
                        )
                    }
                },
            )
        }
    }

    fun toggleBaruDipadam() =
        uiState.update { it.copy(isBaruDipadamExpanded = !it.isBaruDipadamExpanded) }

    fun dismissError() =
        uiState.update { it.copy(error = null) }

    fun dismissMakluman() =
        uiState.update { it.copy(mesejMakluman = null) }
}
