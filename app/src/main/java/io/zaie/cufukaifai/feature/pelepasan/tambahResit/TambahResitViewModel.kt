package io.zaie.cufukaifai.feature.pelepasan.tambahResit

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.data.session.AppSession
import io.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import io.zaie.cufukaifai.core.domain.model.KategoriRebat
import io.zaie.cufukaifai.core.domain.model.Resit
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import io.zaie.cufukaifai.core.domain.repository.KategoriRebatRepository
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import io.zaie.cufukaifai.core.util.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class TambahResitUiState(
    val vendor: String = "",
    val amaun: String = "",
    val tarikh: String = "",
    val nota: String = "",
    val gambarUri: Uri? = null,
    val gambarNama: String? = null,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val selectedKategoriId: String? = null,
    val isRebat: Boolean = false,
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
) {
    val isFormValid: Boolean
        get() = vendor.isNotBlank() &&
                amaun.isNotBlank() &&
                tarikh.isNotBlank() &&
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
        result = 31 * result + senaraiKategori.hashCode()
        result = 31 * result + senaraiRebat.hashCode()
        result = 31 * result + isLoadingKategori.hashCode()
        result = 31 * result + (editResitId?.hashCode() ?: 0)
        result = 31 * result + (existingGambarUrl?.hashCode() ?: 0)
        result = 31 * result + (urlAsal?.hashCode() ?: 0)
        result = 31 * result + showCompressionDialog.hashCode()
        result = 31 * result + (pendingOriginalBytes?.contentHashCode() ?: 0)
        result = 31 * result + (pendingCompressedBytes?.contentHashCode() ?: 0)
        return result
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@KoinViewModel
class TambahResitViewModel(
    private val repository: ResitRepository,
    private val kategoriRepo: KategoriPelepasanRepository,
    private val rebatRepo: KategoriRebatRepository,
    private val tahunTaksiranRepo: TahunTaksiranRepository,
    private val appSession: AppSession,
    application: Application
) : AndroidViewModel(application) {

    val uiState: StateFlow<TambahResitUiState>
        field = MutableStateFlow(TambahResitUiState())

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
                        ?: resTahun.data.firstOrNull()
                    if (domainAktif != sessionTahun) {
                        appSession.setTahunAktif(domainAktif)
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
                .collect { (katResource, rebResource) ->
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
                                    error = katResource.error.asString()
                                )
                            }
                        }

                        rebResource is Resource.Error -> {
                            uiState.update {
                                it.copy(
                                    isLoadingKategori = false,
                                    error = rebResource.error.asString()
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
                            uiState.update {
                                it.copy(
                                    editResitId = resit.id,
                                    vendor = resit.vendor ?: "",
                                    amaun = resit.amaun.toString(),
                                    tarikh = resit.tarikh.keStringTarikh(),
                                    nota = resit.nota ?: "",
                                    selectedKategoriId = resit.kategoriId ?: resit.rebatId,
                                    isRebat = resit.rebatId != null,
                                    existingGambarUrl = resit.gambarUrl,
                                    urlAsal = resit.gambarUrl,
                                    gambarNama = resit.gambarUrl?.substringAfterLast("/")
                                )
                            }
                        }
                    }

                    is Resource.Error -> {
                        uiState.update { it.copy(error = resource.error.asString()) }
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
        uiState.update { it.copy(vendor = value) }

    fun setAmaun(value: String) =
        uiState.update { it.copy(amaun = value) }

    fun setTarikh(value: String) =
        uiState.update { it.copy(tarikh = value) }

    fun setNota(value: String) =
        uiState.update { it.copy(nota = value) }

    fun setGambar(uri: Uri?, nama: String?) =
        uiState.update { it.copy(gambarUri = uri, gambarNama = nama) }

    fun clearGambar() =
        uiState.update { it.copy(gambarUri = null, gambarNama = null, existingGambarUrl = null) }

    fun clearError() =
        uiState.update { it.copy(error = null) }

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
        if (!state.isFormValid) return

        viewModelScope.launch {
            state.gambarUri?.let { uri ->
                val bytes = getApplication<Application>().contentResolver.openInputStream(uri)
                    ?.use { it.readBytes() }

                val mimeType = getApplication<Application>().contentResolver.getType(uri)
                val isImage = mimeType?.startsWith("image/") ?: true

                if (bytes != null && ImageUtils.isMoreThanMb(bytes) && isImage) {
                    val compressed = ImageUtils.compressImage(bytes)
                    uiState.update {
                        it.copy(
                            showCompressionDialog = true,
                            pendingOriginalBytes = bytes,
                            pendingCompressedBytes = compressed
                        )
                    }
                } else {
                    simpanData(bytes, onSuccess)
                }
            } ?: run {
                simpanData(null, onSuccess)
            }
        }
    }

    private fun simpanData(bytes: ByteArray?, onSuccess: () -> Unit) {
        val state = uiState.value
        val kategoriId = state.selectedKategoriId ?: return

        uiState.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            var gambarUrl: String? = state.existingGambarUrl

            // 1. Upload gambar jika ada yang BARU
            bytes?.let { b ->
                val tarikhObj = state.tarikh.keLocalDate()
                val uploadResult = repository.muatNaikFail(
                    tahun = tarikhObj.year,
                    vendor = state.vendor,
                    namaFail = state.gambarNama ?: "resit.jpg",
                    bytes = b
                )
                when (uploadResult) {
                    is Resource.Success -> {
                        gambarUrl = uploadResult.data
                    }

                    is Resource.Error -> {
                        uiState.update {
                            it.copy(
                                isSubmitting = false,
                                error = "Gagal memuat naik gambar: ${uploadResult.error.asString()}"
                            )
                        }
                        return@launch
                    }

                    else -> {
                        Log.w("ViewModel", "Status muat naik tidak diketahui")
                    }
                }
            }

            // 2. Simpan resit (Tambah atau Kemaskini)
            val resit = Resit(
                id = state.editResitId ?: "",
                kategoriId = if (state.isRebat) null else kategoriId,
                rebatId = if (state.isRebat) kategoriId else null,
                tarikh = state.tarikh.keLocalDate(),
                amaun = state.amaun.hitungEkspresi().toDoubleOrNull() ?: 0.0,
                vendor = state.vendor,
                nota = state.nota,
                gambarUrl = gambarUrl,
                createdAt = sekarang()
            )

            val result = if (state.editResitId != null) {
                repository.kemaskini(resit)
            } else {
                repository.tambah(resit)
            }

            uiState.update { it.copy(isSubmitting = false) }

            if (result is Resource.Success) {
                // Padam gambar lama jika ada gambar baru atau gambar dikosongkan
                state.urlAsal?.let { urlLama ->
                    if (urlLama != gambarUrl) {
                        repository.padamFail(urlLama)
                    }
                }
                onSuccess()
            } else if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.asString()) }
            }
        }
    }
}
