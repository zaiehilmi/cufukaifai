package io.zaie.cufukaifai.feature.profil.slipGaji

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.data.session.AppSession
import io.zaie.cufukaifai.core.domain.model.Pekerjaan
import io.zaie.cufukaifai.core.domain.model.SlipGaji
import io.zaie.cufukaifai.core.domain.model.TahunTaksiran
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.PekerjaanRepository
import io.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import io.zaie.cufukaifai.core.model.TahunTaksiranModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class SenaraiSlipUiState(
    val isLoading: Boolean = false,
    val tahunList: List<TahunTaksiranModel> = emptyList(),
    val tahunDipilih: TahunTaksiranModel? = null,
    val senaraiPekerjaan: List<Pekerjaan> = emptyList(),
    val senaraiSlip: List<SlipGaji> = emptyList(),
    val error: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@KoinViewModel
class SenaraiSlipViewModel(
    private val slipRepo: SlipGajiRepository,
    private val pekerjaanRepo: PekerjaanRepository,
    private val tahunRepo: TahunTaksiranRepository,
    private val appSession: AppSession,
) : ViewModel() {

    private val tag = "SenaraiSlipVM"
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

                        // Priority: Session (jika valid) > Default (latest)
                        val domainAktif =
                            res.data.find { it.id == sessionTahun?.id } ?: res.data.firstOrNull()

                        // Sync session jika berbeza
                        if (domainAktif != null && domainAktif.id != sessionTahun?.id) {
                            appSession.setTahunAktif(domainAktif)
                        }

                        val modelAktif = domainAktif?.let { TahunTaksiranModel.fromDomain(it) }

                        uiState.update {
                            it.copy(
                                tahunList = mapped,
                                tahunDipilih = modelAktif,
                                isLoading = modelAktif != null // Tetap true jika akan panggil muatData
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
            // Gunakan stream Pekerjaan
            pekerjaanRepo.dapatkanSemua(tahunId).collectLatest { resPekerjaan ->
                when (resPekerjaan) {
                    is Resource.Success -> {
                        val senaraiPekerjaan = resPekerjaan.data
                        uiState.update { it.copy(senaraiPekerjaan = senaraiPekerjaan) }

                        if (senaraiPekerjaan.isEmpty()) {
                            uiState.update { it.copy(senaraiSlip = emptyList(), isLoading = false) }
                        } else {
                            // Ambil slip untuk setiap pekerjaan
                            val slipFlows =
                                senaraiPekerjaan.map { p -> slipRepo.dapatkanSemua(p.id) }
                            combine(slipFlows) { results ->
                                val allSlips = mutableListOf<SlipGaji>()
                                var isAnyLoading = false
                                var error: String? = null

                                results.forEach { res ->
                                    when (res) {
                                        is Resource.Success -> allSlips.addAll(res.data)
                                        is Resource.Loading -> isAnyLoading = true
                                        is Resource.Error -> error = res.error.asString()
                                    }
                                }

                                Triple(allSlips, isAnyLoading, error)
                            }.collectLatest { (slips, isAnyLoading, error) ->
                                uiState.update {
                                    it.copy(
                                        senaraiSlip = slips.sortedByDescending { s -> s.bulan },
                                        isLoading = isAnyLoading,
                                        error = error ?: it.error
                                    )
                                }
                            }
                        }
                    }

                    is Resource.Error -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                error = resPekerjaan.error.asString()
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

    fun pilihTahun(tahun: TahunTaksiranModel) {
        val domain = domainTahunList.find { it.id == tahun.id }
        if (domain != null) {
            appSession.setTahunAktif(domain)
        }
    }

    fun clearError() =
        uiState.update { it.copy(error = null) }
}
