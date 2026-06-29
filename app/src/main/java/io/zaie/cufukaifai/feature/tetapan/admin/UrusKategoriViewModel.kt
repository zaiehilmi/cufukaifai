package io.zaie.cufukaifai.feature.tetapan.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.data.session.AppSession
import io.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import io.zaie.cufukaifai.core.domain.model.KategoriRebat
import io.zaie.cufukaifai.core.domain.model.TahunTaksiran
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import io.zaie.cufukaifai.core.domain.repository.KategoriRebatRepository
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
    val rebatList: List<KategoriRebat> = emptyList(),
    val tahunList: List<TahunTaksiran> = emptyList(),
    val sejarahKategori: Map<String, List<KategoriPelepasan>> = emptyMap(),
    val selectedTahunId: String? = null,
    val filterAktif: Boolean? = null,
    val error: String? = null,
    val isSuccess: Boolean = false,
)

@KoinViewModel
class UrusKategoriViewModel(
    private val repository: KategoriPelepasanRepository,
    private val rebatRepository: KategoriRebatRepository,
    private val tahunRepository: TahunTaksiranRepository,
    private val appSession: AppSession
) : ViewModel() {

    var scrollIndex = 0
    var scrollOffset = 0

    val uiState: StateFlow<UrusKategoriUiState>
        field = MutableStateFlow(UrusKategoriUiState())

    init {
        muatTahun()
        muatSejarahKategori()
    }

    fun muatSejarahKategori() {
        viewModelScope.launch {
            repository.dapatkanSemua().collect { result ->
                if (result is Resource.Success) {
                    val sejarah = result.data.groupBy { it.kod }
                    uiState.update { it.copy(sejarahKategori = sejarah) }
                }
            }
        }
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
                            muatRebat(tId)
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

    private var muatRebatJob: Job? = null

    fun muatRebat(tahunId: String) {
        muatRebatJob?.cancel()
        uiState.update { it.copy(isLoading = true) }
        muatRebatJob = viewModelScope.launch {
            rebatRepository.getKategoriRebat(tahunId).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                rebatList = result.data
                            )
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
                        uiState.update { it.copy(isLoading = true) }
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
                kod = kod.uppercase().trim(),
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

    fun tambahRebat(
        nama: String,
        deskripsi: String,
        tahunId: String? = null
    ) {
        val tId = tahunId ?: uiState.value.selectedTahunId ?: return
        viewModelScope.launch {
            val rebat = KategoriRebat(
                id = "",
                tahunId = tId,
                nama = nama,
                aktif = true,
                susunan = uiState.value.rebatList.size + 1,
                deskripsiRingkas = deskripsi
            )
            val result = rebatRepository.tambah(rebat)
            if (result is Resource.Success) {
                muatRebat(tId)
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

            // Salin Rebat
            val resultRebat = rebatRepository.getKategoriRebat(dariTahunId)
                .first { it !is Resource.Loading }

            if (resultRebat is Resource.Success) {
                val senaraiBaru = resultRebat.data.map { peng ->
                    peng.copy(id = "", tahunId = keTahunId)
                }
                if (senaraiBaru.isNotEmpty()) {
                    rebatRepository.tambahBanyak(senaraiBaru)
                }
            }

            muatKategori(keTahunId)
            muatRebat(keTahunId)
        }
    }

    fun kemaskiniRebat(rebat: KategoriRebat) {
        viewModelScope.launch {
            uiState.update { it.copy(updatingIds = it.updatingIds + rebat.id) }
            val result = rebatRepository.kemaskini(rebat)
            if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.asString()) }
            }
            uiState.update { it.copy(updatingIds = it.updatingIds - rebat.id) }
        }
    }

    fun toggleAktifRebat(rebat: KategoriRebat) {
        viewModelScope.launch {
            uiState.update { it.copy(updatingIds = it.updatingIds + rebat.id) }
            val updated = rebat.copy(aktif = !rebat.aktif)
            val result = rebatRepository.kemaskini(updated)
            if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.asString()) }
            }
            uiState.update { it.copy(updatingIds = it.updatingIds - rebat.id) }
        }
    }

    fun padamRebat(id: String) {
        val tId = uiState.value.selectedTahunId
        viewModelScope.launch {
            val result = rebatRepository.padam(id)
            if (result is Resource.Success && tId != null) {
                muatRebat(tId)
            }
        }
    }

    fun kemaskiniKategori(kategori: KategoriPelepasan) {
        viewModelScope.launch {
            uiState.update { it.copy(updatingIds = it.updatingIds + kategori.id) }
            val cleanedKategori = kategori.copy(
                kod = kategori.kod.uppercase().trim(),
            )
            val result = repository.kemaskini(cleanedKategori)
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
