package com.zaie.cufukaifai.feature.pelepasan.tambahResit

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.data.session.AppSession
import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.belumBermula
import com.zaie.cufukaifai.core.domain.model.perluAmaranFinalisasi
import com.zaie.cufukaifai.core.domain.model.pilihTahunLalai
import com.zaie.cufukaifai.core.domain.model.tarikhSahUntukResit
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import com.zaie.cufukaifai.core.domain.repository.KategoriRebatRepository
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import com.zaie.cufukaifai.core.domain.usecase.imbas.EkstrakTeksImejUseCase
import com.zaie.cufukaifai.core.domain.usecase.imbas.HasilImbasResit
import com.zaie.cufukaifai.core.domain.usecase.imbas.MedanResit
import com.zaie.cufukaifai.core.domain.usecase.resit.SimpanResitUseCase
import com.zaie.cufukaifai.core.util.ImageUtils
import com.zaie.cufukaifai.core.util.hitungEkspresi
import com.zaie.cufukaifai.core.util.tarikhHariIni
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import org.koin.core.annotation.KoinViewModel

data class TambahResitUiState(
    val vendor: String = "",
    val amaun: String = "",
    val tarikh: LocalDate? = null,
    val nota: String = "",
    val gambarUri: Uri? = null,
    val gambarNama: String? = null,
    val isSubmitting: Boolean = false,
    val error: UiText? = null,
    val selectedKategoriId: String? = null,
    val isRebat: Boolean = false,
    val tahunAktif: TahunTaksiran? = null,
    val senaraiKategori: List<KategoriPelepasan> = emptyList(),
    val senaraiRebat: List<KategoriRebat> = emptyList(),
    val isLoadingKategori: Boolean = false,
    val editResitId: String? = null,
    val existingGambarUrl: String? = null,
    val urlAsal: String? = null,

    // Image Compression
    val showCompressionDialog: Boolean = false,
    val pendingOriginalBytes: ByteArray? = null,
    val pendingCompressedBytes: ByteArray? = null,

    // Pengesanan Teks Imej (ML Kit)
    val isScanning: Boolean = false,
    val medanDariGambar: Set<String> = emptySet(),
    val mesejImbas: UiText? = null,
    val showImbasPreview: Boolean = false,
    val hasilImbasResit: HasilImbasResit? = null,
    val tagTerakhir: Map<MedanResit, List<Int>> = emptyMap(),
) {
    val tahunBelumBermula: Boolean
        get() = tahunAktif?.belumBermula() == true

    val perluAmaranFinalisasi: Boolean
        get() = tahunAktif?.perluAmaranFinalisasi() == true

    val ralatTarikh: UiText?
        get() {
            val t = tarikh ?: return null
            val tahun = tahunAktif ?: return null
            return if (!tahun.tarikhSahUntukResit(t)) {
                UiText.of(R.string.error_receipt_date_out_of_range, tahun.tahun)
            } else {
                null
            }
        }

    val isFormValid: Boolean
        get() = !tahunBelumBermula &&
                ralatTarikh == null &&
                vendor.isNotBlank() &&
                (amaun.hitungEkspresi().toDoubleOrNull() ?: 0.0) > 0.0 &&
                tarikh != null &&
                selectedKategoriId != null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as TambahResitUiState

        if (vendor != other.vendor) return false
        if (amaun != other.amaun) return false
        if (tarikh != other.tarikh) return false
        if (nota != other.nota) return false
        if (gambarUri != other.gambarUri) return false
        if (gambarNama != other.gambarNama) return false
        if (isSubmitting != other.isSubmitting) return false
        if (error != other.error) return false
        if (selectedKategoriId != other.selectedKategoriId) return false
        if (isRebat != other.isRebat) return false
        if (tahunAktif != other.tahunAktif) return false
        if (senaraiKategori != other.senaraiKategori) return false
        if (senaraiRebat != other.senaraiRebat) return false
        if (isLoadingKategori != other.isLoadingKategori) return false
        if (editResitId != other.editResitId) return false
        if (existingGambarUrl != other.existingGambarUrl) return false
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
        if (showImbasPreview != other.showImbasPreview) return false
        if (hasilImbasResit != other.hasilImbasResit) return false
        if (tagTerakhir != other.tagTerakhir) return false

        return true
    }

    override fun hashCode(): Int {
        var result = vendor.hashCode()
        result = 31 * result + amaun.hashCode()
        result = 31 * result + tarikh.hashCode()
        result = 31 * result + nota.hashCode()
        result = 31 * result + (gambarUri?.hashCode() ?: 0)
        result = 31 * result + (gambarNama?.hashCode() ?: 0)
        result = 31 * result + isSubmitting.hashCode()
        result = 31 * result + (error?.hashCode() ?: 0)
        result = 31 * result + (selectedKategoriId?.hashCode() ?: 0)
        result = 31 * result + isRebat.hashCode()
        result = 31 * result + (tahunAktif?.hashCode() ?: 0)
        result = 31 * result + senaraiKategori.hashCode()
        result = 31 * result + senaraiRebat.hashCode()
        result = 31 * result + isLoadingKategori.hashCode()
        result = 31 * result + (editResitId?.hashCode() ?: 0)
        result = 31 * result + (existingGambarUrl?.hashCode() ?: 0)
        result = 31 * result + (urlAsal?.hashCode() ?: 0)
        result = 31 * result + showCompressionDialog.hashCode()
        result = 31 * result + (pendingOriginalBytes?.contentHashCode() ?: 0)
        result = 31 * result + (pendingCompressedBytes?.contentHashCode() ?: 0)
        result = 31 * result + isScanning.hashCode()
        result = 31 * result + medanDariGambar.hashCode()
        result = 31 * result + (mesejImbas?.hashCode() ?: 0)
        result = 31 * result + showImbasPreview.hashCode()
        result = 31 * result + (hasilImbasResit?.hashCode() ?: 0)
        result = 31 * result + tagTerakhir.hashCode()
        return result
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@KoinViewModel
class TambahResitViewModel(
    private val simpanResitUseCase: SimpanResitUseCase,
    private val ekstrakTeksImejUseCase: EkstrakTeksImejUseCase,
    private val repository: ResitRepository,
    private val kategoriRepo: KategoriPelepasanRepository,
    private val rebatRepo: KategoriRebatRepository,
    private val tahunTaksiranRepo: TahunTaksiranRepository,
    private val appSession: AppSession,
    application: Application
) : AndroidViewModel(application) {

    val uiState: StateFlow<TambahResitUiState>
        field = MutableStateFlow(TambahResitUiState())

    private var scanJob: Job? = null

    init {
        muatKategori()
    }

    private fun muatKategori() {
        viewModelScope.launch {
            uiState.update { it.copy(isLoadingKategori = true) }

            combine(
                tahunTaksiranRepo.getTahunList(),
                appSession.tahunAktif
            ) { resTahun, sessionTahun ->
                if (resTahun is Resource.Success) {
                    val domainAktif = resTahun.data.find { it.id == sessionTahun?.id }
                        ?: resTahun.data.pilihTahunLalai()
                    if (domainAktif != sessionTahun) {
                        appSession.setTahunAktif(domainAktif)
                    }
                    if (uiState.value.editResitId == null) {
                        uiState.update { it.copy(tahunAktif = domainAktif) }
                    }
                    if (domainAktif != null) {
                        combine(
                            kategoriRepo.dapatkanMengikutTahun(domainAktif.id),
                            rebatRepo.getKategoriRebat(domainAktif.id)
                        ) { katRes, rebRes -> Pair(katRes, rebRes) }
                    } else {
                        flow {
                            emit(
                                Pair(
                                    Resource.Success(emptyList<KategoriPelepasan>()),
                                    Resource.Success(emptyList<KategoriRebat>())
                                )
                            )
                        }
                    }
                } else if (resTahun is Resource.Error) {
                    flow {
                        emit(
                            Pair(
                                Resource.Error(resTahun.error),
                                Resource.Success(emptyList())
                            )
                        )
                    }
                } else {
                    flow { emit(Pair(Resource.Loading(), Resource.Loading())) }
                }
            }.flatMapLatest { it }
                .collect { [katResource, rebResource] ->
                    when {
                        katResource is Resource.Success && rebResource is Resource.Success -> {
                            uiState.update {
                                it.copy(
                                    senaraiKategori = katResource.data.filter { k -> k.aktif },
                                    senaraiRebat = rebResource.data.filter { p -> p.aktif },
                                    isLoadingKategori = false
                                )
                            }
                        }

                        katResource is Resource.Error -> {
                            uiState.update {
                                it.copy(
                                    isLoadingKategori = false,
                                    error = katResource.error.toUiText()
                                )
                            }
                        }

                        rebResource is Resource.Error -> {
                            uiState.update {
                                it.copy(
                                    isLoadingKategori = false,
                                    error = rebResource.error.toUiText()
                                )
                            }
                        }

                        else -> {
                            uiState.update { it.copy(isLoadingKategori = true) }
                        }
                    }
                }
        }
    }

    fun muatResit(id: String) {
        viewModelScope.launch {
            repository.dapatkan(id).collect { resource ->
                when (resource) {
                    is Resource.Success -> {
                        resource.data?.let { resit ->
                            val tahunId = when {
                                resit.rebatId != null ->
                                    (rebatRepo.getKategoriRebatById(resit.rebatId!!) as? Resource.Success)?.data?.tahunId
                                resit.kategoriId != null ->
                                    (kategoriRepo.dapatkan(resit.kategoriId!!).first { it !is Resource.Loading } as? Resource.Success)?.data?.tahunId
                                else -> null
                            }
                            val tahunResit = tahunId?.let { id ->
                                (tahunTaksiranRepo.getTahunById(id) as? Resource.Success)?.data
                            }
                            uiState.update {
                                it.copy(
                                    editResitId = resit.id,
                                    vendor = resit.vendor ?: "",
                                    amaun = resit.amaun.toString(),
                                    tarikh = resit.tarikh,
                                    nota = resit.nota ?: "",
                                    selectedKategoriId = resit.kategoriId ?: resit.rebatId,
                                    isRebat = resit.rebatId != null,
                                    tahunAktif = tahunResit ?: it.tahunAktif,
                                    existingGambarUrl = resit.gambarUrl,
                                    urlAsal = resit.gambarUrl,
                                    gambarNama = resit.gambarUrl?.substringAfterLast("/")
                                )
                            }
                        }
                    }

                    is Resource.Error -> {
                        uiState.update { it.copy(error = resource.error.toUiText()) }
                    }

                    else -> {}
                }
            }
        }
    }

    fun setInitialKategori(kategoriId: String?, isRebat: Boolean = false) {
        if (!kategoriId.isNullOrBlank() && uiState.value.selectedKategoriId == null) {
            uiState.update { it.copy(selectedKategoriId = kategoriId, isRebat = isRebat) }
        }
    }

    fun setKategori(kategoriId: String, isRebat: Boolean) =
        uiState.update { it.copy(selectedKategoriId = kategoriId, isRebat = isRebat) }

    fun setVendor(value: String) =
        uiState.update { it.copy(vendor = value, medanDariGambar = it.medanDariGambar - "vendor") }

    fun setAmaun(value: String) =
        uiState.update { it.copy(amaun = value, medanDariGambar = it.medanDariGambar - "amaun") }

    fun setTarikh(value: LocalDate?) =
        uiState.update { it.copy(tarikh = value, medanDariGambar = it.medanDariGambar - "tarikh") }

    fun setNota(value: String) =
        uiState.update { it.copy(nota = value, medanDariGambar = it.medanDariGambar - "nota") }

    fun setGambar(uri: Uri?, nama: String?) {
        uiState.update {
            it.copy(
                gambarUri = uri,
                gambarNama = nama,
                hasilImbasResit = null,
                tagTerakhir = emptyMap(),
                showImbasPreview = uri != null,
                mesejImbas = null,
            )
        }
        if (uri != null) {
            imbasResitDariGambar(uri)
        }
    }

    private fun imbasResitDariGambar(uri: Uri) {
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            uiState.update { it.copy(isScanning = true, mesejImbas = null) }
            when (val res = ekstrakTeksImejUseCase.imbasResit(uri)) {
                is Resource.Success -> {
                    val hasil = res.data
                    uiState.update { state ->
                        state.copy(
                            isScanning = false,
                            hasilImbasResit = hasil,
                            tagTerakhir = hasil.tagAwal,
                            mesejImbas = if (hasil.blokTeks.isEmpty()) {
                                UiText.of(R.string.resit_imbas_tiada_teks_manual)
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
        if (state.hasilImbasResit != null) {
            uiState.update { it.copy(showImbasPreview = true) }
        } else if (state.gambarUri != null) {
            uiState.update { it.copy(showImbasPreview = true) }
            imbasResitDariGambar(state.gambarUri)
        }
    }

    fun tutupImbasPreview() {
        uiState.update { it.copy(showImbasPreview = false) }
    }

    fun terapkanHasilTag(
        vendor: String?,
        amaun: String?,
        tarikh: LocalDate?,
        nota: String?,
        tagDipilih: Map<MedanResit, List<Int>>,
    ) {
        uiState.update { state ->
            val medanBaru = state.medanDariGambar.toMutableSet()
            val vendorBaru = if (!vendor.isNullOrBlank()) {
                medanBaru.add("vendor")
                vendor
            } else {
                state.vendor
            }
            val amaunBaru = if (!amaun.isNullOrBlank()) {
                medanBaru.add("amaun")
                amaun
            } else {
                state.amaun
            }
            val tarikhBaru = if (tarikh != null) {
                medanBaru.add("tarikh")
                tarikh
            } else {
                state.tarikh
            }
            val notaBaru = if (!nota.isNullOrBlank()) {
                medanBaru.add("nota")
                nota
            } else {
                state.nota
            }
            state.copy(
                vendor = vendorBaru,
                amaun = amaunBaru,
                tarikh = tarikhBaru,
                nota = notaBaru,
                medanDariGambar = medanBaru,
                tagTerakhir = tagDipilih,
                showImbasPreview = false,
                mesejImbas = null,
            )
        }
    }

    fun clearGambar() {
        scanJob?.cancel()
        uiState.update {
            it.copy(
                gambarUri = null,
                gambarNama = null,
                existingGambarUrl = null,
                isScanning = false,
                medanDariGambar = emptySet(),
                mesejImbas = null,
                showImbasPreview = false,
                hasilImbasResit = null,
                tagTerakhir = emptyMap(),
            )
        }
    }

    fun clearError() =
        uiState.update { it.copy(error = null) }

    fun clearForm() {
        scanJob?.cancel()
        uiState.update {
            TambahResitUiState(
                tahunAktif = it.tahunAktif,
                senaraiKategori = it.senaraiKategori,
                senaraiRebat = it.senaraiRebat
            )
        }
    }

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
        if (state.tahunBelumBermula) {
            val tahun = state.tahunAktif?.tahun
            uiState.update {
                it.copy(
                    error = if (tahun != null) {
                        UiText.of(R.string.error_receipt_year_not_started, tahun)
                    } else {
                        UiText.of(R.string.resit_ralat_tahun_belum_mula)
                    }
                )
            }
            return
        }
        if (!state.isFormValid || state.isSubmitting) return
        uiState.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            val uri = state.gambarUri
            if (uri == null) {
                simpanData(null, onSuccess)
                return@launch
            }
            val resolver = getApplication<Application>().contentResolver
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
        val kategoriId = state.selectedKategoriId ?: return

        uiState.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            val result = simpanResitUseCase(
                editResitId = state.editResitId,
                kategoriId = kategoriId,
                isRebat = state.isRebat,
                tarikh = state.tarikh ?: tarikhHariIni(),
                amaun = state.amaun.hitungEkspresi().toDoubleOrNull() ?: 0.0,
                vendor = state.vendor,
                nota = state.nota,
                gambarNama = state.gambarNama,
                bytes = bytes,
                existingGambarUrl = state.existingGambarUrl,
                urlAsal = state.urlAsal
            )

            uiState.update { it.copy(isSubmitting = false) }

            if (result is Resource.Success) {
                onSuccess()
            } else if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.toUiText()) }
            }
        }
    }
}
