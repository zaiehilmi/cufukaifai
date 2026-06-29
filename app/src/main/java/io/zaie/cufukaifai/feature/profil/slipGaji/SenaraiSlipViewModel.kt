package io.zaie.cufukaifai.feature.profil.slipGaji

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.data.session.AppSession
import io.zaie.cufukaifai.core.domain.model.Pekerjaan
import io.zaie.cufukaifai.core.domain.model.SlipGaji
import io.zaie.cufukaifai.core.domain.model.TahunTaksiran
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import io.zaie.cufukaifai.core.domain.usecase.slipgaji.DapatkanSenaraiSlipUseCase
import io.zaie.cufukaifai.core.model.TahunTaksiranModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class SlipSummary(
    val totalGajiKasar: Double = 0.0,
    val totalKWSP: Double = 0.0,
    val totalSocso: Double = 0.0,
    val totalPCB: Double = 0.0,
    val totalGajiBersih: Double = 0.0,
)

data class SenaraiSlipUiState(
    val isLoading: Boolean = false,
    val tahunList: List<TahunTaksiranModel> = emptyList(),
    val tahunDipilih: TahunTaksiranModel? = null,
    val senaraiPekerjaan: List<Pekerjaan> = emptyList(),
    val senaraiSlip: List<SlipGaji> = emptyList(),
    val summary: SlipSummary = SlipSummary(),
    val error: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@KoinViewModel
class SenaraiSlipViewModel(
    private val dapatkanSenaraiSlipUseCase: DapatkanSenaraiSlipUseCase,
    private val tahunRepo: TahunTaksiranRepository,
    private val appSession: AppSession,
) : ViewModel() {

    var scrollIndex = 0
    var scrollOffset = 0

    private var dataJob: Job? = null
    val uiState: StateFlow<SenaraiSlipUiState>
        field = MutableStateFlow(SenaraiSlipUiState(isLoading = true))

    private var domainTahunList: List<TahunTaksiran> = emptyList()

    init {
        observeTahun()
    }

    private fun observeTahun() {
        viewModelScope.launch {
            combine(
                tahunRepo.getTahunList(),
                appSession.tahunAktif
            ) { res, sessionTahun ->
                Pair(res, sessionTahun)
            }.collectLatest { (res, sessionTahun) ->
                when (res) {
                    is Resource.Success -> {
                        domainTahunList = res.data
                        val mapped = res.data.map { domain ->
                            TahunTaksiranModel.fromDomain(domain)
                        }

                        val domainAktif =
                            res.data.find { it.id == sessionTahun?.id } ?: res.data.firstOrNull()

                        if (domainAktif != null && domainAktif.id != sessionTahun?.id) {
                            appSession.setTahunAktif(domainAktif)
                        }

                        val modelAktif = domainAktif?.let { TahunTaksiranModel.fromDomain(it) }

                        uiState.update {
                            it.copy(
                                tahunList = mapped,
                                tahunDipilih = modelAktif,
                                isLoading = modelAktif != null
                            )
                        }

                        if (modelAktif != null) {
                            muatData(modelAktif.id)
                        } else {
                            uiState.update { it.copy(isLoading = false) }
                        }
                    }

                    is Resource.Error -> {
                        uiState.update { it.copy(isLoading = false, error = res.error.asString()) }
                    }

                    is Resource.Loading -> {
                        uiState.update { it.copy(isLoading = true) }
                    }
                }
            }
        }
    }


    private fun muatData(tahunId: String) {
        dataJob?.cancel()
        dataJob = viewModelScope.launch {
            dapatkanSenaraiSlipUseCase(tahunId).collect { res ->
                when (res) {
                    is Resource.Success -> {
                        val slips = res.data.senaraiSlip
                        val totalGajiKasar = slips.sumOf { it.gajiKasar }
                        val totalKWSP = slips.sumOf { it.kwsp }
                        val totalSocso = slips.sumOf { it.socso }
                        val totalPCB = slips.sumOf { it.pcb }
                        val totalGajiBersih = totalGajiKasar - totalKWSP - totalSocso - totalPCB

                        uiState.update {
                            it.copy(
                                senaraiPekerjaan = res.data.senaraiPekerjaan,
                                senaraiSlip = slips,
                                summary = SlipSummary(
                                    totalGajiKasar = totalGajiKasar,
                                    totalKWSP = totalKWSP,
                                    totalSocso = totalSocso,
                                    totalPCB = totalPCB,
                                    totalGajiBersih = totalGajiBersih
                                ),
                                isLoading = false
                            )
                        }
                    }

                    is Resource.Loading -> uiState.update { it.copy(isLoading = true) }
                    is Resource.Error -> uiState.update {
                        it.copy(
                            isLoading = false,
                            error = res.error.asString()
                        )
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

    fun clearError() =
        uiState.update { it.copy(error = null) }
}
