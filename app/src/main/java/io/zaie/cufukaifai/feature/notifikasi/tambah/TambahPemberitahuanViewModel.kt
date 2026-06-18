package io.zaie.cufukaifai.feature.notifikasi.tambah

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.data.remote.pemberitahuan.PemberitahuanDto
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.PemberitahuanRepository
import io.zaie.cufukaifai.core.util.sekarang
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.core.annotation.KoinViewModel

data class TambahPemberitahuanUiState(
    val tajuk: String = "",
    val subTajuk: String = "",
    val kandungan: String = "",
    val tarikhMula: LocalDate,
    val tarikhAkhir: LocalDate,
    val jenis: String = "PENGUMUMAN",
    val hantarNotifikasiSistem: Boolean = false,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

@KoinViewModel
class TambahPemberitahuanViewModel(
    private val repo: PemberitahuanRepository
) : ViewModel() {

    val uiState: StateFlow<TambahPemberitahuanUiState>
        field = MutableStateFlow(
            TambahPemberitahuanUiState(
                tarikhMula = sekarang()
                    .toLocalDateTime(TimeZone.currentSystemDefault()).date,
                tarikhAkhir = sekarang()
                    .toLocalDateTime(TimeZone.currentSystemDefault()).date
            )
        )

    fun onTajukChange(value: String) = uiState.update { it.copy(tajuk = value) }
    fun onSubTajukChange(value: String) = uiState.update { it.copy(subTajuk = value) }
    fun onKandunganChange(value: String) = uiState.update { it.copy(kandungan = value) }
    fun onTarikhMulaChange(value: LocalDate) = uiState.update { it.copy(tarikhMula = value) }
    fun onTarikhAkhirChange(value: LocalDate) = uiState.update { it.copy(tarikhAkhir = value) }
    fun onHantarNotifikasiSistemChange(value: Boolean) =
        uiState.update { it.copy(hantarNotifikasiSistem = value) }

    fun simpan() {
        val state = uiState.value
        if (state.tajuk.isBlank() || state.kandungan.isBlank()) {
            uiState.update { it.copy(error = "Tajuk dan kandungan diperlukan") }
            return
        }

        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true, error = null) }
            val dto = PemberitahuanDto(
                tajuk = state.tajuk,
                sub_tajuk = state.subTajuk.ifBlank { null },
                kandungan = state.kandungan,
                tarikh_mula = state.tarikhMula,
                tarikh_akhir = state.tarikhAkhir,
                jenis = state.jenis,
                hantar_notifikasi_sistem = state.hantarNotifikasiSistem
            )

            when (val res = repo.tambahPemberitahuan(dto)) {
                is Resource.Success -> uiState.update {
                    it.copy(
                        isLoading = false,
                        isSuccess = true
                    )
                }

                is Resource.Error -> uiState.update {
                    it.copy(
                        isLoading = false,
                        error = res.error.asString()
                    )
                }

                else -> {}
            }
        }
    }
}
