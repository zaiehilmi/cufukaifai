package com.zaie.cufukaifai.feature.profil.slipGaji

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.data.session.AppSession
import com.zaie.cufukaifai.core.domain.model.Pekerjaan
import com.zaie.cufukaifai.core.domain.model.SlipGaji
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.pilihTahunLalai
import com.zaie.cufukaifai.core.domain.model.sudahBermula
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.PekerjaanRepository
import com.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import com.zaie.cufukaifai.core.model.TahunTaksiranModel
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

data class YearData(
    val tahun: TahunTaksiranModel,
    val slips: List<SlipGaji>,
    val summary: SlipSummary
)

data class SenaraiSlipUiState(
    val isLoading: Boolean = false,
    val senaraiTahunData: List<YearData> = emptyList(),
    val senaraiPekerjaan: List<Pekerjaan> = emptyList(),
    val tahunAktif: TahunTaksiranModel? = null,
    val error: UiText? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@KoinViewModel
class SenaraiSlipViewModel(
    private val pekerjaanRepo: PekerjaanRepository,
    private val slipRepo: SlipGajiRepository,
    private val tahunRepo: TahunTaksiranRepository,
    private val appSession: AppSession,
) : ViewModel() {

    var scrollIndex = 0
    var scrollOffset = 0

    val uiState: StateFlow<SenaraiSlipUiState>
        field = MutableStateFlow(SenaraiSlipUiState(isLoading = true))

    init {
        muatSemuaData()
    }

    private fun muatSemuaData() {
        viewModelScope.launch {
            combine(
                tahunRepo.getTahunList(),
                pekerjaanRepo.dapatkanSemua(),
                slipRepo.dapatkanSemua(),
                appSession.tahunAktif
            ) { tahunRes, pekerjaanRes, slipRes, sessionTahun ->
                DataPack(tahunRes, pekerjaanRes, slipRes, sessionTahun)
            }.collectLatest { pack ->
                val isLoading = pack.tahunRes is Resource.Loading ||
                        pack.pekerjaanRes is Resource.Loading ||
                        pack.slipRes is Resource.Loading

                if (isLoading) {
                    uiState.update { it.copy(isLoading = true) }
                    return@collectLatest
                }

                if (pack.tahunRes is Resource.Error || pack.pekerjaanRes is Resource.Error || pack.slipRes is Resource.Error) {
                    val error = (pack.tahunRes as? Resource.Error)?.error?.toUiText()
                        ?: (pack.pekerjaanRes as? Resource.Error)?.error?.toUiText()
                        ?: (pack.slipRes as? Resource.Error)?.error?.toUiText()
                    uiState.update { it.copy(isLoading = false, error = error) }
                    return@collectLatest
                }

                val domainTahunList = (pack.tahunRes as Resource.Success).data.filter { it.sudahBermula() }
                val allPekerjaan = (pack.pekerjaanRes as Resource.Success).data
                val allSlips = (pack.slipRes as Resource.Success).data

                val yearDataList = domainTahunList.map { domainTahun ->
                    val tahunModel = TahunTaksiranModel.fromDomain(domainTahun)
                    val slipsForYear = allSlips.filter { it.tahunId == domainTahun.id }

                    val totalGajiKasar = slipsForYear.sumOf { it.gajiKasar }
                    val totalKWSP = slipsForYear.sumOf { it.kwsp }
                    val totalSocso = slipsForYear.sumOf { it.socso }
                    val totalPCB = slipsForYear.sumOf { it.pcb }
                    val totalGajiBersih = totalGajiKasar - totalKWSP - totalSocso - totalPCB

                    YearData(
                        tahun = tahunModel,
                        slips = slipsForYear,
                        summary = SlipSummary(
                            totalGajiKasar = totalGajiKasar,
                            totalKWSP = totalKWSP,
                            totalSocso = totalSocso,
                            totalPCB = totalPCB,
                            totalGajiBersih = totalGajiBersih
                        )
                    )
                }.sortedBy { it.tahun.tahun }

                val modelAktif = pack.sessionTahun
                    ?.takeIf { it.sudahBermula() }
                    ?.let { TahunTaksiranModel.fromDomain(it) }
                    ?: domainTahunList.pilihTahunLalai()?.let { TahunTaksiranModel.fromDomain(it) }

                uiState.update {
                    it.copy(
                        isLoading = false,
                        senaraiTahunData = yearDataList,
                        senaraiPekerjaan = allPekerjaan,
                        tahunAktif = modelAktif
                    )
                }
            }
        }
    }

    fun clearError() =
        uiState.update { it.copy(error = null) }
}

private data class DataPack(
    val tahunRes: Resource<List<TahunTaksiran>>,
    val pekerjaanRes: Resource<List<Pekerjaan>>,
    val slipRes: Resource<List<SlipGaji>>,
    val sessionTahun: TahunTaksiran?
)
