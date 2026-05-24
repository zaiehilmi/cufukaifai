package io.zaie.cufukaifai.feature.tetapan.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import io.zaie.cufukaifai.core.domain.model.TahunTaksiran
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import io.zaie.cufukaifai.core.model.CreateTahunRequest
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UrusTahunUiState(
    val isLoading: Boolean = false,
    val tahunList: List<TahunTaksiran> = emptyList(),
    val error: String? = null,
    // Form state untuk tambah tahun baru
    val formTahun: String = "",
    val formTarikhMula: String = "",
    val formTarikhAkhir: String = "",
    val formTarikhExpire: String = "",
    val isSubmitting: Boolean = false,
) {
    val isFormValid: Boolean
        get() = formTahun.isNotBlank() &&
                formTarikhMula.isNotBlank() &&
                formTarikhAkhir.isNotBlank() &&
                formTarikhExpire.isNotBlank() &&
                formTahun.toIntOrNull() != null
}

@HiltViewModel
class UrusTahunViewModel @Inject constructor(
    private val repository: TahunTaksiranRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UrusTahunUiState())
    val uiState: StateFlow<UrusTahunUiState> = _uiState.asStateFlow()

    init {
        loadTahunList()
    }

    fun loadTahunList() {
        viewModelScope.launch {
            repository.getTahunList()
                .onStart {
                    _uiState.update { it.copy(isLoading = true, error = null) }
                }
                .catch { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message ?: "Ralat tidak diketahui")
                    }
                }
                .collect { resource ->
                    resource.fold(
                        onSuccess = { list ->
                            _uiState.update { it.copy(isLoading = false, tahunList = list) }
                        },
                        onError = { error ->
                            _uiState.update { it.copy(isLoading = false, error = error.toString()) }
                        }
                    )
                }
        }
    }

    // ── Form inputs ──
    fun setFormTahun(value: String) =
        _uiState.update { it.copy(formTahun = value.filter { c -> c.isDigit() }) }

    fun setFormTarikhMula(value: String) =
        _uiState.update { it.copy(formTarikhMula = value) }

    fun setFormTarikhAkhir(value: String) =
        _uiState.update { it.copy(formTarikhAkhir = value) }

    fun setFormTarikhExpire(value: String) =
        _uiState.update { it.copy(formTarikhExpire = value) }

    fun resetForm() {
        _uiState.update {
            it.copy(
                formTahun = "",
                formTarikhMula = "",
                formTarikhAkhir = "",
                formTarikhExpire = "",
            )
        }
    }

    // ── Actions ──
    fun tambahTahun(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (!state.isFormValid) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }

            val result = repository.createTahun(
                CreateTahunRequest(
                    tahun = state.formTahun.toInt(),
                    tarikhMula = state.formTarikhMula,
                    tarikhAkhir = state.formTarikhAkhir,
                    tarikhExpire = state.formTarikhExpire,
                )
            )

            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    resetForm()
                    loadTahunList()
                    onSuccess()
                },
                onError = { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            error = error.toString(),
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
            _uiState.update { it.copy(error = null) }
            val result = repository.updateStatus(id, status)
            result.fold(
                onSuccess = { loadTahunList() },
                onError = { error ->
                    _uiState.update {
                        it.copy(error = error.toString())
                    }
                }
            )
        }
    }

    fun deleteTahun(id: String) {
        viewModelScope.launch {
            val result = repository.deleteTahun(id)
            result.fold(
                onSuccess = { loadTahunList() },
                onError = { error ->
                    _uiState.update {
                        it.copy(error = error.toString())
                    }
                }
            )
        }
    }

    fun dismissError() =
        _uiState.update { it.copy(error = null) }
}
