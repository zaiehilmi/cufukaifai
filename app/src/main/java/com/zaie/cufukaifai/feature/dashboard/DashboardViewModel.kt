package com.zaie.cufukaifai.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.data.local.UserPreferencesDataStore
import com.zaie.cufukaifai.core.data.session.AppSession
import com.zaie.cufukaifai.feature.dashboard.components.SejarahLangkahMula
import com.zaie.cufukaifai.feature.dashboard.components.StatusLangkahMula
import com.zaie.cufukaifai.feature.dashboard.components.nilaiSejarahLangkahMula
import com.zaie.cufukaifai.core.domain.model.AnggaranCukai
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.domain.model.Pemberitahuan
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.belumBermula
import com.zaie.cufukaifai.core.domain.model.bolehPratontonTahunAkanDatang
import com.zaie.cufukaifai.core.domain.model.pilihTahunLalai
import com.zaie.cufukaifai.core.domain.model.sudahBermula
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.PemberitahuanRepository
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import com.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import com.zaie.cufukaifai.core.domain.usecase.cukai.KiraAnggaranCukaiUseCase
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.DapatkanRingkasanPelepasanUseCase
import com.zaie.cufukaifai.core.domain.usecase.pemberitahuan.ProsesNotifikasiUseCase
import com.zaie.cufukaifai.core.model.PelepasanGroupModel
import com.zaie.cufukaifai.core.model.PelepasanItemModel
import com.zaie.cufukaifai.core.model.TahunTaksiranModel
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
    val tahunAkanDatang: List<TahunTaksiranModel> = emptyList(),
    val tahunAktif: TahunTaksiranModel? = null,
    val reliefGroups: List<DashboardGroupUiModel> = emptyList(),
    val kategoriTidakBerkaitan: List<PelepasanItemModel> = emptyList(),
    val isTidakBerkaitanExpanded: Boolean = false,
    val rebatList: List<KategoriRebat> = emptyList(),
    val jumlahDigunaKeseluruhan: Double = 0.0,
    val hadMaksimumKeseluruhan: Double = 0.0,
    val jumlahRebatKeseluruhan: Double = 0.0,
    val anggaranCukai: AnggaranCukai? = null,
    val showDeadlineBanner: Boolean = false,
    val pemberitahuanAktif: List<Pemberitahuan> = emptyList(),
    val readPemberitahuanIds: Set<String> = emptySet(),
    val notifiedPemberitahuanIds: Set<String> = emptySet(),
    val statusLangkahMula: StatusLangkahMula = StatusLangkahMula(),
    val sejarahLangkahMula: SejarahLangkahMula? = null,
    val panduanMulaDitutup: Boolean = true,
) {
    val unreadPemberitahuan: Pemberitahuan?
        get() = pemberitahuanAktif.firstOrNull { it.id !in readPemberitahuanIds }

    val tunjukPanduanLangkahMula: Boolean
        get() = !isLoading &&
            !panduanMulaDitutup &&
            sejarahLangkahMula != null &&
            !sejarahLangkahMula.adalahPenggunaLama &&
            !statusLangkahMula.semuaSelesai
}

@KoinViewModel
class DashboardViewModel(
    private val tahunTaksiranRepo: TahunTaksiranRepository,
    private val dapatkanRingkasanPelepasanUseCase: DapatkanRingkasanPelepasanUseCase,
    private val prosesNotifikasiUseCase: ProsesNotifikasiUseCase,
    private val pemberitahuanRepo: PemberitahuanRepository,
    private val slipGajiRepo: SlipGajiRepository,
    private val resitRepo: ResitRepository,
    private val userPreferencesDataStore: UserPreferencesDataStore,
    private val appSession: AppSession
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState>
        field = MutableStateFlow(DashboardUiState())

    private var muatDataJob: Job? = null
    private var sejarahLangkahMulaJob: Job? = null
    private var domainTahunList: List<TahunTaksiran> = emptyList()

    init {
        observeTahun()
        observePemberitahuan()
        observePanduanMula()
    }

    private fun observePanduanMula() {
        viewModelScope.launch {
            userPreferencesDataStore.panduanMulaDitutup.collect { ditutup ->
                uiState.update { it.copy(panduanMulaDitutup = ditutup) }
                if (ditutup) {
                    sejarahLangkahMulaJob?.cancel()
                    sejarahLangkahMulaJob = null
                } else if (sejarahLangkahMulaJob == null) {
                    observeSejarahLangkahMula()
                }
            }
        }
    }

    private fun observeSejarahLangkahMula() {
        sejarahLangkahMulaJob?.cancel()
        sejarahLangkahMulaJob = viewModelScope.launch {
            combine(
                tahunTaksiranRepo.getTahunList(),
                slipGajiRepo.dapatkanSemua(),
                resitRepo.dapatkanSemua(),
            ) { tahunRes, slipsRes, resitsRes ->
                Triple(tahunRes, slipsRes, resitsRes)
            }.collect { [tahunRes, slipsRes, resitsRes] ->
                if (tahunRes !is Resource.Success ||
                    slipsRes !is Resource.Success ||
                    resitsRes !is Resource.Success
                ) {
                    return@collect
                }
                val sejarah = nilaiSejarahLangkahMula(
                    slips = slipsRes.data,
                    resits = resitsRes.data,
                    tahunList = tahunRes.data,
                )
                var semuaSelesai = false
                uiState.update { state ->
                    val statusBaharu = state.statusLangkahMula.copy(
                        adaSlipGaji = state.statusLangkahMula.adaSlipGaji || sejarah.adaSlipManaManaTahun,
                        adaResitPertama = state.statusLangkahMula.adaResitPertama || sejarah.adaResitManaManaTahun,
                    )
                    semuaSelesai = statusBaharu.semuaSelesai
                    state.copy(
                        sejarahLangkahMula = sejarah,
                        statusLangkahMula = statusBaharu,
                    )
                }
                if (sejarah.adalahPenggunaLama || semuaSelesai) {
                    tutupPanduanLangkahMula()
                }
            }
        }
    }

    private fun observePemberitahuan() {
        viewModelScope.launch {
            prosesNotifikasiUseCase().collect { res ->
                if (res is Resource.Success) {
                    val data = res.data
                    uiState.update {
                        it.copy(
                            pemberitahuanAktif = data.active,
                            readPemberitahuanIds = data.readIds,
                            notifiedPemberitahuanIds = data.notifiedIds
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
            }.collect { [resource, sessionTahun] ->
                when (resource) {
                    is Resource.Success -> {
                        domainTahunList = resource.data
                        val bolehPratonton = bolehPratontonTahunAkanDatang()
                        val mappedTahun = resource.data
                            .filter { it.sudahBermula() }
                            .sortedByDescending { it.tahun }
                            .map { TahunTaksiranModel.fromDomain(it) }
                        val mappedAkanDatang = if (bolehPratonton) {
                            resource.data
                                .filter { it.belumBermula() }
                                .sortedBy { it.tahun }
                                .map { TahunTaksiranModel.fromDomain(it) }
                        } else {
                            emptyList()
                        }

                        val domainAktif = sessionTahun
                            ?.let { s -> resource.data.find { it.id == s.id } }
                            ?.takeIf { it.sudahBermula() || bolehPratonton }
                            ?: resource.data.pilihTahunLalai()

                        if (domainAktif != sessionTahun) {
                            appSession.setTahunAktif(domainAktif)
                        }

                        val modelAktif = domainAktif?.let { TahunTaksiranModel.fromDomain(it) }

                        uiState.update {
                            if (modelAktif == null) {
                                it.copy(
                                    tahunList = mappedTahun,
                                    tahunAkanDatang = mappedAkanDatang,
                                    tahunAktif = null,
                                    isLoading = false,
                                    reliefGroups = emptyList(),
                                    kategoriTidakBerkaitan = emptyList(),
                                    rebatList = emptyList(),
                                    jumlahDigunaKeseluruhan = 0.0,
                                    hadMaksimumKeseluruhan = 0.0,
                                    jumlahRebatKeseluruhan = 0.0,
                                    anggaranCukai = null,
                                    showDeadlineBanner = false,
                                    statusLangkahMula = StatusLangkahMula(
                                        adaTahunTaksiran = mappedTahun.isNotEmpty() || mappedAkanDatang.isNotEmpty(),
                                    ),
                                )
                            } else {
                                it.copy(
                                    tahunList = mappedTahun,
                                    tahunAkanDatang = mappedAkanDatang,
                                    tahunAktif = modelAktif,
                                    isLoading = true,
                                )
                            }
                        }

                        modelAktif?.let { muatDataPelepasan(it.id, it.tahun) } ?: run {
                            muatDataJob?.cancel()
                        }
                    }

                    is Resource.Error -> {
                        setLoading(false)
                    }

                    is Resource.Loading -> {
                        if (uiState.value.tahunList.isEmpty()) {
                            setLoading(true)
                        }
                    }
                }
            }
        }
    }

    private fun muatDataPelepasan(tahunId: String, tahun: Int) {
        muatDataJob?.cancel()
        muatDataJob = viewModelScope.launch {
            dapatkanRingkasanPelepasanUseCase(tahunId = tahunId, tahun = tahun).collect { res ->
                when (res) {
                    is Resource.Success -> {
                        val data = res.data
                        val anggaran = KiraAnggaranCukaiUseCase.kira(
                            tahun = tahun,
                            ringkasan = data,
                            slips = data.slips,
                            profil = data.profil,
                        )
                        var perluTutupPanduan = false
                        uiState.update {
                            val sejarah = it.sejarahLangkahMula
                            val statusBaharu = StatusLangkahMula(
                                adaTahunTaksiran = true,
                                adaKategoriPelepasan = data.bilanganKategoriManual > 0,
                                adaSlipGaji = data.slips.isNotEmpty() || (sejarah?.adaSlipManaManaTahun == true),
                                adaResitPertama = data.bilanganResit > 0 || (sejarah?.adaResitManaManaTahun == true),
                            )
                            perluTutupPanduan = statusBaharu.semuaSelesai && !it.panduanMulaDitutup
                            it.copy(
                                isLoading = false,
                                reliefGroups = data.groups.map { group ->
                                    DashboardGroupUiModel(model = group, isExpanded = true)
                                },
                                kategoriTidakBerkaitan = data.kategoriTidakBerkaitan,
                                rebatList = data.rebat.filter { r -> r.jumlahTerkumpul > 0 },
                                jumlahDigunaKeseluruhan = data.jumlahDigunaKeseluruhan,
                                hadMaksimumKeseluruhan = data.hadMaksimumKeseluruhan,
                                jumlahRebatKeseluruhan = data.jumlahRebatKeseluruhan,
                                anggaranCukai = anggaran,
                                showDeadlineBanner = true,
                                statusLangkahMula = statusBaharu,
                            )
                        }
                        if (perluTutupPanduan) {
                            tutupPanduanLangkahMula()
                        }
                    }

                    is Resource.Error -> {
                        setLoading(false)
                    }

                    is Resource.Loading -> {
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

    fun kembaliKeTahunSemasa() {
        val lalai = domainTahunList.pilihTahunLalai()
        if (lalai != null) {
            appSession.setTahunAktif(lalai)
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

    fun toggleTidakBerkaitan() {
        uiState.update { it.copy(isTidakBerkaitanExpanded = !it.isTidakBerkaitanExpanded) }
    }

    fun dismissBanner() {
        uiState.value.unreadPemberitahuan?.let {
            viewModelScope.launch {
                pemberitahuanRepo.markAsRead(it.id)
            }
        }
        uiState.update { it.copy(showDeadlineBanner = false) }
    }

    fun tutupPanduanLangkahMula() {
        sejarahLangkahMulaJob?.cancel()
        sejarahLangkahMulaJob = null
        uiState.update { it.copy(panduanMulaDitutup = true) }
        viewModelScope.launch {
            userPreferencesDataStore.simpanPanduanMulaDitutup(true)
        }
    }

    private fun setLoading(loading: Boolean) {
        uiState.update { it.copy(isLoading = loading) }
    }
}
