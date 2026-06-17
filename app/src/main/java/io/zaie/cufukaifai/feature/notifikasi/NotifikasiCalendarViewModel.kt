package io.zaie.cufukaifai.feature.notifikasi.senarai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.Pemberitahuan
import io.zaie.cufukaifai.core.domain.model.Resit
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.PemberitahuanRepository
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.core.annotation.KoinViewModel
import kotlin.time.Clock

data class CalendarUiState(
    val selectedDate: LocalDate,
    val notifications: List<Pemberitahuan> = emptyList(),
    val receipts: List<Resit> = emptyList(),
    val isLoading: Boolean = false
) {
    val itemsForSelectedDate: List<Any>
        get() {
            val notifs = notifications.filter {
                selectedDate >= it.tarikhMula && selectedDate <= it.tarikhAkhir
            }
            val resits = receipts.filter { it.tarikh == selectedDate }
            return (notifs + resits).sortedByDescending {
                when (it) {
                    is Pemberitahuan -> it.createdAt.toEpochMilliseconds()
                    is Resit -> it.createdAt.toEpochMilliseconds()
                    else -> 0L
                }
            }
        }
}

@KoinViewModel
class NotifikasiCalendarViewModel(
    private val pemberitahuanRepo: PemberitahuanRepository,
    private val resitRepo: ResitRepository
) : ViewModel() {

    val uiState: StateFlow<CalendarUiState>
        field = MutableStateFlow(
            CalendarUiState(
                selectedDate = Clock.System.now()
                    .toLocalDateTime(TimeZone.currentSystemDefault()).date
            )
        )

    init {
        muatData()
    }

    private fun muatData() {
        viewModelScope.launch {
            combine(
                pemberitahuanRepo.getPemberitahuanAktif(),
                resitRepo.dapatkanSemua()
            ) { notifRes, resitRes ->
                Pair(notifRes, resitRes)
            }.collect { (notifRes, resitRes) ->
                uiState.update { state ->
                    state.copy(
                        notifications = if (notifRes is Resource.Success) notifRes.data else state.notifications,
                        receipts = if (resitRes is Resource.Success) resitRes.data else state.receipts,
                        isLoading = notifRes is Resource.Loading || resitRes is Resource.Loading
                    )
                }
            }
        }
    }

    fun pilihTarikh(date: LocalDate) {
        uiState.update { it.copy(selectedDate = date) }
    }
}
