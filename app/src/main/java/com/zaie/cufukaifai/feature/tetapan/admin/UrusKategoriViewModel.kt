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
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.util.sekarang
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

fun KategoriPelepasan.kunciSalin(): String =
    "${kod.uppercase().trim()}|${nama.lowercase().trim()}"

fun KategoriRebat.kunciSalin(): String =
    nama.lowercase().trim()

data class SalinKategoriUiState(
    val showSheet: Boolean = false,
    val dariTahunId: String? = null,
    val isLoadingSumber: Boolean = false,
    val isSubmitting: Boolean = false,
    val sumberKategori: List<KategoriPelepasan> = emptyList(),
    val sumberRebat: List<KategoriRebat> = emptyList(),
    val selectedKategoriIds: Set<String> = emptySet(),
    val selectedRebatIds: Set<String> = emptySet(),
)

data class UrusKategoriUiState(
    val isLoading: Boolean = true,
    val updatingIds: Set<String> = emptySet(),
    val kategoriList: List<KategoriPelepasan> = emptyList(),
    val rebatList: List<KategoriRebat> = emptyList(),
    val tahunList: List<TahunTaksiran> = emptyList(),
    val sejarahKategori: Map<String, List<KategoriPelepasan>> = emptyMap(),
    val selectedTahunId: String? = null,
    val filterAktif: Boolean? = null,
    val salinState: SalinKategoriUiState = SalinKategoriUiState(),
    val error: UiText? = null,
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

    private var pendingInitialTahunId: String? = null

    fun setTahunAwal(tahunId: String) {
        if (uiState.value.tahunList.any { it.id == tahunId }) {
            pendingInitialTahunId = null
            if (uiState.value.selectedTahunId != tahunId) {
                pilihTahun(tahunId)
            }
        } else {
            pendingInitialTahunId = tahunId
        }
    }

    fun muatTahun() {
        viewModelScope.launch {
            tahunRepository.getTahunList().collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val senaraiTahun = result.data.sortedByDescending { it.tahun }
                        val semasaId = uiState.value.selectedTahunId
                        val sasaranAwal = pendingInitialTahunId?.let { id ->
                            senaraiTahun.find { it.id == id }
                        }
                        if (sasaranAwal != null) {
                            pendingInitialTahunId = null
                        }
                        val domainAktif = sasaranAwal
                            ?: senaraiTahun.find { it.id == semasaId }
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
                                error = result.error.toUiText()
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
                                error = result.error.toUiText()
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
                                error = result.error.toUiText()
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
            uiState.update { it.copy(error = UiText.of(R.string.admin_tahun_dikunci, tahun.tahun)) }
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
                uiState.update { it.copy(error = result.error.toUiText()) }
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
                uiState.update { it.copy(error = result.error.toUiText()) }
            }
        }
    }

    private var muatSumberSalinJob: Job? = null

    fun bukaSheetSalin() {
        if (sekatJikaDikunci()) return
        val dariTahunId = uiState.value.tahunList
            .firstOrNull { it.id != uiState.value.selectedTahunId }
            ?.id ?: return
        uiState.update {
            it.copy(
                salinState = SalinKategoriUiState(
                    showSheet = true,
                    dariTahunId = dariTahunId,
                    isLoadingSumber = true,
                )
            )
        }
        pilihTahunSumberSalin(dariTahunId)
    }

    fun tutupSheetSalin() {
        muatSumberSalinJob?.cancel()
        uiState.update { it.copy(salinState = SalinKategoriUiState()) }
    }

    fun pilihTahunSumberSalin(dariTahunId: String) {
        muatSumberSalinJob?.cancel()
        uiState.update {
            it.copy(
                salinState = it.salinState.copy(
                    dariTahunId = dariTahunId,
                    isLoadingSumber = true,
                    sumberKategori = emptyList(),
                    sumberRebat = emptyList(),
                    selectedKategoriIds = emptySet(),
                    selectedRebatIds = emptySet(),
                )
            )
        }
        muatSumberSalinJob = viewModelScope.launch {
            val katRes = repository.dapatkanMengikutTahun(dariTahunId)
                .first { it !is Resource.Loading }
            val rebRes = rebatRepository.getKategoriRebat(dariTahunId)
                .first { it !is Resource.Loading }

            val ralat = (katRes as? Resource.Error)?.error?.toUiText()
                ?: (rebRes as? Resource.Error)?.error?.toUiText()
            if (ralat != null) {
                uiState.update {
                    it.copy(
                        error = ralat,
                        salinState = it.salinState.copy(isLoadingSumber = false),
                    )
                }
                return@launch
            }

            val katList = (katRes as? Resource.Success)?.data.orEmpty().sortedBy { it.susunan }
            val rebList = (rebRes as? Resource.Success)?.data.orEmpty().sortedBy { it.susunan }
            val sediaAdaKat = uiState.value.kategoriList.map { it.kunciSalin() }.toSet()
            val sediaAdaRebat = uiState.value.rebatList.map { it.kunciSalin() }.toSet()

            val preKat = katList.filter { it.kunciSalin() !in sediaAdaKat }.map { it.id }.toSet()
            val preReb = rebList.filter { it.kunciSalin() !in sediaAdaRebat }.map { it.id }.toSet()

            uiState.update {
                it.copy(
                    salinState = it.salinState.copy(
                        isLoadingSumber = false,
                        sumberKategori = katList,
                        sumberRebat = rebList,
                        selectedKategoriIds = preKat,
                        selectedRebatIds = preReb,
                    )
                )
            }
        }
    }

    fun togolPilihanSalinKategori(id: String) {
        uiState.update { state ->
            val current = state.salinState.selectedKategoriIds
            val updated = if (id in current) current - id else current + id
            state.copy(salinState = state.salinState.copy(selectedKategoriIds = updated))
        }
    }

    fun togolPilihanSalinRebat(id: String) {
        uiState.update { state ->
            val current = state.salinState.selectedRebatIds
            val updated = if (id in current) current - id else current + id
            state.copy(salinState = state.salinState.copy(selectedRebatIds = updated))
        }
    }

    fun togolPilihSemuaSalin() {
        uiState.update { state ->
            val sediaAdaKat = state.kategoriList.map { it.kunciSalin() }.toSet()
            val sediaAdaRebat = state.rebatList.map { it.kunciSalin() }.toSet()
            val bolehKat = state.salinState.sumberKategori
                .filter { it.kunciSalin() !in sediaAdaKat }
                .map { it.id }
                .toSet()
            val bolehReb = state.salinState.sumberRebat
                .filter { it.kunciSalin() !in sediaAdaRebat }
                .map { it.id }
                .toSet()

            val semuaDipilih = state.salinState.selectedKategoriIds == bolehKat &&
                state.salinState.selectedRebatIds == bolehReb
            state.copy(
                salinState = state.salinState.copy(
                    selectedKategoriIds = if (semuaDipilih) emptySet() else bolehKat,
                    selectedRebatIds = if (semuaDipilih) emptySet() else bolehReb,
                )
            )
        }
    }

    fun sahkanSalinPilihan() {
        if (sekatJikaDikunci()) return
        val keTahunId = uiState.value.selectedTahunId ?: return
        val salin = uiState.value.salinState
        if (salin.isSubmitting) return
        if (salin.selectedKategoriIds.isEmpty() && salin.selectedRebatIds.isEmpty()) return

        uiState.update {
            it.copy(
                error = null,
                salinState = it.salinState.copy(isSubmitting = true),
            )
        }
        viewModelScope.launch {
            val sediaAdaKat = uiState.value.kategoriList.map { it.kunciSalin() }.toSet()
            val sediaAdaRebat = uiState.value.rebatList.map { it.kunciSalin() }.toSet()

            val katBaru = salin.sumberKategori
                .filter { it.id in salin.selectedKategoriIds && it.kunciSalin() !in sediaAdaKat }
                .mapIndexed { index, kat ->
                    kat.copy(
                        id = "",
                        tahunId = keTahunId,
                        susunan = uiState.value.kategoriList.size + index + 1,
                        createdAt = sekarang(),
                    )
                }
            val rebBaru = salin.sumberRebat
                .filter { it.id in salin.selectedRebatIds && it.kunciSalin() !in sediaAdaRebat }
                .mapIndexed { index, reb ->
                    reb.copy(
                        id = "",
                        tahunId = keTahunId,
                        susunan = uiState.value.rebatList.size + index + 1,
                    )
                }

            var ralatPertama: UiText? = null
            if (katBaru.isNotEmpty()) {
                val res = repository.tambahBanyak(katBaru)
                if (res is Resource.Error) {
                    ralatPertama = res.error.toUiText()
                }
            }
            if (rebBaru.isNotEmpty()) {
                val res = rebatRepository.tambahBanyak(rebBaru)
                if (res is Resource.Error && ralatPertama == null) {
                    ralatPertama = res.error.toUiText()
                }
            }

            if (ralatPertama != null) {
                uiState.update {
                    it.copy(
                        error = ralatPertama,
                        salinState = it.salinState.copy(isSubmitting = false),
                    )
                }
                return@launch
            }

            uiState.update { it.copy(salinState = SalinKategoriUiState()) }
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
                uiState.update { it.copy(error = result.error.toUiText()) }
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
                uiState.update { it.copy(error = result.error.toUiText()) }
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
                uiState.update { it.copy(error = result.error.toUiText()) }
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
                uiState.update { it.copy(error = result.error.toUiText()) }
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
