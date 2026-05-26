package io.zaie.cufukaifai.feature.muatnaikSlip


import android.net.Uri
import androidx.lifecycle.ViewModel
import io.zaie.cufukaifai.core.model.TahunTaksiranModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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

class MuatnaikSlipViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(UploadSlipUiState())
    val uiState: StateFlow<UploadSlipUiState> = _uiState.asStateFlow()

    init {
        loadTahunList()
    }

    private fun loadTahunList() {
        // TODO: gantikan dengan Supabase call
        val tahunList = listOf(
            TahunTaksiranModel("1", 2024, "30 Apr 2025", 0),
            TahunTaksiranModel("2", 2023, "30 Apr 2024", 0),
        )
        _uiState.update {
            it.copy(
                tahunList = tahunList,
                tahunDipilih = tahunList.first(),
            )
        }
    }

    fun pilihTahun(tahun: TahunTaksiranModel) =
        _uiState.update { it.copy(tahunDipilih = tahun) }

    fun setNamaMajikan(value: String) =
        _uiState.update { it.copy(namaMajikan = value) }

    fun setNoPendaftaran(value: String) =
        _uiState.update { it.copy(noPendaftaran = value) }

    fun pilihBulan(bulan: BulanEnum) =
        _uiState.update { it.copy(bulanDipilih = bulan) }

    fun setGajiKasar(value: String) =
        _uiState.update { it.copy(gajiKasar = value.filter { c -> c.isDigit() || c == '.' }) }

    fun setKwsp(value: String) =
        _uiState.update { it.copy(kwsp = value.filter { c -> c.isDigit() || c == '.' }) }

    fun setSocsoEis(value: String) =
        _uiState.update { it.copy(socsoEis = value.filter { c -> c.isDigit() || c == '.' }) }

    fun setPcb(value: String) =
        _uiState.update { it.copy(pcb = value.filter { c -> c.isDigit() || c == '.' }) }

    fun setDokumen(uri: Uri?, nama: String?) =
        _uiState.update { it.copy(dokumenUri = uri, dokumenNama = nama) }

    fun clearDokumen() =
        _uiState.update { it.copy(dokumenUri = null, dokumenNama = null) }

    fun terusKePreview() {
        if (!_uiState.value.isFormValid) return
        _uiState.update { it.copy(isReadyToPreview = true) }
    }

    fun resetPreview() =
        _uiState.update { it.copy(isReadyToPreview = false) }

    fun submit(onSuccess: () -> Unit) {
        // TODO: hantar ke Supabase
        // 1. Insert pekerjaan jika belum wujud
        // 2. Insert slip_gaji dengan nilai
        // 3. Upload dokumen ke Supabase Storage jika ada
        _uiState.update { it.copy(isSubmitting = true) }
        // Simulasi success untuk sekarang
        _uiState.update { it.copy(isSubmitting = false) }
        onSuccess()
    }
}
