package io.zaie.cufukaifai.feature.muatnaikSlip


import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.Pekerjaan
import io.zaie.cufukaifai.core.domain.model.SlipGaji
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.PekerjaanRepository
import io.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import io.zaie.cufukaifai.core.model.TahunTaksiranModel
import io.zaie.cufukaifai.util.keStringTarikh
import kotlinx.coroutines.flow.*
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
    val senaraiPekerjaan: List<Pekerjaan> = emptyList(),
    val pekerjaanDipilih: Pekerjaan? = null,
    val namaMajikan: String = "",
    val noPendaftaran: String = "",
    val isTambahPekerjaanBaru: Boolean = false,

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
    private val slipRepo: SlipGajiRepository,
    private val pekerjaanRepo: PekerjaanRepository,
    private val tahunRepo: TahunTaksiranRepository,
    private val application: android.app.Application
) : ViewModel() {

    val uiState: StateFlow<UploadSlipUiState>
        field = MutableStateFlow(UploadSlipUiState())

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            // 1. Dengar senarai tahun
            tahunRepo.getTahunList().collectLatest { res ->
                if (res is Resource.Success) {
                    val mapped = res.data.map {
                        TahunTaksiranModel(it.id, it.tahun, it.tarikhExpire.keStringTarikh(), 0)
                    }
                    uiState.update {
                        it.copy(
                            tahunList = mapped,
                            tahunDipilih = it.tahunDipilih ?: mapped.firstOrNull()
                        )
                    }

                    // 2. Bila tahun dah ada, dengar senarai pekerjaan untuk tahun itu
                    uiState.value.tahunDipilih?.let { observePekerjaan(it.id) }
                }
            }
        }
    }

    private fun observePekerjaan(tahunId: String) {
        viewModelScope.launch {
            pekerjaanRepo.dapatkanSemua(tahunId).collectLatest { res ->
                if (res is Resource.Success) {
                    uiState.update { it.copy(senaraiPekerjaan = res.data) }
                }
            }
        }
    }

    fun pilihTahun(tahun: TahunTaksiranModel) {
        uiState.update { it.copy(tahunDipilih = tahun, pekerjaanDipilih = null) }
        observePekerjaan(tahun.id)
    }

    fun pilihPekerjaan(pekerjaan: Pekerjaan?) {
        uiState.update {
            it.copy(
                pekerjaanDipilih = pekerjaan,
                isTambahPekerjaanBaru = pekerjaan == null,
                namaMajikan = pekerjaan?.namaMajikan ?: "",
                noPendaftaran = pekerjaan?.noPendaftaran ?: ""
            )
        }
    }

    fun setNamaMajikan(value: String) =
        uiState.update { it.copy(namaMajikan = value) }

    fun setNoPendaftaran(value: String) =
        uiState.update { it.copy(noPendaftaran = value) }

    fun clearError() =
        uiState.update { it.copy(error = null) }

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
            var pekerjaanId = state.pekerjaanDipilih?.id

            // 1. Jika pekerjaan baru, tambah dulu ke DB
            if (state.isTambahPekerjaanBaru || pekerjaanId == null) {
                val pekerjaanBaru = Pekerjaan(
                    id = "",
                    tahunId = state.tahunDipilih!!.id,
                    namaMajikan = state.namaMajikan,
                    noPendaftaran = state.noPendaftaran.ifBlank { null },
                    createdAt = Clock.System.now()
                )
                val resPekerjaan = pekerjaanRepo.tambah(pekerjaanBaru)
                if (resPekerjaan is Resource.Error) {
                    uiState.update { it.copy(isSubmitting = false, error = "Gagal simpan majikan") }
                    return@launch
                }

                // NOTA: Sebaiknya Repo pulangkan ID, tapi buat masa ni kita fetch yang terbaru
                val all = pekerjaanRepo.dapatkanSemua(state.tahunDipilih.id)
                    .filter { it is Resource.Success }
                    .first()

                if (all is Resource.Success<List<Pekerjaan>>) {
                    pekerjaanId = all.data.find { it.namaMajikan == state.namaMajikan }?.id
                }
            }

            if (pekerjaanId == null) {
                uiState.update { it.copy(isSubmitting = false, error = "Gagal mencari ID Majikan") }
                return@launch
            }

            var dokumenUrl: String? = null

            // 2. Upload dokumen jika ada
            state.dokumenUri?.let { uri ->
                val bytes = application.contentResolver.openInputStream(uri)
                    ?.use { it.readBytes() }

                if (bytes != null && state.tahunDipilih != null && state.bulanDipilih != null) {
                    val uploadResult = slipRepo.muatNaikFail(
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
                                error = "Gagal muat naik: ${uploadResult.error.asString()}"
                            )
                        }
                        return@launch
                    }
                }
            }

            // 3. Insert Slip Gaji
            val slipGaji = SlipGaji(
                id = "",
                pekerjaanId = pekerjaanId,
                bulan = state.bulanDipilih?.nilai ?: 1,
                gajiKasar = state.gajiKasar.toDoubleOrNull() ?: 0.0,
                pcb = state.pcb.toDoubleOrNull() ?: 0.0,
                kwsp = state.kwsp.toDoubleOrNull() ?: 0.0,
                socso = state.socsoEis.toDoubleOrNull() ?: 0.0,
                dokumenUrl = dokumenUrl,
                createdAt = Clock.System.now()
            )

            val result = slipRepo.tambah(slipGaji)

            uiState.update { it.copy(isSubmitting = false) }

            if (result is Resource.Success) {
                onSuccess()
            } else if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.asString()) }
            }
        }
    }
}
