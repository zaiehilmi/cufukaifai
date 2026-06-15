package io.zaie.cufukaifai.feature.dashboard


import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import io.zaie.cufukaifai.core.model.TahunTaksiranModel
import io.zaie.cufukaifai.util.keStringTarikh
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel


data class ReliefItem(
    val id: String,
    val kod: String,
    val nama: String,
    val hadMaksimum: Double,
    val jumlahDiguna: Double,
    val deskripsi: String = "",
    val contohItem: List<String> = emptyList(),
) {
    val kodFormat: String
        get() = kod.lowercase()
            .replace("_", " ")
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }

    val baki: Double get() = (hadMaksimum - jumlahDiguna).coerceAtLeast(0.0)
    val peratusan: Float
        get() = if (hadMaksimum > 0) (jumlahDiguna / hadMaksimum).toFloat().coerceIn(0f, 1f) else 0f
}

data class ReliefGroup(
    val nama: String,
    val items: List<ReliefItem>,
    val isExpanded: Boolean = false,
) {
    val jumlahDiguna: Double get() = items.sumOf { it.jumlahDiguna }
    val hadMaksimum: Double get() = items.sumOf { it.hadMaksimum }
}


data class DashboardUiState(
    val isLoading: Boolean = true,
    val tahunList: List<TahunTaksiranModel> = emptyList(),
    val tahunAktif: TahunTaksiranModel? = null,
    val reliefGroups: List<ReliefGroup> = emptyList(),
    val jumlahDigunaKeseluruhan: Double = 0.0,
    val hadMaksimumKeseluruhan: Double = 0.0,
    val showDeadlineBanner: Boolean = false,
) {
    val peratusanKeseluruhan: Float
        get() = if (hadMaksimumKeseluruhan > 0)
            (jumlahDigunaKeseluruhan / hadMaksimumKeseluruhan).toFloat().coerceIn(0f, 1f)
        else 0f
}

@KoinViewModel
class DashboardViewModel(
    private val tahunTaksiranRepo: TahunTaksiranRepository,
    private val kategoriRepo: KategoriPelepasanRepository,
    private val resitRepo: ResitRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState>
        field = MutableStateFlow(DashboardUiState())

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            setLoading(true)
            // 1. Dengar perubahan pada senarai tahun
            tahunTaksiranRepo.getTahunList().collect { resource ->
                when (resource) {
                    is Resource.Success -> {
                        val mappedTahun = resource.data.map { tahun ->
                            TahunTaksiranModel(
                                id = tahun.id,
                                tahun = tahun.tahun,
                                tarikhExpire = tahun.tarikhExpire.keStringTarikh(),
                                hariSebelumDeadline = 0, // Boleh kira guna tarikhExpire
                            )
                        }

                        val tahunAktifBaru = uiState.value.tahunAktif ?: mappedTahun.firstOrNull()

                        uiState.update {
                            it.copy(
                                tahunList = mappedTahun,
                                tahunAktif = tahunAktifBaru,
                            )
                        }

                        // 2. Bila dapat tahun, terus ambil kategori untuk tahun tersebut
                        tahunAktifBaru?.let { muatDataPelepasan(it.id) }
                    }

                    is Resource.Error -> {
                        Log.e("DashboardVM", "Gagal fetch tahun: ${resource.error}")
                        setLoading(false)
                    }

                    is Resource.Loading -> setLoading(true)
                }
            }
        }
    }

    private fun muatDataPelepasan(tahunId: String) {
        viewModelScope.launch {
            combine(
                kategoriRepo.dapatkanMengikutTahun(tahunId),
                resitRepo.dapatkanSemua()
            ) { kategoriResource, resitResource ->
                Pair(kategoriResource, resitResource)
            }.collect { (kategoriResource, resitResource) ->
                when {
                    kategoriResource is Resource.Success && resitResource is Resource.Success -> {
                        val senaraiResit = resitResource.data

                        val items = kategoriResource.data.map { domain ->
                            val jumlahResit = senaraiResit
                                .filter { it.kategoriId == domain.id }
                                .sumOf { it.amaun }

                            ReliefItem(
                                id = domain.id,
                                kod = domain.kod,
                                nama = domain.nama,
                                hadMaksimum = domain.hadMaksimum,
                                jumlahDiguna = jumlahResit,
                                deskripsi = domain.deskripsiRingkas ?: "",
                                contohItem = domain.contohItem ?: emptyList()
                            )
                        }

                        val groups = items
                            .filter { it.hadMaksimum > 0 }
                            .groupBy { it.kod }
                            .map { (kod, groupItems) ->
                                ReliefGroup(
                                    nama = groupItems.first().kodFormat,
                                    items = groupItems,
                                    isExpanded = true
                                )
                            }
                            .sortedBy { it.nama }

                        val jumlahDiguna = items.sumOf { it.jumlahDiguna }
                        val hadMaksimum = items.sumOf { it.hadMaksimum }

                        uiState.update {
                            it.copy(
                                isLoading = false,
                                reliefGroups = groups,
                                jumlahDigunaKeseluruhan = jumlahDiguna,
                                hadMaksimumKeseluruhan = hadMaksimum,
                                showDeadlineBanner = true
                            )
                        }
                    }

                    kategoriResource is Resource.Error -> {
                        Log.e("DashboardVM", "Gagal fetch kategori: ${kategoriResource.error}")
                        setLoading(false)
                    }

                    resitResource is Resource.Error -> {
                        Log.e("DashboardVM", "Gagal fetch resit: ${resitResource.error}")
                        setLoading(false)
                    }

                    kategoriResource is Resource.Loading || resitResource is Resource.Loading -> {
                        // Do nothing, let it be in loading state if it's the first time
                    }
                }
            }
        }
    }

    fun pilihTahun(tahun: TahunTaksiranModel) {
        uiState.update { it.copy(tahunAktif = tahun, isLoading = true) }
        muatDataPelepasan(tahun.id)
    }

    fun toggleGroup(groupNama: String) {
        uiState.update { state ->
            state.copy(
                reliefGroups = state.reliefGroups.map { group ->
                    if (group.nama == groupNama) group.copy(isExpanded = !group.isExpanded)
                    else group
                }
            )
        }
    }

    fun dismissBanner() {
        uiState.update { it.copy(showDeadlineBanner = false) }
    }

    // MARK: Utiliti

    private fun setLoading(loading: Boolean) {
        uiState.update { it.copy(isLoading = loading) }
    }
}
