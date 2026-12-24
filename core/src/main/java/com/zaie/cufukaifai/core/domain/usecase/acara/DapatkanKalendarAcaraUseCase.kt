package com.zaie.cufukaifai.core.domain.usecase.acara

import com.zaie.cufukaifai.core.domain.model.Pemberitahuan
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.PemberitahuanRepository
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.koin.core.annotation.Factory

data class KalendarData(
    val notifications: List<Pemberitahuan>,
    val receipts: List<Resit>,
    val eventDots: Map<LocalDate, Int>
) {
    fun getItemsForDate(date: LocalDate): List<Any> {
        val notifs = notifications.filter {
            date >= it.tarikhMula && date <= it.tarikhAkhir
        }
        val resits = receipts.filter { it.tarikh == date }
        return (notifs + resits).sortedByDescending {
            when (it) {
                is Pemberitahuan -> it.createdAt.toEpochMilliseconds()
                is Resit -> it.createdAt.toEpochMilliseconds()
                else -> 0L
            }
        }
    }
}

@Factory
class DapatkanKalendarAcaraUseCase(
    private val pemberitahuanRepo: PemberitahuanRepository,
    private val resitRepo: ResitRepository
) {
    operator fun invoke(): FlowResource<KalendarData> {
        return combine(
            pemberitahuanRepo.getPemberitahuanAktif(),
            resitRepo.dapatkanSemua()
        ) { notifRes, resitRes ->
            when {
                notifRes is Resource.Loading || resitRes is Resource.Loading -> Resource.Loading()
                notifRes is Resource.Success && resitRes is Resource.Success -> {
                    val notifications = notifRes.data
                    val receipts = resitRes.data

                    val dots = mutableMapOf<LocalDate, Int>()
                    notifications.forEach { notif ->
                        var current = notif.tarikhMula
                        var days = 0
                        while (current <= notif.tarikhAkhir && days < 366) {
                            dots[current] = (dots[current] ?: 0) + 1
                            current = current.plus(1, DateTimeUnit.DAY)
                            days++
                        }
                    }
                    receipts.forEach { resit ->
                        dots[resit.tarikh] = (dots[resit.tarikh] ?: 0) + 1
                    }

                    Resource.Success(
                        KalendarData(
                            notifications = notifications,
                            receipts = receipts,
                            eventDots = dots
                        )
                    )
                }

                notifRes is Resource.Error -> Resource.Error(notifRes.error)
                resitRes is Resource.Error -> Resource.Error(resitRes.error)
                else -> Resource.Error(
                    com.zaie.cufukaifai.core.domain.model.utils.DataError.Network(
                        "Ralat tidak diketahui"
                    )
                )
            }
        }
    }
}
