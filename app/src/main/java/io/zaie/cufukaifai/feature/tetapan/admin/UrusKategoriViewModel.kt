package io.zaie.cufukaifai.feature.tetapan.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.data.session.AppSession
import io.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import io.zaie.cufukaifai.core.domain.model.KategoriPengecualian
import io.zaie.cufukaifai.core.domain.model.TahunTaksiran
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import io.zaie.cufukaifai.core.domain.repository.KategoriPengecualianRepository
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import io.zaie.cufukaifai.core.util.sekarang
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class UrusKategoriUiState(
    val isLoading: Boolean = true,
    val updatingIds: Set<String> = emptySet(),
    val kategoriList: List<KategoriPelepasan> = emptyList(),
    val pengecualianList: List<KategoriPengecualian> = emptyList(),
    val tahunList: List<TahunTaksiran> = emptyList(),
    val selectedTahunId: String? = null,
    val filterAktif: Boolean? = null,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val sejarahKategori: Map<String, List<String>> = emptyMap(), // Map<kod, list of tahun_id>
    val sejarahPengecualian: Map<String, List<String>> = emptyMap() // Map<nama, list of tahun_id>
)

@KoinViewModel
class UrusKategoriViewModel(
    private val repository: KategoriPelepasanRepository,
    private val pengecualianRepository: KategoriPengecualianRepository,
    private val tahunRepository: TahunTaksiranRepository,
    private val appSession: AppSession
) : ViewModel() {

    val uiState: StateFlow<UrusKategoriUiState>
        field = MutableStateFlow(UrusKategoriUiState())

    init {
        muatTahun()
    }

    fun muatTahun() {
        viewModelScope.launch {
            combine(
                tahunRepository.getTahunList(),
                appSession.tahunAktif
            ) { result, sessionTahun ->
                Pair(result, sessionTahun)
            }.collect { (result, sessionTahun) ->
                when (result) {
                    is Resource.Success -> {
                        val senaraiTahun = result.data.sortedByDescending { it.tahun }

                        // Priority: Session (jika valid) > Default (latest)
                        val domainAktif = result.data.find { it.id == sessionTahun?.id }
                            ?: result.data.firstOrNull()

                        // Sync session jika berbeza
                        if (domainAktif != sessionTahun) {
                            appSession.setTahunAktif(domainAktif)
                        }

                        uiState.update {
                            it.copy(
                                tahunList = senaraiTahun,
                                selectedTahunId = domainAktif?.id
                            )
                        }

                        val tId = domainAktif?.id
                        if (tId != null) {
                            muatKategori(tId)
                            muatPengecualian(tId)
                        } else {
                            uiState.update { it.copy(isLoading = false) }
                        }
                    }

                    is Resource.Error -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                error = result.error.asString()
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

    fun pilihTahun(tahunId: String) {
        val domain = uiState.value.tahunList.find { it.id == tahunId }
        if (domain != null) {
            appSession.setTahunAktif(domain)
        }
    }

    private var muatKategoriJob: Job? = null

    fun muatKategori(tahunId: String) {
        muatKategoriJob?.cancel()
        uiState.update { it.copy(isLoading = true) }
        muatKategoriJob = viewModelScope.launch {
            repository.dapatkanMengikutTahun(tahunId).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        uiState.update { it.copy(isLoading = false, kategoriList = result.data) }
                        // Muat sejarah untuk semua kategori yang ada
                        result.data.forEach { muatSejarah(it.kod) }
                    }

                    is Resource.Error -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                error = result.error.asString()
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

    fun muatSejarah(kod: String) {
        viewModelScope.launch {
            repository.dapatkanSejarah(kod).collect { result ->
                if (result is Resource.Success) {
                    val tahunIds = result.data.map { it.tahunId }
                    uiState.update { state ->
                        state.copy(
                            sejarahKategori = state.sejarahKategori + (kod to tahunIds)
                        )
                    }
                }
            }
        }
    }

    private var muatPengecualianJob: Job? = null

    fun muatPengecualian(tahunId: String) {
        muatPengecualianJob?.cancel()
        uiState.update { it.copy(isLoading = true) }
        muatPengecualianJob = viewModelScope.launch {
            pengecualianRepository.getKategoriPengecualian(tahunId).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                pengecualianList = result.data
                            )
                        }
                        result.data.forEach { muatSejarahPengecualian(it.nama) }
                    }

                    is Resource.Error -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                error = result.error.asString()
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

    fun muatSejarahPengecualian(nama: String) {
        viewModelScope.launch {
            pengecualianRepository.dapatkanSejarah(nama).collect { result ->
                if (result is Resource.Success) {
                    val tahunIds = result.data.map { it.tahunId }
                    uiState.update { state ->
                        state.copy(
                            sejarahPengecualian = state.sejarahPengecualian + (nama to tahunIds)
                        )
                    }
                }
            }
        }
    }

    fun muatSemuaKategori() {
        // Kekalkan untuk backward compatibility atau kegunaan lain jika perlu
        uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            repository.dapatkanSemua().collect { result ->
                if (result is Resource.Success) {
                    uiState.update { it.copy(isLoading = false, kategoriList = result.data) }
                }
            }
        }
    }

    fun setFilterAktif(aktif: Boolean?) {
        uiState.update { it.copy(filterAktif = aktif) }
    }

    fun tambahKategori(
        nama: String,
        kod: String,
        had: Double,
        deskripsi: String,
        contohItem: List<String> = emptyList(),
        isAutoClaim: Boolean = false,
        tahunId: String? = null
    ) {
        val tId = tahunId ?: uiState.value.selectedTahunId ?: return
        viewModelScope.launch {
            val kategori = KategoriPelepasan(
                id = "",
                tahunId = tId,
                kod = kod,
                nama = nama,
                hadMaksimum = had,
                aktif = true,
                isAutoClaim = isAutoClaim,
                susunan = uiState.value.kategoriList.size + 1,
                deskripsiRingkas = deskripsi,
                contohItem = contohItem,
                createdAt = sekarang()
            )
            val result = repository.tambah(kategori)
            if (result is Resource.Success) {
                muatKategori(tId)
            } else if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.asString()) }
            }
        }
    }

    fun tambahPengecualian(
        nama: String,
        deskripsi: String,
        tahunId: String? = null
    ) {
        val tId = tahunId ?: uiState.value.selectedTahunId ?: return
        viewModelScope.launch {
            val pengecualian = KategoriPengecualian(
                id = "",
                tahunId = tId,
                nama = nama,
                aktif = true,
                susunan = uiState.value.pengecualianList.size + 1,
                deskripsiRingkas = deskripsi
            )
            val result = pengecualianRepository.tambah(pengecualian)
            if (result is Resource.Success) {
                muatPengecualian(tId)
            } else if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.asString()) }
            }
        }
    }

    fun salinKategoriDariTahun(dariTahunId: String) {
        val keTahunId = uiState.value.selectedTahunId ?: return
        uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            // Salin Pelepasan
            val resultPelepasan = repository.dapatkanMengikutTahun(dariTahunId)
                .first { it !is Resource.Loading }

            if (resultPelepasan is Resource.Success) {
                val senaraiBaru = resultPelepasan.data.map { kat ->
                    kat.copy(id = "", tahunId = keTahunId, createdAt = sekarang())
                }
                if (senaraiBaru.isNotEmpty()) {
                    repository.tambahBanyak(senaraiBaru)
                }
            }

            // Salin Pengecualian
            val resultPengecualian = pengecualianRepository.getKategoriPengecualian(dariTahunId)
                .first { it !is Resource.Loading }

            if (resultPengecualian is Resource.Success) {
                val senaraiBaru = resultPengecualian.data.map { peng ->
                    peng.copy(id = "", tahunId = keTahunId)
                }
                if (senaraiBaru.isNotEmpty()) {
                    pengecualianRepository.tambahBanyak(senaraiBaru)
                }
            }

            muatKategori(keTahunId)
            muatPengecualian(keTahunId)
        }
    }

    fun kemaskiniPengecualian(pengecualian: KategoriPengecualian) {
        viewModelScope.launch {
            uiState.update { it.copy(updatingIds = it.updatingIds + pengecualian.id) }
            val result = pengecualianRepository.kemaskini(pengecualian)
            if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.asString()) }
            }
            uiState.update { it.copy(updatingIds = it.updatingIds - pengecualian.id) }
        }
    }

    fun toggleAktifPengecualian(pengecualian: KategoriPengecualian) {
        viewModelScope.launch {
            uiState.update { it.copy(updatingIds = it.updatingIds + pengecualian.id) }
            val updated = pengecualian.copy(aktif = !pengecualian.aktif)
            val result = pengecualianRepository.kemaskini(updated)
            if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.asString()) }
            }
            uiState.update { it.copy(updatingIds = it.updatingIds - pengecualian.id) }
        }
    }

    fun padamPengecualian(id: String) {
        val tId = uiState.value.selectedTahunId
        viewModelScope.launch {
            val result = pengecualianRepository.padam(id)
            if (result is Resource.Success && tId != null) {
                muatPengecualian(tId)
            }
        }
    }

    fun kemaskiniKategori(kategori: KategoriPelepasan) {
        viewModelScope.launch {
            uiState.update { it.copy(updatingIds = it.updatingIds + kategori.id) }
            val result = repository.kemaskini(kategori)
            if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.asString()) }
            }
            uiState.update { it.copy(updatingIds = it.updatingIds - kategori.id) }
        }
    }

    fun toggleAktif(kategori: KategoriPelepasan) {
        viewModelScope.launch {
            uiState.update { it.copy(updatingIds = it.updatingIds + kategori.id) }
            val updated = kategori.copy(aktif = !kategori.aktif)
            val result = repository.kemaskini(updated)
            if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.asString()) }
            }
            uiState.update { it.copy(updatingIds = it.updatingIds - kategori.id) }
        }
    }

    fun padamKategori(id: String) {
        val tId = uiState.value.selectedTahunId
        viewModelScope.launch {
            val result = repository.padam(id)
            if (result is Resource.Success && tId != null) {
                muatKategori(tId)
            }
        }
    }

    fun clearError() = uiState.update { it.copy(error = null) }
}
