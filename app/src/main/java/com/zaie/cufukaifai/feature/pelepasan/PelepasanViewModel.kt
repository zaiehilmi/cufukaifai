package com.zaie.cufukaifai.feature.pelepasan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.data.local.UserPreferencesDataStore
import com.zaie.cufukaifai.core.data.session.AppSession
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.domain.model.belumBermula
import com.zaie.cufukaifai.core.domain.model.bolehPratontonTahunAkanDatang
import com.zaie.cufukaifai.core.domain.model.pilihTahunLalai
import com.zaie.cufukaifai.core.domain.model.sudahBermula
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.DapatkanRingkasanPelepasanUseCase
import com.zaie.cufukaifai.core.model.PelepasanGroupModel
import com.zaie.cufukaifai.core.model.PelepasanItemModel
import com.zaie.cufukaifai.core.model.enum.PelepasanSortOption
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class PelepasanUiState(
    val isLoading: Boolean = true,
    val allGroups: List<PelepasanGroupModel> = emptyList(),
    val kategoriTidakBerkaitan: List<PelepasanItemModel> = emptyList(),
    val isTidakBerkaitanExpanded: Boolean = false,
    val rebat: List<KategoriRebat> = emptyList(),
    val query: String = "",
    val sortOption: PelepasanSortOption = PelepasanSortOption.BAKI_TERBANYAK,
    val tahun: Int? = null,
    val tahunBelumBermula: Boolean = false,
) {
    // Flatten semua items dengan group nama sebagai metadata
    data class FlatItem(val item: PelepasanItemModel, val groupNama: String)

    val flatItems: List<FlatItem>
        get() {
            val all = allGroups.flatMap { group ->
                group.items.map { FlatItem(it, group.nama) }
            }

            val filtered = if (query.isBlank())
                all
            else
                all.filter {
                    padananPintar(
                        query,
                        "${it.item.nama} ${it.item.kod} ${it.groupNama}"
                    )
                }

            return when (sortOption) {
                PelepasanSortOption.BAKI_TERBANYAK -> filtered.sortedByDescending { it.item.baki }
                PelepasanSortOption.PERATUSAN_TINGGI -> filtered.sortedByDescending { it.item.peratusan }
                PelepasanSortOption.PERATUSAN_RENDAH -> filtered.sortedBy { it.item.peratusan }
                PelepasanSortOption.NAMA_AZ -> filtered.sortedBy { it.item.nama }
            }
        }

    val filteredTidakBerkaitan: List<PelepasanItemModel>
        get() = if (query.isBlank()) {
            kategoriTidakBerkaitan
        } else {
            kategoriTidakBerkaitan.filter {
                padananPintar(query, "${it.nama} ${it.kod} ${it.kodFormat}")
            }
        }

    val semuaHasilCarian: List<FlatItem>
        get() = flatItems + filteredTidakBerkaitan.map { FlatItem(it, it.kodFormat) }

    val filteredRebat: List<KategoriRebat>
        get() {
            val base = if (query.isBlank()) rebat
            else rebat.filter { padananPintar(query, it.nama) }

            return when (sortOption) {
                PelepasanSortOption.BAKI_TERBANYAK -> base.sortedByDescending { it.jumlahTerkumpul }
                PelepasanSortOption.NAMA_AZ -> base.sortedBy { it.nama }
                else -> base
            }
        }

    private fun padananPintar(query: String, target: String): Boolean {
        val normalizedQuery = query.lowercase().replace("&", "dan")
            .filter { it.isLetterOrDigit() || it.isWhitespace() }
            .split("\\s+".toRegex())
            .filter { it.isNotBlank() }

        val normalizedTarget = target.lowercase().replace("&", "dan")
            .filter { it.isLetterOrDigit() || it.isWhitespace() }

        return normalizedQuery.all { normalizedTarget.contains(it) }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@KoinViewModel
class PelepasanViewModel(
    private val dapatkanRingkasanPelepasanUseCase: DapatkanRingkasanPelepasanUseCase,
    private val tahunRepo: TahunTaksiranRepository,
    private val appSession: AppSession,
    private val userPrefsRepo: UserPreferencesDataStore
) : ViewModel() {

    var scrollIndex = 0
    var scrollOffset = 0

    val uiState: StateFlow<PelepasanUiState>
        field = MutableStateFlow(PelepasanUiState())

    init {
        observeData()
        observePreferences()
    }

    private fun observePreferences() {
        userPrefsRepo.pelepasanSortOption
            .onEach { option ->
                uiState.update { it.copy(sortOption = option) }
            }
            .launchIn(viewModelScope)
    }

    private fun observeData() {
        combine(
            tahunRepo.getTahunList(),
            appSession.tahunAktif
        ) { resTahun, sessionTahun ->
            if (resTahun is Resource.Success) {
                val bolehPratonton = bolehPratontonTahunAkanDatang()
                val domainAktif = sessionTahun
                    ?.let { s -> resTahun.data.find { it.id == s.id } }
                    ?.takeIf { it.sudahBermula() || bolehPratonton }
                    ?: resTahun.data.pilihTahunLalai()

                if (domainAktif != sessionTahun) {
                    appSession.setTahunAktif(domainAktif)
                }

                if (domainAktif != null) {
                    uiState.update {
                        it.copy(
                            tahun = domainAktif.tahun,
                            tahunBelumBermula = domainAktif.belumBermula(),
                        )
                    }
                    dapatkanRingkasanPelepasanUseCase(domainAktif.id, domainAktif.tahun)
                } else {
                    uiState.update {
                        it.copy(
                            tahun = null,
                            tahunBelumBermula = false,
                            allGroups = emptyList(),
                            kategoriTidakBerkaitan = emptyList(),
                            rebat = emptyList(),
                            isLoading = false,
                        )
                    }
                    flowOf(Resource.Success(null))
                }
            } else if (resTahun is Resource.Error) {
                flowOf(Resource.Error(resTahun.error))
            } else {
                // Jangan paksa Resource.Loading() di sini jika kita sudah ada data
                // supaya tidak berlaku "stuck loading" semasa menunggu session data
                if (uiState.value.allGroups.isEmpty()) {
                    flowOf(Resource.Loading())
                } else {
                    flowOf(Resource.Success(null))
                }
            }
        }
            .flatMapLatest { it }
            .onEach { res ->
                when (res) {
                    is Resource.Loading -> {
                        if (uiState.value.allGroups.isEmpty()) {
                            uiState.update { it.copy(isLoading = true) }
                        }
                    }

                    is Resource.Success -> {
                        val data = res.data
                        if (data != null) {
                            uiState.update {
                                it.copy(
                                    allGroups = data.groups,
                                    kategoriTidakBerkaitan = data.kategoriTidakBerkaitan,
                                    rebat = data.rebat,
                                    isLoading = false
                                )
                            }
                        } else if (uiState.value.tahun != null) {
                            // Jika data null tapi tahun ada, mungkin flow session belum sedia
                            // Jangan set isLoading = false dulu
                        } else {
                            uiState.update { it.copy(isLoading = false) }
                        }
                    }

                    is Resource.Error -> {
                        uiState.update { it.copy(isLoading = false) }
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun setQuery(value: String) =
        uiState.update { it.copy(query = value) }

    fun toggleTidakBerkaitan() =
        uiState.update { it.copy(isTidakBerkaitanExpanded = !it.isTidakBerkaitanExpanded) }

    fun setSortOption(option: PelepasanSortOption) {
        viewModelScope.launch {
            userPrefsRepo.savePelepasanSortOption(option)
        }
    }
}
