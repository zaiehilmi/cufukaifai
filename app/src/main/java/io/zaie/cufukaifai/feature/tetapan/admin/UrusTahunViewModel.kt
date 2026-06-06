package io.zaie.cufukaifai.feature.tetapan.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import io.zaie.cufukaifai.core.domain.model.TahunTaksiran
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import io.zaie.cufukaifai.core.model.CreateTahunRequest
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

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

@KoinViewModel
class UrusTahunViewModel(
    private val repository: TahunTaksiranRepository,
) : ViewModel() {

    val uiState: StateFlow<UrusTahunUiState>
        field = MutableStateFlow(UrusTahunUiState())

    init {
        loadTahunList()
    }

    fun loadTahunList() {
        viewModelScope.launch {
            repository.getTahunList()
                .onStart {
                    uiState.update { it.copy(isLoading = true, error = null) }
                }
                .catch { e ->
                    uiState.update {
                        it.copy(isLoading = false, error = e.message ?: "Ralat tidak diketahui")
                    }
                }
                .collect { resource ->
                    resource.fold(
                        onSuccess = { list ->
                            uiState.update { it.copy(isLoading = false, tahunList = list) }
                        },
                        onError = { error ->
                            uiState.update { it.copy(isLoading = false, error = error.toString()) }
                        }
                    )
                }
        }
    }

    // ── Form inputs ──
    fun setFormTahun(value: String) =
        uiState.update { it.copy(formTahun = value.filter { c -> c.isDigit() }) }

    fun setFormTarikhMula(value: String) =
        uiState.update { it.copy(formTarikhMula = value) }

    fun setFormTarikhAkhir(value: String) =
        uiState.update { it.copy(formTarikhAkhir = value) }

    fun setFormTarikhExpire(value: String) =
        uiState.update { it.copy(formTarikhExpire = value) }

    fun resetForm() {
        uiState.update {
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
                )
            )

            result.fold(
                onSuccess = {
                    uiState.update { it.copy(isSubmitting = false) }
                    resetForm()
                    loadTahunList()
                    onSuccess()
                },
                onError = { error ->
                    uiState.update {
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
            uiState.update { it.copy(error = null) }
            val result = repository.updateStatus(id, status)
            result.fold(
                onSuccess = { loadTahunList() },
                onError = { error ->
                    uiState.update {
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
                    uiState.update {
                        it.copy(error = error.toString())
                    }
                }
            )
        }
    }

    fun dismissError() =
        uiState.update { it.copy(error = null) }
}
