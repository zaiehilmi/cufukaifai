package io.zaie.cufukaifai.feature.notifikasi.senarai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.Pemberitahuan
import io.zaie.cufukaifai.core.domain.model.Resit
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.PemberitahuanRepository
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import io.zaie.cufukaifai.core.util.sekarang
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import org.koin.core.annotation.KoinViewModel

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

    val eventDots: Map<LocalDate, Int>
        get() {
            val dots = mutableMapOf<LocalDate, Int>()

            // Untuk Notifikasi - tambah titik untuk setiap hari dalam julat
            notifications.forEach { notif ->
                var current = notif.tarikhMula
                while (current <= notif.tarikhAkhir) {
                    dots[current] = (dots[current] ?: 0) + 1
                    // Limit kepada satu bulan paparan sahaja untuk performance jika perlu
                    // Tapi biasanya julat notifikasi tidaklah terlalu panjang
                    current = current.plus(1, DateTimeUnit.DAY)
                }
            }

            // Untuk Resit
            receipts.forEach { resit ->
                dots[resit.tarikh] = (dots[resit.tarikh] ?: 0) + 1
            }

            return dots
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
                selectedDate = sekarang()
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

    fun padamPemberitahuan(id: String) {
        viewModelScope.launch {
            pemberitahuanRepo.padamPemberitahuan(id)
            muatData()
        }
    }
}
