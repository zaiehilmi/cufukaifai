package com.zaie.cufukaifai.feature.profil.slipGaji.tambah

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.domain.model.Pekerjaan
import com.zaie.cufukaifai.core.domain.model.pilihTahunLalai
import com.zaie.cufukaifai.core.domain.model.sudahBermula
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.PekerjaanRepository
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import com.zaie.cufukaifai.core.domain.usecase.imbas.EkstrakTeksImejUseCase
import com.zaie.cufukaifai.core.domain.usecase.imbas.HasilImbasSlipGaji
import com.zaie.cufukaifai.core.domain.usecase.imbas.MedanSlipGaji
import com.zaie.cufukaifai.core.domain.usecase.slipgaji.DapatkanButiranSlipUseCase
import com.zaie.cufukaifai.core.domain.usecase.slipgaji.SimpanSlipGajiUseCase
import com.zaie.cufukaifai.core.model.TahunTaksiranModel
import com.zaie.cufukaifai.core.model.enum.Bulan
import com.zaie.cufukaifai.core.util.ImageUtils
import com.zaie.cufukaifai.core.util.formatInput
import com.zaie.cufukaifai.core.util.hitungEkspresi
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class TambahSlipGajiViewModel(
    private val simpanSlipGajiUseCase: SimpanSlipGajiUseCase,
    private val dapatkanButiranSlipUseCase: DapatkanButiranSlipUseCase,
    private val ekstrakTeksImejUseCase: EkstrakTeksImejUseCase,
    private val pekerjaanRepo: PekerjaanRepository,
    private val tahunRepo: TahunTaksiranRepository,
    private val application: Application,
) : ViewModel() {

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
        val error: UiText? = null,
        val editSlipId: String? = null,
        val existingDokumenUrl: String? = null,
        val urlAsal: String? = null,

        // Image Compression
        val showCompressionDialog: Boolean = false,
        val pendingOriginalBytes: ByteArray? = null,
        val pendingCompressedBytes: ByteArray? = null,

        // Pengesanan Teks Imej (ML Kit)
        val isScanning: Boolean = false,
        val medanDariGambar: Set<String> = emptySet(),
        val mesejImbas: UiText? = null,
        val hasilImbasSlip: HasilImbasSlipGaji? = null,
        val tagTerakhir: Map<MedanSlipGaji, List<Int>> = emptyMap(),
        val showImbasPreview: Boolean = false,
    ) {
        val isFormValid: Boolean
            get() = (tahunDipilih != null &&
                    namaMajikan.isNotBlank() &&
                    bulanDipilih != null &&
                    (gajiKasar.hitungEkspresi().toDoubleOrNull() ?: 0.0) > 0.0)

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false

            other as UploadSlipUiState

            if (tahunList != other.tahunList) return false
            if (tahunDipilih != other.tahunDipilih) return false
            if (senaraiPekerjaan != other.senaraiPekerjaan) return false
            if (pekerjaanDipilih != other.pekerjaanDipilih) return false
            if (namaMajikan != other.namaMajikan) return false
            if (noPendaftaran != other.noPendaftaran) return false
            if (isTambahPekerjaanBaru != other.isTambahPekerjaanBaru) return false
            if (bulanDipilih != other.bulanDipilih) return false
            if (gajiKasar != other.gajiKasar) return false
            if (kwsp != other.kwsp) return false
            if (socsoEis != other.socsoEis) return false
            if (pcb != other.pcb) return false
            if (dokumenUri != other.dokumenUri) return false
            if (dokumenNama != other.dokumenNama) return false
            if (isLoading != other.isLoading) return false
            if (isSubmitting != other.isSubmitting) return false
            if (isReadyToPreview != other.isReadyToPreview) return false
            if (error != other.error) return false
            if (editSlipId != other.editSlipId) return false
            if (existingDokumenUrl != other.existingDokumenUrl) return false
            if (urlAsal != other.urlAsal) return false
            if (showCompressionDialog != other.showCompressionDialog) return false
            if (pendingOriginalBytes != null) {
                if (other.pendingOriginalBytes == null) return false
                if (!pendingOriginalBytes.contentEquals(other.pendingOriginalBytes)) return false
            } else if (other.pendingOriginalBytes != null) return false
            if (pendingCompressedBytes != null) {
                if (other.pendingCompressedBytes == null) return false
                if (!pendingCompressedBytes.contentEquals(other.pendingCompressedBytes)) return false
            } else if (other.pendingCompressedBytes != null) return false
            if (isScanning != other.isScanning) return false
            if (medanDariGambar != other.medanDariGambar) return false
            if (mesejImbas != other.mesejImbas) return false
            if (hasilImbasSlip != other.hasilImbasSlip) return false
            if (tagTerakhir != other.tagTerakhir) return false
            if (showImbasPreview != other.showImbasPreview) return false

            return true
        }

        override fun hashCode(): Int {
            var result = tahunList.hashCode()
            result = 31 * result + tahunDipilih.hashCode()
            result = 31 * result + senaraiPekerjaan.hashCode()
            result = 31 * result + pekerjaanDipilih.hashCode()
            result = 31 * result + namaMajikan.hashCode()
            result = 31 * result + noPendaftaran.hashCode()
            result = 31 * result + isTambahPekerjaanBaru.hashCode()
            result = 31 * result + bulanDipilih.hashCode()
            result = 31 * result + gajiKasar.hashCode()
            result = 31 * result + kwsp.hashCode()
            result = 31 * result + socsoEis.hashCode()
            result = 31 * result + pcb.hashCode()
            result = 31 * result + dokumenUri.hashCode()
            result = 31 * result + dokumenNama.hashCode()
            result = 31 * result + isLoading.hashCode()
            result = 31 * result + isSubmitting.hashCode()
            result = 31 * result + isReadyToPreview.hashCode()
            result = 31 * result + error.hashCode()
            result = 31 * result + editSlipId.hashCode()
            result = 31 * result + existingDokumenUrl.hashCode()
            result = 31 * result + urlAsal.hashCode()
            result = 31 * result + showCompressionDialog.hashCode()
            result = 31 * result + (pendingOriginalBytes?.contentHashCode() ?: 0)
            result = 31 * result + (pendingCompressedBytes?.contentHashCode() ?: 0)
            result = 31 * result + isScanning.hashCode()
            result = 31 * result + medanDariGambar.hashCode()
            result = 31 * result + (mesejImbas?.hashCode() ?: 0)
            result = 31 * result + (hasilImbasSlip?.hashCode() ?: 0)
            result = 31 * result + tagTerakhir.hashCode()
            result = 31 * result + showImbasPreview.hashCode()
            return result
        }
    }

    val uiState: StateFlow<UploadSlipUiState>
        field = MutableStateFlow(UploadSlipUiState())

    private var pekerjaanJob: Job? = null
    private var scanJob: Job? = null

    init {
        observeData()
    }

    private fun observeData() {
        // Hanya tunjuk loading jika senarai tahun masih kosong
        if (uiState.value.tahunList.isEmpty()) {
            uiState.update { it.copy(isLoading = true) }
        }

        viewModelScope.launch {
            tahunRepo.getTahunList().collectLatest { res ->
                when (res) {
                    is Resource.Success -> {
                        val tahunSedia = res.data.filter { it.sudahBermula() }
                        val mapped = tahunSedia.map { domain ->
                            TahunTaksiranModel.fromDomain(domain)
                        }
                        val lalaiModel = tahunSedia.pilihTahunLalai()?.let { domain ->
                            mapped.find { it.id == domain.id }
                        }

                        var currentTahun: TahunTaksiranModel? = null
                        uiState.update { state ->
                            val initialTahun = when {
                                state.editSlipId != null -> state.tahunDipilih // Kekalkan jika dalam mod edit
                                else -> state.tahunDipilih ?: lalaiModel
                            }
                            currentTahun = initialTahun
                            state.copy(
                                tahunList = mapped,
                                tahunDipilih = initialTahun,
                            )
                        }

                        if (currentTahun != null) {
                            observePekerjaan()
                        } else {
                            uiState.update { it.copy(isLoading = false) }
                        }
                    }

                    is Resource.Error -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                error = res.error.toUiText()
                            )
                        }
                    }

                    is Resource.Loading -> {
                        if (uiState.value.tahunList.isEmpty()) {
                            uiState.update { it.copy(isLoading = true) }
                        }
                    }
                }
            }
        }
    }

    private fun observePekerjaan() {
        // Jangan set isLoading = true jika kita sudah ada data pekerjaan untuk elak flicker
        if (uiState.value.senaraiPekerjaan.isEmpty()) {
            uiState.update { it.copy(isLoading = true) }
        }

        pekerjaanJob?.cancel()
        pekerjaanJob = viewModelScope.launch {
            pekerjaanRepo.dapatkanSemua().collectLatest { res ->
                when (res) {
                    is Resource.Success -> {
                        val currentTahun = uiState.value.tahunDipilih
                        val filteredPekerjaan = if (currentTahun == null) res.data else {
                            res.data.filter { p ->
                                val mula = p.tarikhMula?.year ?: 0
                                val tamat = p.tarikhTamat?.year ?: Int.MAX_VALUE
                                currentTahun.tahun in mula..tamat || p.tahunId == currentTahun.id
                            }
                        }

                        val sortedPekerjaan = filteredPekerjaan.sortedWith(
                            compareByDescending<Pekerjaan> { it.tarikhMula }
                                .thenByDescending { it.createdAt }
                        )

                        uiState.update {
                            it.copy(
                                senaraiPekerjaan = sortedPekerjaan,
                                isLoading = false,
                                // Set default pekerjaan jika belum dipilih (dan bukan mode edit)
                                pekerjaanDipilih = if (it.pekerjaanDipilih == null && it.editSlipId == null) {
                                    sortedPekerjaan.firstOrNull()
                                } else {
                                    it.pekerjaanDipilih
                                },
                                namaMajikan = if (it.pekerjaanDipilih == null && it.editSlipId == null) {
                                    sortedPekerjaan.firstOrNull()?.namaMajikan ?: ""
                                } else {
                                    it.namaMajikan
                                },
                                noPendaftaran = if (it.pekerjaanDipilih == null && it.editSlipId == null) {
                                    sortedPekerjaan.firstOrNull()?.noPendaftaran ?: ""
                                } else {
                                    it.noPendaftaran
                                }
                            )
                        }
                    }

                    is Resource.Error -> {
                        uiState.update { it.copy(isLoading = false, error = res.error.toUiText()) }
                    }

                    is Resource.Loading -> {
                        // Hanya update isLoading jika perlu
                        if (uiState.value.senaraiPekerjaan.isEmpty()) {
                            uiState.update { it.copy(isLoading = true) }
                        }
                    }
                }
            }
        }
    }

    fun mulakan(slipId: String?, tahunId: String?) {
        scanJob?.cancel()
        uiState.update {
            it.copy(
                editSlipId = slipId,
                isLoading = true,
                tahunDipilih = if (tahunId != null) it.tahunList.find { t -> t.id == tahunId } else it.tahunDipilih,
                pekerjaanDipilih = null,
                namaMajikan = "",
                noPendaftaran = "",
                isTambahPekerjaanBaru = false,
                bulanDipilih = null,
                gajiKasar = "",
                kwsp = "",
                socsoEis = "",
                pcb = "",
                dokumenUri = null,
                dokumenNama = null,
                existingDokumenUrl = null,
                urlAsal = null,
                isScanning = false,
                medanDariGambar = emptySet(),
                mesejImbas = null,
                hasilImbasSlip = null,
                tagTerakhir = emptyMap(),
                showImbasPreview = false,
            )
        }

        if (slipId != null) {
            muatSlip(slipId)
        } else if (tahunId != null) {
            setTahunId(tahunId)
        } else {
            uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun setTahunId(id: String) {
        val tahun = uiState.value.tahunList.find { it.id == id }
        if (tahun != null) {
            pilihTahun(tahun)
        }
        uiState.update { it.copy(isLoading = false) }
    }

    private fun muatSlip(id: String) {
        viewModelScope.launch {
            when (val res = dapatkanButiranSlipUseCase(id)) {
                is Resource.Success -> {
                    val data = res.data
                    uiState.update {
                        it.copy(
                            isLoading = false,
                            bulanDipilih = Bulan.entries.find { b -> b.nilai == data.slip.bulan },
                            gajiKasar = data.slip.gajiKasar.formatInput(),
                            kwsp = data.slip.kwsp.formatInput(),
                            socsoEis = data.slip.socso.formatInput(),
                            pcb = data.slip.pcb.formatInput(),
                            existingDokumenUrl = data.slip.dokumenUrl,
                            urlAsal = data.slip.dokumenUrl,
                            dokumenNama = data.slip.dokumenUrl?.substringAfterLast("/"),
                            pekerjaanDipilih = data.pekerjaan,
                            namaMajikan = data.pekerjaan.namaMajikan,
                            noPendaftaran = data.pekerjaan.noPendaftaran ?: "",
                            tahunDipilih = TahunTaksiranModel.fromDomain(data.tahun)
                        )
                    }
                    observePekerjaan()
                }

                is Resource.Error -> {
                    uiState.update { it.copy(isLoading = false, error = res.error.toUiText()) }
                }

                else -> {}
            }
        }
    }

    fun pilihTahun(tahun: TahunTaksiranModel) {
        uiState.update { it.copy(tahunDipilih = tahun, pekerjaanDipilih = null) }
        observePekerjaan()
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
        uiState.update { it.copy(bulanDipilih = bulan, medanDariGambar = it.medanDariGambar - "bulan") }

    fun setGajiKasar(value: String) =
        uiState.update { it.copy(gajiKasar = value, medanDariGambar = it.medanDariGambar - "gajiKasar") }

    fun setKwsp(value: String) =
        uiState.update { it.copy(kwsp = value, medanDariGambar = it.medanDariGambar - "kwsp") }

    fun setSocsoEis(value: String) =
        uiState.update { it.copy(socsoEis = value, medanDariGambar = it.medanDariGambar - "socso") }

    fun setPcb(value: String) =
        uiState.update { it.copy(pcb = value, medanDariGambar = it.medanDariGambar - "pcb") }

    fun setDokumen(uri: Uri?) {
        if (uri == null) {
            clearDokumen()
            return
        }
        val nama = dapatkanNamaFail(uri)
        val mimeType = application.contentResolver.getType(uri)
        val namaLower = nama?.lowercase()
        val isImage = mimeType?.startsWith("image/") == true ||
            namaLower?.let {
                it.endsWith(".jpg") || it.endsWith(".jpeg") || it.endsWith(".png") ||
                    it.endsWith(".webp") || it.endsWith(".heic") || it.endsWith(".heif")
            } == true
        val isPdf = mimeType == "application/pdf" || namaLower?.endsWith(".pdf") == true
        val bolehImbas = isImage || isPdf

        uiState.update {
            it.copy(
                dokumenUri = uri,
                dokumenNama = nama,
                existingDokumenUrl = null,
                hasilImbasSlip = null,
                tagTerakhir = emptyMap(),
                showImbasPreview = bolehImbas,
                mesejImbas = null,
            )
        }
        if (bolehImbas) {
            imbasSlipDariGambar(uri)
        }
    }

    private fun imbasSlipDariGambar(uri: Uri) {
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            uiState.update { it.copy(isScanning = true, mesejImbas = null) }
            when (val res = ekstrakTeksImejUseCase.imbasSlipGaji(uri)) {
                is Resource.Success -> {
                    val hasil = res.data
                    uiState.update { state ->
                        state.copy(
                            isScanning = false,
                            hasilImbasSlip = hasil,
                            tagTerakhir = hasil.tagAwal,
                            mesejImbas = if (hasil.blokTeks.isEmpty()) {
                                UiText.of(R.string.slip_imbas_tiada_teks_manual)
                            } else null,
                        )
                    }
                }

                is Resource.Error -> {
                    uiState.update {
                        it.copy(
                            isScanning = false,
                            mesejImbas = res.error.toUiText(),
                        )
                    }
                }

                else -> {
                    uiState.update { it.copy(isScanning = false) }
                }
            }
        }
    }

    fun bukaImbasPreview() {
        val state = uiState.value
        if (state.hasilImbasSlip != null) {
            uiState.update { it.copy(showImbasPreview = true) }
        } else if (state.dokumenUri != null) {
            uiState.update { it.copy(showImbasPreview = true) }
            imbasSlipDariGambar(state.dokumenUri)
        }
    }

    fun tutupImbasPreview() {
        uiState.update { it.copy(showImbasPreview = false) }
    }

    fun terapkanHasilTag(
        bulan: Int?,
        gajiKasar: String?,
        kwsp: String?,
        socsoEis: String?,
        pcb: String?,
        tagDipilih: Map<MedanSlipGaji, List<Int>>,
    ) {
        uiState.update { state ->
            val medanBaru = state.medanDariGambar.toMutableSet()
            val bulanBaru = bulan?.let(Bulan::fromNilai)?.also {
                medanBaru.add("bulan")
            } ?: state.bulanDipilih
            val gajiBaru = if (!gajiKasar.isNullOrBlank()) {
                medanBaru.add("gajiKasar")
                gajiKasar
            } else {
                state.gajiKasar
            }
            val kwspBaru = if (!kwsp.isNullOrBlank()) {
                medanBaru.add("kwsp")
                kwsp
            } else {
                state.kwsp
            }
            val socsoBaru = if (!socsoEis.isNullOrBlank()) {
                medanBaru.add("socso")
                socsoEis
            } else {
                state.socsoEis
            }
            val pcbBaru = if (!pcb.isNullOrBlank()) {
                medanBaru.add("pcb")
                pcb
            } else {
                state.pcb
            }

            state.copy(
                bulanDipilih = bulanBaru,
                gajiKasar = gajiBaru,
                kwsp = kwspBaru,
                socsoEis = socsoBaru,
                pcb = pcbBaru,
                medanDariGambar = medanBaru,
                tagTerakhir = tagDipilih,
                showImbasPreview = false,
                mesejImbas = null,
            )
        }
    }

    private fun dapatkanNamaFail(uri: Uri): String? {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = application.contentResolver.query(uri, null, null, null, null)
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index != -1) {
                        result = cursor.getString(index)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                cursor?.close()
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/') ?: -1
            if (cut != -1) {
                result = result?.substring(cut + 1)
            }
        }
        return result
    }

    fun clearDokumen() {
        scanJob?.cancel()
        uiState.update {
            it.copy(
                dokumenUri = null,
                dokumenNama = null,
                existingDokumenUrl = null,
                isScanning = false,
                medanDariGambar = emptySet(),
                mesejImbas = null,
                hasilImbasSlip = null,
                tagTerakhir = emptyMap(),
                showImbasPreview = false,
            )
        }
    }

    private fun clearSelepasSimpan() {
        scanJob?.cancel()
        uiState.update {
            it.copy(
                dokumenUri = null,
                dokumenNama = null,
                existingDokumenUrl = null,
                urlAsal = null,
                editSlipId = null,
                isScanning = false,
                medanDariGambar = emptySet(),
                mesejImbas = null,
                hasilImbasSlip = null,
                tagTerakhir = emptyMap(),
                showImbasPreview = false,
            )
        }
    }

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

    fun onConfirmCompression(useCompressed: Boolean, onSuccess: () -> Unit) {
        val state = uiState.value
        val bytes = if (useCompressed) state.pendingCompressedBytes else state.pendingOriginalBytes

        uiState.update {
            it.copy(
                showCompressionDialog = false,
                pendingOriginalBytes = null,
                pendingCompressedBytes = null
            )
        }

        simpanData(bytes, onSuccess)
    }

    fun onCancelCompression() {
        uiState.update {
            it.copy(
                showCompressionDialog = false,
                pendingOriginalBytes = null,
                pendingCompressedBytes = null
            )
        }
    }

    fun submit(onSuccess: () -> Unit) {
        val state = uiState.value
        if (!state.isFormValid || state.isSubmitting) return
        uiState.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            val uri = state.dokumenUri
            if (uri == null) {
                simpanData(null, onSuccess)
                return@launch
            }
            val resolver = application.contentResolver
            val [bytes, compressed] = withContext(Dispatchers.IO) {
                val raw = resolver.openInputStream(uri)?.use { it.readBytes() }
                val isImage = resolver.getType(uri)?.startsWith("image/") ?: true
                val kecil = if (raw != null && ImageUtils.isMoreThanMb(raw) && isImage) {
                    ImageUtils.compressImage(raw)
                } else null
                raw to kecil
            }

            if (bytes != null && compressed != null) {
                uiState.update {
                    it.copy(
                        isSubmitting = false,
                        showCompressionDialog = true,
                        pendingOriginalBytes = bytes,
                        pendingCompressedBytes = compressed
                    )
                }
            } else {
                simpanData(bytes, onSuccess)
            }
        }
    }

    private fun simpanData(bytes: ByteArray?, onSuccess: () -> Unit) {
        val state = uiState.value

        uiState.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            val result = simpanSlipGajiUseCase(
                editSlipId = state.editSlipId,
                tahunId = state.tahunDipilih!!.id,
                tahunValue = state.tahunDipilih.tahun,
                pekerjaanDipilih = state.pekerjaanDipilih,
                isTambahPekerjaanBaru = state.isTambahPekerjaanBaru,
                namaMajikan = state.namaMajikan,
                noPendaftaran = state.noPendaftaran,
                bulan = state.bulanDipilih?.nilai ?: 1,
                gajiKasar = state.gajiKasar.toDoubleOrNull() ?: 0.0,
                pcb = state.pcb.toDoubleOrNull() ?: 0.0,
                kwsp = state.kwsp.toDoubleOrNull() ?: 0.0,
                socso = state.socsoEis.toDoubleOrNull() ?: 0.0,
                dokumenNama = state.dokumenNama,
                bytes = bytes,
                existingDokumenUrl = state.existingDokumenUrl,
                urlAsal = state.urlAsal
            )

            uiState.update { it.copy(isSubmitting = false) }

            if (result is Resource.Success) {
                clearSelepasSimpan()
                onSuccess()
            } else if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.toUiText()) }
            }
        }
    }
}
