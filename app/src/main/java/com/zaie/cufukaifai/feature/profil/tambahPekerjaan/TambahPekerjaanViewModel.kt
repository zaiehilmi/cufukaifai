package com.zaie.cufukaifai.feature.profil.tambahPekerjaan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.domain.model.Pekerjaan
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.PekerjaanRepository
import com.zaie.cufukaifai.core.util.sekarang
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.koin.core.annotation.KoinViewModel
import java.util.UUID

data class TambahPekerjaanUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val editPekerjaanId: String? = null,
    val tahunId: String = "",
    val namaMajikan: String = "",
    val noPendaftaran: String = "",
    val tarikhMula: LocalDate? = null,
    val tarikhTamat: LocalDate? = null,
    val error: UiText? = null,
    val success: Boolean = false
) {
    val isFormValid: Boolean get() = namaMajikan.isNotBlank() && tahunId.isNotBlank()
}

@KoinViewModel
class TambahPekerjaanViewModel(
    private val pekerjaanRepository: PekerjaanRepository
) : ViewModel() {

    val uiState: StateFlow<TambahPekerjaanUiState>
        field = MutableStateFlow(TambahPekerjaanUiState())

    fun muatPekerjaan(id: String) {
        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true) }
            pekerjaanRepository.dapatkan(id).collect { resource ->
                if (resource is Resource.Success && resource.data != null) {
                    val p = resource.data!!
                    uiState.update {
                        it.copy(
                            isLoading = false,
                            editPekerjaanId = p.id,
                            tahunId = p.tahunId,
                            namaMajikan = p.namaMajikan,
                            noPendaftaran = p.noPendaftaran ?: "",
                            tarikhMula = p.tarikhMula,
                            tarikhTamat = p.tarikhTamat
                        )
                    }
                } else if (resource is Resource.Error) {
                    uiState.update { it.copy(isLoading = false, error = resource.error.toUiText()) }
                }
            }
        }
    }

    fun setTahunId(id: String) {
        uiState.update { it.copy(tahunId = id) }
    }

    fun setNamaMajikan(nama: String) {
        uiState.update { it.copy(namaMajikan = nama) }
    }

    fun setNoPendaftaran(no: String) {
        uiState.update { it.copy(noPendaftaran = no) }
    }

    fun setTarikhMula(tarikh: LocalDate?) {
        uiState.update { it.copy(tarikhMula = tarikh) }
    }

    fun setTarikhTamat(tarikh: LocalDate?) {
        uiState.update { it.copy(tarikhTamat = tarikh) }
    }

    fun simpan(onSuccess: () -> Unit) {
        viewModelScope.launch {
            uiState.update { it.copy(isSubmitting = true) }
            val state = uiState.value
            val pekerjaan = Pekerjaan(
                id = state.editPekerjaanId ?: UUID.randomUUID().toString(),
                tahunId = state.tahunId,
                namaMajikan = state.namaMajikan,
                noPendaftaran = state.noPendaftaran.ifBlank { null },
                tarikhMula = state.tarikhMula,
                tarikhTamat = state.tarikhTamat,
                createdAt = sekarang()
            )

            val result = if (state.editPekerjaanId != null) {
                pekerjaanRepository.kemaskini(pekerjaan)
            } else {
                pekerjaanRepository.tambah(pekerjaan)
            }

            when (result) {
                is Resource.Success -> {
                    uiState.update { it.copy(isSubmitting = false, success = true) }
                    onSuccess()
                }

                is Resource.Error -> {
                    uiState.update {
                        it.copy(
                            isSubmitting = false,
                            error = result.error.toUiText()
                        )
                    }
                }

                else -> {}
            }
        }
    }

    fun clearError() {
        uiState.update { it.copy(error = null) }
    }

    fun clearForm() {
        uiState.update { TambahPekerjaanUiState() }
    }
}
