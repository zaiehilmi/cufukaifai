package io.zaie.cufukaifai.feature.pelepasan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import io.zaie.cufukaifai.core.model.enum.PelepasanSortOption
import io.zaie.cufukaifai.feature.dashboard.ReliefGroup
import io.zaie.cufukaifai.feature.dashboard.ReliefItem
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class PelepasanUiState(
    val isLoading: Boolean = true,
    val allGroups: List<ReliefGroup> = emptyList(),
    val query: String = "",
    val sortOption: PelepasanSortOption = PelepasanSortOption.BAKI_TERBANYAK,
) {
    // Flatten semua items dengan group nama sebagai metadata
    data class FlatItem(val item: ReliefItem, val groupNama: String)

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

@KoinViewModel
class PelepasanViewModel(
    private val tahunRepo: TahunTaksiranRepository,
    private val kategoriRepo: KategoriPelepasanRepository,
    private val resitRepo: ResitRepository
) : ViewModel() {

    val uiState: StateFlow<PelepasanUiState>
        field = MutableStateFlow(PelepasanUiState())

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true) }
            // 1. Ambil tahun pertama (paling latest biasanya)
            tahunRepo.getTahunList().collectLatest { res ->
                if (res is Resource.Success) {
                    val tahunAktif = res.data.firstOrNull()
                    if (tahunAktif != null) {
                        muatKategori(tahunAktif.id)
                    } else {
                        uiState.update { it.copy(isLoading = false) }
                    }
                } else if (res is Resource.Error) {
                    uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    private fun muatKategori(tahunId: String) {
        viewModelScope.launch {
            combine(
                kategoriRepo.dapatkanMengikutTahun(tahunId),
                resitRepo.dapatkanSemua()
            ) { kategoriRes, resitRes ->
                Pair(kategoriRes, resitRes)
            }.collectLatest { (kategoriRes, resitRes) ->
                when {
                    kategoriRes is Resource.Success && resitRes is Resource.Success -> {
                        val senaraiResit = resitRes.data

                        val groups = kategoriRes.data.map { domain ->
                            val jumlahResit = senaraiResit
                                .filter { it.kategoriId == domain.id }
                                .sumOf { it.amaun }

                            ReliefGroup(
                                nama = domain.kod,
                                items = listOf(
                                    ReliefItem(
                                        id = domain.id,
                                        kod = domain.kod,
                                        nama = domain.nama,
                                        hadMaksimum = domain.hadMaksimum,
                                        jumlahDiguna = jumlahResit,
                                        deskripsi = domain.deskripsiRingkas ?: "",
                                        contohItem = domain.contohItem ?: emptyList()
                                    )
                                ),
                                isExpanded = true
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

                    kategoriRes is Resource.Loading || resitRes is Resource.Loading -> {
                        // Maintain loading state if already set or ignore
                    }
                }
            }
        }
    }

    fun setQuery(value: String) =
        uiState.update { it.copy(query = value) }

    fun setSortOption(option: PelepasanSortOption) =
        uiState.update { it.copy(sortOption = option) }
}
