package com.zaie.cufukaifai.feature.tetapan.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import com.zaie.cufukaifai.core.domain.repository.KategoriRebatRepository
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import com.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import com.zaie.cufukaifai.core.model.CreateTahunRequest
import com.zaie.cufukaifai.core.util.tarikhHariIni
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class UrusTahunUiState(
    val isLoading: Boolean = false,
    val tahunList: List<TahunTaksiran> = emptyList(),
    val error: UiText? = null,
    val selectedYear: Int? = null,
    val availableYears: List<Int> = emptyList(),
    val formTahun: String = "",
    val formTarikhMula: String = "",
    val formTarikhAkhir: String = "",
    val formTarikhExpire: String = "",
    val formTarikhAkhirTuntutan: String? = null,
    val isSubmitting: Boolean = false,
) {
    val isFormValid: Boolean
        get() = selectedYear != null
}

@KoinViewModel
class UrusTahunViewModel(
    private val repository: TahunTaksiranRepository,
    private val kategoriRepo: KategoriPelepasanRepository,
    private val rebatRepo: KategoriRebatRepository,
    private val resitRepo: ResitRepository,
    private val slipRepo: SlipGajiRepository,
) : ViewModel() {

    val uiState: StateFlow<UrusTahunUiState>
        field = MutableStateFlow(UrusTahunUiState())

    init {
        loadTahunList()
        calculateAvailableYears()
    }

    private fun calculateAvailableYears() {
        val currentYear = tarikhHariIni().year
        val years = ((currentYear - 7)..(currentYear + 2)).toList().reversed()
        uiState.update { it.copy(availableYears = years) }
    }

    fun loadTahunList() {
        viewModelScope.launch {
            repository.getTahunList()
                .onStart {
                    uiState.update { it.copy(isLoading = true, error = null) }
                }
                .catch { e ->
                    uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message?.takeIf { m -> m.isNotBlank() }?.let(UiText::Dynamic)
                                ?: UiText.of(R.string.error_unknown),
                        )
                    }
                }
                .collect { resource ->
                    resource.fold(
                        onSuccess = { list ->
                            uiState.update { it.copy(isLoading = false, tahunList = list) }
                        },
                        onError = { error ->
                            uiState.update { it.copy(isLoading = false, error = error.toUiText()) }
                        }
                    )
                }
        }
    }

    // ── Form inputs ──
    fun setFormTahun(year: Int) {
        val tarikhMula = "$year-01-01"
        val tarikhAkhir = "$year-12-31"
        val expireYear = year + 7
        val tarikhExpire =
            "$expireYear-04-30" // Contoh: Deadline e-BE biasanya April tahun berikutnya+6?
        // Tapi user minta 7 tahun selepas tahun dipilih. 
        // "tarikh expire pulak buat dia 7 tahun selepas tahun yang dipilih"
        // Jika pilih 2025, expire 2032. Biasanya 31 Disember atau 30 April.
        // Saya buat 31 Disember mengikut kebiasaan rekod 7 tahun.
        val tarikhExpireFinal = "$expireYear-12-31"

        uiState.update {
            it.copy(
                selectedYear = year,
                formTahun = year.toString(),
                formTarikhMula = tarikhMula,
                formTarikhAkhir = tarikhAkhir,
                formTarikhExpire = tarikhExpireFinal
            )
        }
    }

    fun setFormTarikhMula(value: String) =
        uiState.update { it.copy(formTarikhMula = value) }

    fun setFormTarikhAkhir(value: String) =
        uiState.update { it.copy(formTarikhAkhir = value) }

    fun setFormTarikhExpire(value: String) =
        uiState.update { it.copy(formTarikhExpire = value) }

    fun setFormTarikhAkhirTuntutan(value: String?) =
        uiState.update { it.copy(formTarikhAkhirTuntutan = value) }

    fun resetForm() {
        uiState.update {
            it.copy(
                selectedYear = null,
                formTahun = "",
                formTarikhMula = "",
                formTarikhAkhir = "",
                formTarikhExpire = "",
                formTarikhAkhirTuntutan = null,
            )
        }
    }

    // ── Actions ──
    fun tambahTahun(onSuccess: (TahunTaksiran) -> Unit) {
        val state = uiState.value
        if (!state.isFormValid) return

        viewModelScope.launch {
            uiState.update { it.copy(isSubmitting = true, error = null) }

            val result = repository.createTahun(
                CreateTahunRequest(
                    tahun = state.formTahun.toInt(),
                    tarikhMula = state.formTarikhMula,
                    tarikhAkhir = state.formTarikhAkhir,
                    tarikhExpire = state.formTarikhExpire,
                    tarikhAkhirTuntutan = state.formTarikhAkhirTuntutan
                )
            )

            result.fold(
                onSuccess = { tahunBaru ->
                    uiState.update { it.copy(isSubmitting = false) }
                    resetForm()
                    onSuccess(tahunBaru)
                },
                onError = { error ->
                    uiState.update {
                        it.copy(
                            isSubmitting = false,
                            error = error.toUiText(),
                        )
                    }
                }
            )
        }
    }

    fun finalizeTahun(id: String) {
        updateStatus(id, TahunStatus.FINALIZED)
    }

    fun archiveTahun(id: String) {
        updateStatus(id, TahunStatus.ARCHIVED)
    }

    fun revertToDraft(id: String) {
        updateStatus(id, TahunStatus.DRAFT)
    }

    private fun updateStatus(id: String, status: TahunStatus) {
        viewModelScope.launch {
            uiState.update { it.copy(error = null) }
            val result = repository.updateStatus(id, status)
            result.fold(
                onSuccess = {},
                onError = { error ->
                    uiState.update {
                        it.copy(error = error.toUiText())
                    }
                }
            )
        }
    }

    fun deleteTahun(id: String) {
        viewModelScope.launch {
            val katRes = kategoriRepo.dapatkanMengikutTahun(id).first { it !is Resource.Loading }
            val rebRes = rebatRepo.getKategoriRebat(id).first { it !is Resource.Loading }
            val katIds = (katRes as? Resource.Success)?.data?.map { it.id }.orEmpty()
            val rebIds = (rebRes as? Resource.Success)?.data?.map { it.id }.orEmpty()
            val resitRes = resitRepo.dapatkanBagiKategoriDanRebat(katIds, rebIds)
                .first { it !is Resource.Loading }
            if (resitRes is Resource.Success) {
                resitRes.data.mapNotNull { it.gambarUrl }.forEach { resitRepo.padamFail(it) }
            }
            val slipRes = slipRepo.dapatkanBagiTahun(id).first { it !is Resource.Loading }
            if (slipRes is Resource.Success) {
                slipRes.data.mapNotNull { it.dokumenUrl }.forEach { slipRepo.padamFail(it) }
            }
            val result = repository.deleteTahun(id)
            result.fold(
                onSuccess = {},
                onError = { error ->
                    uiState.update {
                        it.copy(error = error.toUiText())
                    }
                }
            )
        }
    }

    fun dismissError() =
        uiState.update { it.copy(error = null) }
}
