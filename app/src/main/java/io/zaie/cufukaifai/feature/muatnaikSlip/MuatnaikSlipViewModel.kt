package io.zaie.cufukaifai.feature.muatnaikSlip


import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.SlipGaji
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import io.zaie.cufukaifai.core.model.TahunTaksiranModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import kotlin.time.Clock

enum class BulanEnum(val label: String, val nilai: Int) {
    JAN("Jan", 1), FEB("Feb", 2), MAC("Mac", 3),
    APR("Apr", 4), MEI("Mei", 5), JUN("Jun", 6),
    JUL("Jul", 7), OGO("Ogo", 8), SEP("Sep", 9),
    OKT("Okt", 10), NOV("Nov", 11), DIS("Dis", 12),
}

data class UploadSlipUiState(
    // Tahun
    val tahunList: List<TahunTaksiranModel> = emptyList(),
    val tahunDipilih: TahunTaksiranModel? = null,

    // Pekerjaan
    val namaMajikan: String = "",
    val noPendaftaran: String = "",

    // Bulan
    val bulanDipilih: BulanEnum? = null,

    // Nilai gaji
    val gajiKasar: String = "",
    val kwsp: String = "",
    val socsoEis: String = "",
    val pcb: String = "",

    // Dokumen
    val dokumenUri: Uri? = null,
    val dokumenNama: String? = null,

    // State
    val isSubmitting: Boolean = false,
    val isReadyToPreview: Boolean = false,
    val error: String? = null,
) {
    val isFormValid: Boolean
        get() = tahunDipilih != null &&
                namaMajikan.isNotBlank() &&
                bulanDipilih != null &&
                gajiKasar.isNotBlank()
}

@KoinViewModel
class MuatnaikSlipViewModel(
    private val repository: SlipGajiRepository,
    private val application: android.app.Application
) : ViewModel() {

    val uiState: StateFlow<UploadSlipUiState>
        field = MutableStateFlow(UploadSlipUiState())

    init {
        loadTahunList()
    }

    private fun loadTahunList() {
        // TODO: gantikan dengan Supabase call
        val tahunList = listOf(
            TahunTaksiranModel("1", 2024, "30 Apr 2025", 0),
            TahunTaksiranModel("2", 2023, "30 Apr 2024", 0),
        )
        uiState.update {
            it.copy(
                tahunList = tahunList,
                tahunDipilih = tahunList.first(),
            )
        }
    }

    fun pilihTahun(tahun: TahunTaksiranModel) =
        uiState.update { it.copy(tahunDipilih = tahun) }

    fun setNamaMajikan(value: String) =
        uiState.update { it.copy(namaMajikan = value) }

    fun setNoPendaftaran(value: String) =
        uiState.update { it.copy(noPendaftaran = value) }

    fun pilihBulan(bulan: BulanEnum) =
        uiState.update { it.copy(bulanDipilih = bulan) }

    fun setGajiKasar(value: String) =
        uiState.update { it.copy(gajiKasar = value.filter { c -> c.isDigit() || c == '.' }) }

    fun setKwsp(value: String) =
        uiState.update { it.copy(kwsp = value.filter { c -> c.isDigit() || c == '.' }) }

    fun setSocsoEis(value: String) =
        uiState.update { it.copy(socsoEis = value.filter { c -> c.isDigit() || c == '.' }) }

    fun setPcb(value: String) =
        uiState.update { it.copy(pcb = value.filter { c -> c.isDigit() || c == '.' }) }

    fun setDokumen(uri: Uri?, nama: String?) =
        uiState.update { it.copy(dokumenUri = uri, dokumenNama = nama) }

    fun clearDokumen() =
        uiState.update { it.copy(dokumenUri = null, dokumenNama = null) }

    fun terusKePreview() {
        if (!uiState.value.isFormValid) return
        uiState.update { it.copy(isReadyToPreview = true) }
    }

    fun resetPreview() =
        uiState.update { it.copy(isReadyToPreview = false) }

    fun submit(onSuccess: () -> Unit) {
        val state = uiState.value
        if (!state.isFormValid) return

        uiState.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            var dokumenUrl: String? = null

            // 1. Upload dokumen jika ada
            state.dokumenUri?.let { uri ->
                val bytes = application.contentResolver.openInputStream(uri)
                    ?.use { it.readBytes() }

                if (bytes != null && state.tahunDipilih != null && state.bulanDipilih != null) {
                    val uploadResult = repository.muatNaikFail(
                        tahun = state.tahunDipilih.tahun,
                        bulan = state.bulanDipilih.nilai,
                        namaFail = state.dokumenNama ?: "slip_gaji.jpg",
                        bytes = bytes
                    )

                    if (uploadResult is Resource.Success) {
                        dokumenUrl = uploadResult.data
                    } else if (uploadResult is Resource.Error) {
                        uiState.update {
                            it.copy(
                                isSubmitting = false,
                                error = "Gagal muat naik: ${uploadResult.error}"
                            )
                        }
                        return@launch
                    }
                }
            }

            // 2. Insert Slip Gaji (PekerjaanId perlu didapatkan dari context atau state)
            // Buat sementara guna dummy ID atau biarkan logic di Repo
            val slipGaji = SlipGaji(
                id = "",
                pekerjaanId = "dummy_id", // Patut ambil dari state jika ada
                bulan = state.bulanDipilih?.nilai ?: 1,
                gajiKasar = state.gajiKasar.toDoubleOrNull() ?: 0.0,
                pcb = state.pcb.toDoubleOrNull() ?: 0.0,
                kwsp = state.kwsp.toDoubleOrNull() ?: 0.0,
                socso = state.socsoEis.toDoubleOrNull() ?: 0.0,
                dokumenUrl = dokumenUrl,
                createdAt = Clock.System.now()
            )

            val result = repository.tambah(slipGaji)

            uiState.update { it.copy(isSubmitting = false) }

            if (result is Resource.Success) {
                onSuccess()
            } else if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.toString()) }
            }
        }
    }
}
