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
import io.zaie.cufukaifai.core.util.hitungEkspresi
import io.zaie.cufukaifai.core.util.keLocalDate
import io.zaie.cufukaifai.core.util.keStringTarikh
import io.zaie.cufukaifai.core.util.sekarang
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
) {
    val isFormValid: Boolean
        get() = vendor.isNotBlank() &&
                amaun.isNotBlank() &&
                tarikh.isNotBlank() &&
                selectedKategoriId != null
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

    fun setInitialKategori(kategoriId: String?) {
        if (!kategoriId.isNullOrBlank() && uiState.value.selectedKategoriId == null) {
            uiState.update { it.copy(selectedKategoriId = kategoriId) }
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

    fun submit(onSuccess: () -> Unit) {
        val state = uiState.value
        val kategoriId = state.selectedKategoriId ?: return
        if (!state.isFormValid) return

        uiState.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            var gambarUrl: String? = state.existingGambarUrl

            // 1. Upload gambar jika ada yang BARU
            state.gambarUri?.let { uri ->
                val bytes = getApplication<Application>().contentResolver.openInputStream(uri)
                    ?.use { it.readBytes() }
                if (bytes != null) {
                    val tarikhObj = state.tarikh.keLocalDate()
                    val uploadResult = repository.muatNaikFail(
                        tahun = tarikhObj.year,
                        vendor = state.vendor,
                        namaFail = state.gambarNama ?: "resit.jpg",
                        bytes = bytes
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
