package com.zaie.cufukaifai.feature.tetapan.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.data.session.AppSession
import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.bolehPratontonTahunAkanDatang
import com.zaie.cufukaifai.core.domain.model.pilihTahunLalai
import com.zaie.cufukaifai.core.domain.model.sudahBermula
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import com.zaie.cufukaifai.core.domain.repository.KategoriRebatRepository
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import com.zaie.cufukaifai.core.util.sekarang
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
    private val resitRepository: ResitRepository,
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
            tahunRepository.getTahunList().collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val senaraiTahun = result.data.sortedByDescending { it.tahun }
                        val semasaId = uiState.value.selectedTahunId
                        val domainAktif = senaraiTahun.find { it.id == semasaId }
                            ?: senaraiTahun.find { it.id == appSession.tahunAktif.value?.id }
                            ?: senaraiTahun.pilihTahunLalai()

                        val berubahPilihan = domainAktif?.id != semasaId
                        uiState.update {
                            it.copy(
                                tahunList = senaraiTahun,
                                selectedTahunId = domainAktif?.id
                            )
                        }

                        val tId = domainAktif?.id
                        if (tId != null && berubahPilihan) {
                            muatKategori(tId)
                            muatRebat(tId)
                        } else if (tId == null) {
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
        val domain = uiState.value.tahunList.find { it.id == tahunId } ?: return
        uiState.update { it.copy(selectedTahunId = tahunId) }
        muatKategori(tahunId)
        muatRebat(tahunId)
        if (domain.sudahBermula() || bolehPratontonTahunAkanDatang()) {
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

    private fun sekatJikaDikunci(): Boolean {
        val tahun = uiState.value.tahunList.find { it.id == uiState.value.selectedTahunId }
        if (tahun != null && tahun.status != TahunStatus.DRAFT) {
            uiState.update { it.copy(error = "Tahun ${tahun.tahun} telah difinalisasi/diarkibkan dan tidak boleh diubah.") }
            return true
        }
        return false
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
        if (sekatJikaDikunci()) return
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
        if (sekatJikaDikunci()) return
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
        if (sekatJikaDikunci()) return
        val keTahunId = uiState.value.selectedTahunId ?: return
        uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val sediaAdaKat = uiState.value.kategoriList
                .map { "${it.kod.uppercase()}|${it.nama.lowercase()}" }
                .toSet()
            val sediaAdaRebat = uiState.value.rebatList
                .map { it.nama.lowercase() }
                .toSet()

            var ralatPertama: String? = null

            // Salin Pelepasan
            when (val resultPelepasan = repository.dapatkanMengikutTahun(dariTahunId)
                .first { it !is Resource.Loading }) {
                is Resource.Success -> {
                    val senaraiBaru = resultPelepasan.data
                        .filter { "${it.kod.uppercase()}|${it.nama.lowercase()}" !in sediaAdaKat }
                        .map { kat ->
                            kat.copy(id = "", tahunId = keTahunId, createdAt = sekarang())
                        }
                    if (senaraiBaru.isNotEmpty()) {
                        val simpanKat = repository.tambahBanyak(senaraiBaru)
                        if (simpanKat is Resource.Error) {
                            ralatPertama = simpanKat.error.asString()
                        }
                    }
                }

                is Resource.Error -> {
                    ralatPertama = resultPelepasan.error.asString()
                }

                is Resource.Loading -> Unit
            }

            // Salin Rebat
            when (val resultRebat = rebatRepository.getKategoriRebat(dariTahunId)
                .first { it !is Resource.Loading }) {
                is Resource.Success -> {
                    val senaraiBaru = resultRebat.data
                        .filter { it.nama.lowercase() !in sediaAdaRebat }
                        .map { peng ->
                            peng.copy(id = "", tahunId = keTahunId)
                        }
                    if (senaraiBaru.isNotEmpty()) {
                        val simpanRebat = rebatRepository.tambahBanyak(senaraiBaru)
                        if (simpanRebat is Resource.Error && ralatPertama == null) {
                            ralatPertama = simpanRebat.error.asString()
                        }
                    }
                }

                is Resource.Error -> {
                    if (ralatPertama == null) {
                        ralatPertama = resultRebat.error.asString()
                    }
                }

                is Resource.Loading -> Unit
            }

            if (ralatPertama != null) {
                uiState.update { it.copy(isLoading = false, error = ralatPertama) }
            }

            muatKategori(keTahunId)
            muatRebat(keTahunId)
            muatSejarahKategori()
        }
    }

    fun kemaskiniRebat(rebat: KategoriRebat) {
        if (sekatJikaDikunci()) return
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
        if (sekatJikaDikunci()) return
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
        if (sekatJikaDikunci()) return
        val tId = uiState.value.selectedTahunId
        viewModelScope.launch {
            val resitRes = resitRepository.dapatkanSemuaRebat(id).first { it !is Resource.Loading }
            if (resitRes is Resource.Success) {
                resitRes.data.mapNotNull { it.gambarUrl }.forEach { resitRepository.padamFail(it) }
            }
            val result = rebatRepository.padam(id)
            if (result is Resource.Success && tId != null) {
                muatRebat(tId)
            }
        }
    }

    fun kemaskiniKategori(kategori: KategoriPelepasan) {
        if (sekatJikaDikunci()) return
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
        if (sekatJikaDikunci()) return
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
        if (sekatJikaDikunci()) return
        val tId = uiState.value.selectedTahunId
        viewModelScope.launch {
            val resitRes = resitRepository.dapatkanSemua(id).first { it !is Resource.Loading }
            if (resitRes is Resource.Success) {
                resitRes.data.mapNotNull { it.gambarUrl }.forEach { resitRepository.padamFail(it) }
            }
            val result = repository.padam(id)
            if (result is Resource.Success && tId != null) {
                muatKategori(tId)
            }
        }
    }

    fun clearError() = uiState.update { it.copy(error = null) }
}
