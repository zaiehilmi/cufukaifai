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
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class SenaraiSlipUiState(
    val isLoading: Boolean = true,
    val tahunList: List<TahunTaksiranModel> = emptyList(),
    val tahunDipilih: TahunTaksiranModel? = null,
    val senaraiPekerjaan: List<Pekerjaan> = emptyList(),
    val senaraiSlip: List<SlipGaji> = emptyList(),
    val error: String? = null,
)

@KoinViewModel
class SenaraiSlipViewModel(
    private val slipRepo: SlipGajiRepository,
    private val pekerjaanRepo: PekerjaanRepository,
    private val tahunRepo: TahunTaksiranRepository,
    private val appSession: AppSession,
) : ViewModel() {

    val uiState: StateFlow<SenaraiSlipUiState>
        field = MutableStateFlow(SenaraiSlipUiState())

    private var domainTahunList: List<TahunTaksiran> =
        emptyList()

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
                if (res is Resource.Success) {
                    domainTahunList = res.data
                    val mapped = res.data.map { domain ->
                        TahunTaksiranModel.fromDomain(domain)
                    }

                    // Priority: Session (jika valid) > Default (latest)
                    val domainAktif =
                        res.data.find { it.id == sessionTahun?.id } ?: res.data.firstOrNull()

                    // Sync session jika berbeza
                    if (domainAktif != sessionTahun) {
                        appSession.setTahunAktif(domainAktif)
                    }

                    val modelAktif = domainAktif?.let { TahunTaksiranModel.fromDomain(it) }

                    uiState.update {
                        it.copy(
                            tahunList = mapped,
                            tahunDipilih = modelAktif
                        )
                    }

                    modelAktif?.let { muatData(it.id) }
                } else if (res is Resource.Error) {
                    uiState.update { it.copy(isLoading = false, error = res.error.asString()) }
                }
            }
        }
    }

    private fun muatData(tahunId: String) {
        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true) }

            pekerjaanRepo.dapatkanSemua(tahunId).collectLatest { resPekerjaan ->
                when (resPekerjaan) {
                    is Resource.Success -> {
                        val senaraiPekerjaan = resPekerjaan.data
                        uiState.update { it.copy(senaraiPekerjaan = senaraiPekerjaan) }

                        val allSlips = senaraiPekerjaan.flatMap { pekerjaan ->
                            slipRepo.dapatkanSemua(pekerjaan.id)
                                .filterIsInstance<Resource.Success<List<SlipGaji>>>()
                                .first().data
                        }

                        uiState.update {
                            it.copy(
                                senaraiSlip = allSlips.sortedByDescending { s -> s.bulan },
                                isLoading = false
                            )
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

                    else -> {}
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
