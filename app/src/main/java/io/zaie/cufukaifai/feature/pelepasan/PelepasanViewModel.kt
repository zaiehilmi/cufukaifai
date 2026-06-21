package io.zaie.cufukaifai.feature.pelepasan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.data.local.UserPreferencesDataStore
import io.zaie.cufukaifai.core.data.session.AppSession
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import io.zaie.cufukaifai.core.model.PelepasanGroupModel
import io.zaie.cufukaifai.core.model.PelepasanItemModel
import io.zaie.cufukaifai.core.model.enum.PelepasanSortOption
import io.zaie.cufukaifai.core.util.formatKod
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class PelepasanUiState(
    val isLoading: Boolean = true,
    val allGroups: List<PelepasanGroupModel> = emptyList(),
    val query: String = "",
    val sortOption: PelepasanSortOption = PelepasanSortOption.BAKI_TERBANYAK,
) {
    // Flatten semua items dengan group nama sebagai metadata
    data class FlatItem(val item: PelepasanItemModel, val groupNama: String)

    val flatItems: List<FlatItem>
        get() {
            val all = allGroups.flatMap { group ->
                group.items.map { FlatItem(it, group.nama) }
            }

            val filtered = if (query.isBlank()) all
            else all.filter {
                it.item.nama.contains(query, ignoreCase = true) ||
                        it.groupNama.contains(query, ignoreCase = true)
            }

            return when (sortOption) {
                PelepasanSortOption.BAKI_TERBANYAK -> filtered.sortedByDescending { it.item.baki }
                PelepasanSortOption.PERATUSAN_TINGGI -> filtered.sortedByDescending { it.item.peratusan }
                PelepasanSortOption.PERATUSAN_RENDAH -> filtered.sortedBy { it.item.peratusan }
                PelepasanSortOption.NAMA_AZ -> filtered.sortedBy { it.item.nama }
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
@KoinViewModel
class PelepasanViewModel(
    private val tahunRepo: TahunTaksiranRepository,
    private val kategoriRepo: KategoriPelepasanRepository,
    private val resitRepo: ResitRepository,
    private val appSession: AppSession,
    private val userPrefsRepo: UserPreferencesDataStore
) : ViewModel() {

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
                val domainAktif =
                    resTahun.data.find { it.id == sessionTahun?.id } ?: resTahun.data.firstOrNull()

                if (domainAktif != sessionTahun) {
                    appSession.setTahunAktif(domainAktif)
                }

                if (domainAktif != null) {
                    combine(
                        kategoriRepo.dapatkanMengikutTahun(domainAktif.id),
                        resitRepo.dapatkanSemua()
                    ) { kategoriRes, resitRes ->
                        Pair(kategoriRes, resitRes)
                    }
                } else {
                    flowOf(
                        Pair(
                            Resource.Success(emptyList<io.zaie.cufukaifai.core.domain.model.KategoriPelepasan>()),
                            Resource.Success(emptyList<io.zaie.cufukaifai.core.domain.model.Resit>())
                        )
                    )
                }
            } else if (resTahun is Resource.Error) {
                flowOf(Pair(Resource.Error(resTahun.error), Resource.Success(emptyList())))
            } else {
                flowOf(Pair(Resource.Loading(), Resource.Loading()))
            }
        }
            .flatMapLatest { it }
            .onEach { (kategoriRes, resitRes) ->
                when {
                    kategoriRes is Resource.Loading || resitRes is Resource.Loading -> {
                        uiState.update { it.copy(isLoading = true) }
                    }

                    kategoriRes is Resource.Success && resitRes is Resource.Success -> {
                        val groups = kategoriRes.data
                            .filter { it.aktif } // Pastikan hanya kategori aktif dipaparkan
                            .map { domain ->
                                val jumlahResit = resitRes.data
                                    .filter { it.kategoriId == domain.id }
                                    .sumOf { it.amaun }

                                PelepasanGroupModel(
                                    nama = domain.kod.formatKod(),
                                    items = listOf(
                                        PelepasanItemModel(
                                            id = domain.id,
                                            kod = domain.kod,
                                            nama = domain.nama,
                                            hadMaksimum = domain.hadMaksimum,
                                            jumlahDiguna = if (domain.isAutoClaim) domain.hadMaksimum else jumlahResit,
                                            isAutoClaim = domain.isAutoClaim,
                                            deskripsi = domain.deskripsiRingkas ?: "",
                                            contohItem = domain.contohItem ?: emptyList()
                                        )
                                    )
                                )
                            }

                        uiState.update {
                            it.copy(
                                allGroups = groups,
                                isLoading = false
                            )
                        }
                    }

                    kategoriRes is Resource.Error || resitRes is Resource.Error -> {
                        uiState.update { it.copy(isLoading = false) }
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun setQuery(value: String) =
        uiState.update { it.copy(query = value) }

    fun setSortOption(option: PelepasanSortOption) {
        viewModelScope.launch {
            userPrefsRepo.savePelepasanSortOption(option)
        }
    }
}
