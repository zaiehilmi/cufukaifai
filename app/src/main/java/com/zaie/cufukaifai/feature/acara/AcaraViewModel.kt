package com.zaie.cufukaifai.feature.acara

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.PemberitahuanRepository
import com.zaie.cufukaifai.core.domain.usecase.acara.DapatkanKalendarAcaraUseCase
import com.zaie.cufukaifai.core.domain.usecase.acara.KalendarData
import com.zaie.cufukaifai.core.util.sekarang
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import org.koin.core.annotation.KoinViewModel

data class CalendarUiState(
    val selectedDate: LocalDate,
    val data: KalendarData? = null,
    val isLoading: Boolean = false
) {
    val itemsForSelectedDate: List<Any>
        get() = data?.getItemsForDate(selectedDate) ?: emptyList()

    val eventDots: Map<LocalDate, Int>
        get() = data?.eventDots ?: emptyMap()
}

@KoinViewModel
class AcaraViewModel(
    private val pemberitahuanRepo: PemberitahuanRepository,
    private val dapatkanKalendarAcaraUseCase: DapatkanKalendarAcaraUseCase
) : ViewModel() {

    var scrollIndex = 0
    var scrollOffset = 0

    val uiState: StateFlow<CalendarUiState>
        field = MutableStateFlow(
            CalendarUiState(
                selectedDate = sekarang()
                    .toLocalDateTime(TimeZoneContext.System.currentTimeZone()).date
            )
        )

    init {
        muatData()
    }

    private fun muatData() {
        viewModelScope.launch {
            dapatkanKalendarAcaraUseCase().collect { res ->
                when (res) {
                    is Resource.Success -> {
                        uiState.update { it.copy(data = res.data, isLoading = false) }
                    }

                    is Resource.Loading -> {
                        uiState.update { it.copy(isLoading = true) }
                    }

                    is Resource.Error -> {
                        uiState.update { it.copy(isLoading = false) }
                    }
                }
            }
        }
    }

    fun pilihTarikh(date: LocalDate) {
        uiState.update { it.copy(selectedDate = date) }
    }

    fun padamPemberitahuan(id: String) {
        viewModelScope.launch {
            pemberitahuanRepo.padamPemberitahuan(id)
        }
    }

    fun ingatkanLagi(id: String) {
        viewModelScope.launch {
            pemberitahuanRepo.resetStatusNotifikasi(id)
        }
    }
}
