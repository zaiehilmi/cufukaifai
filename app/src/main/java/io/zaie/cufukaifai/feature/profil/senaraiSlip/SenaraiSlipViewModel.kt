package io.zaie.cufukaifai.feature.profil.senaraiSlip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.Pekerjaan
import io.zaie.cufukaifai.core.domain.model.SlipGaji
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.PekerjaanRepository
import io.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import io.zaie.cufukaifai.core.model.TahunTaksiranModel
import io.zaie.cufukaifai.util.keStringTarikh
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
) : ViewModel() {

    private val _uiState = MutableStateFlow(SenaraiSlipUiState())
    val uiState: StateFlow<SenaraiSlipUiState> = _uiState.asStateFlow()

    init {
        observeTahun()
    }

    private fun observeTahun() {
        viewModelScope.launch {
            tahunRepo.getTahunList().collectLatest { res ->
                when (res) {
                    is Resource.Success -> {
                        val mapped = res.data.map {
                            TahunTaksiranModel(it.id, it.tahun, it.tarikhExpire.keStringTarikh(), 0)
                        }
                        _uiState.update {
                            it.copy(
                                tahunList = mapped,
                                tahunDipilih = it.tahunDipilih ?: mapped.firstOrNull()
                            )
                        }

                        _uiState.value.tahunDipilih?.let { muatData(it.id) }
                    }

                    is Resource.Error -> {
                        _uiState.update { it.copy(isLoading = false, error = res.error.asString()) }
                    }

                    else -> {}
                }
            }
        }
    }

    private fun muatData(tahunId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // 1. Ambil semua pekerjaan untuk tahun ini
            pekerjaanRepo.dapatkanSemua(tahunId).collectLatest { resPekerjaan ->
                when (resPekerjaan) {
                    is Resource.Success -> {
                        val senaraiPekerjaan = resPekerjaan.data
                        _uiState.update { it.copy(senaraiPekerjaan = senaraiPekerjaan) }

                        val allSlips = mutableListOf<SlipGaji>()
                        senaraiPekerjaan.forEach { pekerjaan ->
                            // Tunggu sehingga dapat Success, abaikan Loading
                            val slips = slipRepo.dapatkanSemua(pekerjaan.id)
                                .filter { it is Resource.Success }
                                .first()

                            if (slips is Resource.Success) {
                                allSlips.addAll(slips.data)
                            }
                        }

                        _uiState.update {
                            it.copy(
                                senaraiSlip = allSlips.sortedByDescending { s -> s.bulan },
                                isLoading = false
                            )
                        }
                    }

                    is Resource.Error -> {
                        _uiState.update {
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
        _uiState.update { it.copy(tahunDipilih = tahun) }
        muatData(tahun.id)
    }

    fun clearError() =
        _uiState.update { it.copy(error = null) }
}
