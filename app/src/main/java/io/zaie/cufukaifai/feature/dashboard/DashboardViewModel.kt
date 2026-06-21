package io.zaie.cufukaifai.feature.dashboard

import android.app.Application
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.data.session.AppSession
import io.zaie.cufukaifai.core.domain.model.Pemberitahuan
import io.zaie.cufukaifai.core.domain.model.TahunTaksiran
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.*
import io.zaie.cufukaifai.core.model.PelepasanGroupModel
import io.zaie.cufukaifai.core.model.PelepasanItemModel
import io.zaie.cufukaifai.core.model.TahunTaksiranModel
import io.zaie.cufukaifai.util.SystemNotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class DashboardGroupUiModel(
    val model: PelepasanGroupModel,
    val isExpanded: Boolean = true,
)

data class DashboardUiState(
    val isLoading: Boolean = true,
    val tahunList: List<TahunTaksiranModel> = emptyList(),
    val tahunAktif: TahunTaksiranModel? = null,
    val reliefGroups: List<DashboardGroupUiModel> = emptyList(),
    val pengecualianList: List<io.zaie.cufukaifai.core.domain.model.KategoriPengecualian> = emptyList(),
    val jumlahDigunaKeseluruhan: Double = 0.0,
    val hadMaksimumKeseluruhan: Double = 0.0,
    val jumlahPengecualianKeseluruhan: Double = 0.0,
    val showDeadlineBanner: Boolean = false,
    val pemberitahuanAktif: List<Pemberitahuan> = emptyList(),
    val readPemberitahuanIds: Set<String> = emptySet(),
    val notifiedPemberitahuanIds: Set<String> = emptySet(),
) {
    val unreadPemberitahuan: Pemberitahuan?
        get() = pemberitahuanAktif.firstOrNull { it.id !in readPemberitahuanIds }
}

@KoinViewModel
class DashboardViewModel(
    private val application: Application,
    private val tahunTaksiranRepo: TahunTaksiranRepository,
    private val kategoriRepo: KategoriPelepasanRepository,
    private val pengecualianRepo: KategoriPengecualianRepository,
    private val resitRepo: ResitRepository,
    private val pemberitahuanRepo: PemberitahuanRepository,
    private val appSession: AppSession
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState>
        field = MutableStateFlow(DashboardUiState())

    private var muatDataJob: Job? = null
    private var domainTahunList: List<TahunTaksiran> = emptyList()

    init {
        observeTahun()
        observePemberitahuan()
    }

    private fun observePemberitahuan() {
        viewModelScope.launch {
            combine(
                pemberitahuanRepo.getPemberitahuanAktif(),
                pemberitahuanRepo.getReadPemberitahuanIds(),
                pemberitahuanRepo.getNotifiedPemberitahuanIds()
            ) { active, readIds, notifiedIds ->
                Triple(active, readIds, notifiedIds)
            }.collect { (active, readIds, notifiedIds) ->
                if (active is Resource.Success && readIds is Resource.Success && notifiedIds is Resource.Success) {
                    val activeIds = active.data.map { it.id }
                    viewModelScope.launch {
                        pemberitahuanRepo.bersihkanIdLama(activeIds)
                    }

                    // Logik Trigger Notifikasi Sistem Local
                    active.data.forEach { p ->
                        if (p.hantarNotifikasiSistem &&
                            p.id !in notifiedIds.data &&
                            p.id !in readIds.data
                        ) {
                            SystemNotificationHelper.showNotification(
                                context = application,
                                id = p.id,
                                tajuk = p.tajuk,
                                kandungan = p.subTajuk ?: p.kandungan
                            )
                            viewModelScope.launch {
                                pemberitahuanRepo.markAsNotified(p.id)
                            }
                        }
                    }

                    uiState.update {
                        it.copy(
                            pemberitahuanAktif = active.data,
                            readPemberitahuanIds = readIds.data,
                            notifiedPemberitahuanIds = notifiedIds.data
                        )
                    }
                }
            }
        }
    }

    private fun observeTahun() {
        viewModelScope.launch {
            combine(
                tahunTaksiranRepo.getTahunList(),
                appSession.tahunAktif
            ) { resource, sessionTahun ->
                Pair(resource, sessionTahun)
            }.collect { (resource, sessionTahun) ->
                when (resource) {
                    is Resource.Success -> {
                        Log.d("DashboardVM", "Tahun Success: ${resource.data.size} items")
                        domainTahunList = resource.data
                        val mappedTahun = resource.data.map { domain ->
                            TahunTaksiranModel.fromDomain(domain)
                        }

                        // Jika session kosong atau tahun tak wujud lagi, amek yang latest (first)
                        val domainAktif = resource.data.find { it.id == sessionTahun?.id }
                            ?: resource.data.firstOrNull()

                        // Sync session jika berbeza
                        if (domainAktif != sessionTahun) {
                            appSession.setTahunAktif(domainAktif)
                        }

                        val modelAktif = domainAktif?.let { TahunTaksiranModel.fromDomain(it) }

                        uiState.update {
                            it.copy(
                                tahunList = mappedTahun,
                                tahunAktif = modelAktif,
                                // Tutup loading jika tiada tahun untuk diproses
                                isLoading = modelAktif != null,
                                reliefGroups = if (modelAktif == null) emptyList() else it.reliefGroups,
                                jumlahDigunaKeseluruhan = if (modelAktif == null) 0.0 else it.jumlahDigunaKeseluruhan,
                                hadMaksimumKeseluruhan = if (modelAktif == null) 0.0 else it.hadMaksimumKeseluruhan,
                                jumlahPengecualianKeseluruhan = if (modelAktif == null) 0.0 else it.jumlahPengecualianKeseluruhan,
                            )
                        }
                        Log.d("DashboardVM", "Updated isLoading: ${uiState.value.isLoading}")

                        modelAktif?.let { muatDataPelepasan(it.id) } ?: run {
                            muatDataJob?.cancel()
                        }
                    }

                    is Resource.Error -> {
                        Log.e("DashboardVM", "Gagal fetch tahun: ${resource.error}")
                        setLoading(false)
                    }

                    is Resource.Loading -> {
                        Log.d("DashboardVM", "Tahun Loading...")
                        // Hanya set loading jika kita belum ada data atau memang sedang loading
                        if (uiState.value.tahunList.isEmpty()) {
                            setLoading(true)
                        }
                    }
                }
            }
        }
    }

    private fun muatDataPelepasan(tahunId: String) {
        muatDataJob?.cancel()
        muatDataJob = viewModelScope.launch {
            combine(
                kategoriRepo.dapatkanMengikutTahun(tahunId),
                pengecualianRepo.getKategoriPengecualian(tahunId),
                resitRepo.dapatkanSemua()
            ) { kategoriResource, pengecualianResource, resitResource ->
                Triple(kategoriResource, pengecualianResource, resitResource)
            }.collect { (kategoriResource, pengecualianResource, resitResource) ->
                when {
                    kategoriResource is Resource.Success &&
                            pengecualianResource is Resource.Success &&
                            resitResource is Resource.Success -> {
                        Log.d("DashboardVM", "Pelepasan, Pengecualian & Resit Success")
                        val items = kategoriResource.data
                            .filter { it.aktif }
                            .map { domain ->
                                val jumlahResit = resitResource.data
                                    .filter { it.kategoriId == domain.id }
                                    .sumOf { it.amaun }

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
                            }

                        val totalPengecualian = resitResource.data
                            .filter { resit ->
                                pengecualianResource.data.any { it.id == resit.pengecualianId }
                            }
                            .sumOf { it.amaun }

                        val groups = items
                            .filter { it.hadMaksimum > 0 }
                            .groupBy { it.kod }
                            .map { (_, groupItems) ->
                                DashboardGroupUiModel(
                                    model = PelepasanGroupModel(
                                        nama = groupItems.first().kodFormat,
                                        items = groupItems
                                    ),
                                    isExpanded = true
                                )
                            }
                            .sortedBy { it.model.nama }

                        uiState.update {
                            it.copy(
                                isLoading = false,
                                reliefGroups = groups,
                                pengecualianList = pengecualianResource.data.map { domain ->
                                    val total = resitResource.data
                                        .filter { it.pengecualianId == domain.id }
                                        .sumOf { it.amaun }
                                    domain.copy(jumlahTerkumpul = total)
                                }.filter { it.jumlahTerkumpul > 0 },
                                jumlahDigunaKeseluruhan = items.sumOf { item -> item.jumlahDiguna },
                                hadMaksimumKeseluruhan = items.sumOf { item -> item.hadMaksimum },
                                jumlahPengecualianKeseluruhan = totalPengecualian,
                                showDeadlineBanner = true
                            )
                        }
                    }

                    kategoriResource is Resource.Error || pengecualianResource is Resource.Error || resitResource is Resource.Error -> {
                        Log.e("DashboardVM", "Gagal muat data pelepasan/pengecualian/resit")
                        setLoading(false)
                    }

                    kategoriResource is Resource.Loading || pengecualianResource is Resource.Loading || resitResource is Resource.Loading -> {
                        Log.d("DashboardVM", "Loading data...")
                        setLoading(true)
                    }
                }
            }
        }
    }

    fun pilihTahun(tahun: TahunTaksiranModel) {
        val domain = domainTahunList.find { it.id == tahun.id }
        if (domain != null) {
            appSession.setTahunAktif(domain)
        }
    }

    fun toggleGroup(groupNama: String) {
        uiState.update { state ->
            state.copy(
                reliefGroups = state.reliefGroups.map { group ->
                    if (group.model.nama == groupNama) group.copy(isExpanded = !group.isExpanded)
                    else group
                }
            )
        }
    }

    fun dismissBanner() {
        uiState.value.unreadPemberitahuan?.let {
            viewModelScope.launch {
                pemberitahuanRepo.markAsRead(it.id)
            }
        }
        uiState.update { it.copy(showDeadlineBanner = false) }
    }

    private fun setLoading(loading: Boolean) {
        uiState.update { it.copy(isLoading = loading) }
    }
}
