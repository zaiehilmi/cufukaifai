package com.zaie.cufukaifai.feature.acara.tambah

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.data.remote.pemberitahuan.PemberitahuanDto
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.PemberitahuanRepository
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.koin.core.annotation.KoinViewModel

data class TambahAcaraUiState(
    val tajuk: String = "",
    val subTajuk: String = "",
    val kandungan: String = "",
    val tarikhMula: LocalDate? = null,
    val tarikhAkhir: LocalDate? = null,
    val jenis: String = "PENGUMUMAN",
    val hantarNotifikasiSistem: Boolean = false,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: UiText? = null,
    val editId: String? = null
) {
    val isFormValid: Boolean get() = tajuk.isNotBlank() && tarikhMula != null
}

@KoinViewModel
class TambahAcaraViewModel(
    private val repo: PemberitahuanRepository
) : ViewModel() {

    val uiState: StateFlow<TambahAcaraUiState>
        field = MutableStateFlow(TambahAcaraUiState())

    fun onTajukChange(value: String) = uiState.update { it.copy(tajuk = value) }
    fun onSubTajukChange(value: String) = uiState.update { it.copy(subTajuk = value) }
    fun onKandunganChange(value: String) = uiState.update { it.copy(kandungan = value) }
    fun onTarikhMulaChange(value: LocalDate) = uiState.update { it.copy(tarikhMula = value) }
    fun onTarikhAkhirChange(value: LocalDate) = uiState.update { it.copy(tarikhAkhir = value) }
    fun onHantarNotifikasiSistemChange(value: Boolean) =
        uiState.update { it.copy(hantarNotifikasiSistem = value) }

    fun clearForm() {
        uiState.update {
            TambahAcaraUiState()
        }
    }

    fun muatAcara(id: String) {
        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true) }
            val res = repo.getPemberitahuanAktif().first { it !is Resource.Loading }
            val item = (res as? Resource.Success)?.data?.find { it.id == id }
            if (item == null) {
                uiState.update { it.copy(isLoading = false, error = UiText.of(R.string.acara_tidak_dijumpai)) }
                return@launch
            }
            uiState.update {
                it.copy(
                    isLoading = false,
                    editId = item.id,
                    tajuk = item.tajuk,
                    subTajuk = item.subTajuk.orEmpty(),
                    kandungan = item.kandungan,
                    tarikhMula = item.tarikhMula,
                    tarikhAkhir = item.tarikhAkhir,
                    jenis = item.jenis.name,
                    hantarNotifikasiSistem = item.hantarNotifikasiSistem,
                )
            }
        }
    }

    fun simpan() {
        val state = uiState.value
        if (!state.isFormValid) {
            uiState.update { it.copy(error = UiText.of(R.string.acara_ralat_validasi)) }
            return
        }

        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true, error = null) }
            val dto = PemberitahuanDto(
                tajuk = state.tajuk,
                sub_tajuk = state.subTajuk.ifBlank { null },
                kandungan = state.kandungan,
                tarikh_mula = state.tarikhMula!!,
                tarikh_akhir = state.tarikhAkhir ?: state.tarikhMula,
                jenis = state.jenis,
                hantar_notifikasi_sistem = state.hantarNotifikasiSistem
            )

            val saved = state.editId
                ?.let { repo.kemaskiniPemberitahuan(it, dto) }
                ?: repo.tambahPemberitahuan(dto)
            when (val res = saved) {
                is Resource.Success -> uiState.update {
                    it.copy(
                        isLoading = false,
                        isSuccess = true
                    )
                }

                is Resource.Error -> uiState.update {
                    it.copy(
                        isLoading = false,
                        error = res.error.toUiText()
                    )
                }

                else -> {}
            }
        }
    }
}
