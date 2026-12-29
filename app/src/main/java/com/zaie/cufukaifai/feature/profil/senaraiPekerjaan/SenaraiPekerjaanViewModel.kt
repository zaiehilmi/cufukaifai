package com.zaie.cufukaifai.feature.profil.senaraiPekerjaan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.domain.model.Pekerjaan
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.PekerjaanRepository
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class SenaraiPekerjaanUiState(
    val isLoading: Boolean = false,
    val tahunList: List<TahunTaksiran> = emptyList(),
    val senaraiPekerjaan: List<Pekerjaan> = emptyList(),
    val error: UiText? = null
)

@KoinViewModel
class SenaraiPekerjaanViewModel(
    private val pekerjaanRepository: PekerjaanRepository,
    private val tahunTaksiranRepository: TahunTaksiranRepository
) : ViewModel() {

    val uiState: StateFlow<SenaraiPekerjaanUiState>
        field = MutableStateFlow(SenaraiPekerjaanUiState())

    init {
        muatSemuaData()
    }

    private fun muatSemuaData() {
        // Kita muat tahun dahulu untuk dapatkan context tahun (id dsb)
        // Kemudian muat semua pekerjaan untuk timeline
        combine(
            tahunTaksiranRepository.getTahunList(),
            pekerjaanRepository.dapatkanSemua()
        ) { tahunRes, pekerjaanRes ->
            val isLoading = tahunRes is Resource.Loading || pekerjaanRes is Resource.Loading
            val error = (tahunRes as? Resource.Error)?.error?.toUiText()
                ?: (pekerjaanRes as? Resource.Error)?.error?.toUiText()

            val tahunList = (tahunRes as? Resource.Success)?.data ?: emptyList()
            val pekerjaanList = (pekerjaanRes as? Resource.Success)?.data ?: emptyList()

            // Sort pekerjaan: Terbaru di atas (makin ke bawah makin lama)
            // Prioritize tarikhMula, then createdAt
            val sortedPekerjaan = pekerjaanList.sortedWith(
                compareByDescending<Pekerjaan> { it.tarikhMula }.thenByDescending { it.createdAt }
            )

            uiState.update {
                it.copy(
                    isLoading = isLoading,
                    tahunList = tahunList.sortedByDescending { t -> t.tahun },
                    senaraiPekerjaan = sortedPekerjaan,
                    error = error
                )
            }
        }.launchIn(viewModelScope)
    }

    fun padamPekerjaan(id: String) {
        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true) }
            val result = pekerjaanRepository.padam(id)
            if (result is Resource.Error) {
                uiState.update { it.copy(isLoading = false, error = result.error.toUiText()) }
            }
            // Refresh automatik sebab flow didengari dalam init
        }
    }
}
