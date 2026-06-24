package io.zaie.cufukaifai.feature.profil.slipGaji.muatnaikSlip

import android.app.Application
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
import io.zaie.cufukaifai.core.model.enum.Bulan
import io.zaie.cufukaifai.core.util.hitungEkspresi
import io.zaie.cufukaifai.core.util.sekarang
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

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
    val bulanDipilih: Bulan? = null,

    // Nilai gaji
    val gajiKasar: String = "",
    val kwsp: String = "",
    val socsoEis: String = "",
    val pcb: String = "",

    // Dokumen
    val dokumenUri: Uri? = null,
    val dokumenNama: String? = null,

    // State
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isReadyToPreview: Boolean = false,
    val error: String? = null,
    val editSlipId: String? = null,
    val existingDokumenUrl: String? = null,
    val urlAsal: String? = null,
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
    private val application: Application
) : ViewModel() {

    val uiState: StateFlow<UploadSlipUiState>
        field = MutableStateFlow(UploadSlipUiState())

    init {
        observeData()
    }

    private fun observeData() {
        uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            tahunRepo.getTahunList().collectLatest { res ->
                when (res) {
                    is Resource.Success -> {
                        val mapped = res.data.map { domain ->
                            TahunTaksiranModel.fromDomain(domain)
                        }
                        uiState.update {
                            it.copy(
                                tahunList = mapped,
                                tahunDipilih = it.tahunDipilih ?: mapped.firstOrNull(),
                                isLoading = mapped.isNotEmpty()
                            )
                        }

                        val selectedTahunId = uiState.value.tahunDipilih?.id
                        if (selectedTahunId != null) {
                            observePekerjaan(selectedTahunId)
                        } else {
                            uiState.update { it.copy(isLoading = false) }
                        }
                    }

                    is Resource.Error -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                error = res.error.asString()
                            )
                        }
                    }

                    is Resource.Loading -> {
                        uiState.update { it.copy(isLoading = true) }
                    }
                }
            }
        }
    }

    private fun observePekerjaan(tahunId: String) {
        uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            pekerjaanRepo.dapatkanSemua(tahunId).collectLatest { res ->
                when (res) {
                    is Resource.Success -> {
                        uiState.update { it.copy(senaraiPekerjaan = res.data, isLoading = false) }
                    }

                    is Resource.Error -> {
                        uiState.update { it.copy(isLoading = false, error = res.error.asString()) }
                    }

                    is Resource.Loading -> {
                        uiState.update { it.copy(isLoading = true) }
                    }
                }
            }
        }
    }

    fun muatSlip(id: String) {
        viewModelScope.launch {
            slipRepo.dapatkan(id).collect { res ->
                when (res) {
                    is Resource.Success -> {
                        res.data?.let { slip ->
                            uiState.update {
                                it.copy(
                                    editSlipId = slip.id,
                                    bulanDipilih = Bulan.entries.find { b -> b.nilai == slip.bulan },
                                    gajiKasar = slip.gajiKasar.toString(),
                                    kwsp = slip.kwsp.toString(),
                                    socsoEis = slip.socso.toString(),
                                    pcb = slip.pcb.toString(),
                                    existingDokumenUrl = slip.dokumenUrl,
                                    urlAsal = slip.dokumenUrl,
                                    dokumenNama = slip.dokumenUrl?.substringAfterLast("/"),
                                    // Kita perlu cari pekerjaan & tahun juga
                                )
                            }
                            // Cari pekerjaan untuk set tahun & majikan
                            pekerjaanRepo.dapatkan(slip.pekerjaanId).collect { resPek ->
                                if (resPek is Resource.Success) {
                                    resPek.data?.let { pek ->
                                        uiState.update {
                                            it.copy(
                                                pekerjaanDipilih = pek,
                                                namaMajikan = pek.namaMajikan,
                                                noPendaftaran = pek.noPendaftaran ?: ""
                                            )
                                        }
                                        // Cari tahun
                                        tahunRepo.getTahunList().collect { resTahun ->
                                            if (resTahun is Resource.Success) {
                                                val tahun =
                                                    resTahun.data.find { t -> t.id == pek.tahunId }
                                                if (tahun != null) {
                                                    uiState.update {
                                                        it.copy(
                                                            tahunDipilih = TahunTaksiranModel.fromDomain(
                                                                tahun
                                                            )
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is Resource.Error -> {
                        uiState.update { it.copy(error = res.error.asString()) }
                    }

                    else -> {}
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

    fun pilihBulan(bulan: Bulan) =
        uiState.update { it.copy(bulanDipilih = bulan) }

    fun setGajiKasar(value: String) =
        uiState.update { it.copy(gajiKasar = value) }

    fun setKwsp(value: String) =
        uiState.update { it.copy(kwsp = value) }

    fun setSocsoEis(value: String) =
        uiState.update { it.copy(socsoEis = value) }

    fun setPcb(value: String) =
        uiState.update { it.copy(pcb = value) }

    fun setDokumen(uri: Uri?, nama: String?) =
        uiState.update { it.copy(dokumenUri = uri, dokumenNama = nama) }

    fun clearDokumen() =
        uiState.update { it.copy(dokumenUri = null, dokumenNama = null, existingDokumenUrl = null) }

    fun terusKePreview() {
        if (!uiState.value.isFormValid) return

        // Pastikan semua ekspresi dikira sebelum ke preview
        uiState.update {
            it.copy(
                gajiKasar = it.gajiKasar.hitungEkspresi(),
                kwsp = it.kwsp.hitungEkspresi(),
                socsoEis = it.socsoEis.hitungEkspresi(),
                pcb = it.pcb.hitungEkspresi(),
                isReadyToPreview = true
            )
        }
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
                    createdAt = sekarang()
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

            var dokumenUrl: String? = state.existingDokumenUrl

            // 2. Upload dokumen jika ada yang baru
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

            // 3. Simpan Slip Gaji (Tambah atau Kemaskini)
            val slipGaji = SlipGaji(
                id = state.editSlipId ?: "",
                pekerjaanId = pekerjaanId,
                bulan = state.bulanDipilih?.nilai ?: 1,
                gajiKasar = state.gajiKasar.toDoubleOrNull() ?: 0.0,
                pcb = state.pcb.toDoubleOrNull() ?: 0.0,
                kwsp = state.kwsp.toDoubleOrNull() ?: 0.0,
                socso = state.socsoEis.toDoubleOrNull() ?: 0.0,
                dokumenUrl = dokumenUrl,
                createdAt = sekarang()
            )

            val result = if (state.editSlipId != null) {
                slipRepo.kemaskini(slipGaji)
            } else {
                slipRepo.tambah(slipGaji)
            }

            uiState.update { it.copy(isSubmitting = false) }

            if (result is Resource.Success) {
                // Padam dokumen lama jika ada dokumen baru atau dokumen dikosongkan
                state.urlAsal?.let { urlLama ->
                    if (urlLama != dokumenUrl) {
                        slipRepo.padamFail(urlLama)
                    }
                }
                onSuccess()
            } else if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.asString()) }
            }
        }
    }
}
