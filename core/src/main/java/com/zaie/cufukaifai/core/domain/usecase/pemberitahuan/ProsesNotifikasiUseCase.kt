package com.zaie.cufukaifai.core.domain.usecase.pemberitahuan

import com.zaie.cufukaifai.core.domain.model.Pemberitahuan
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.PemberitahuanRepository
import com.zaie.cufukaifai.core.domain.util.Notifier
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import org.koin.core.annotation.Factory

data class StatusPemberitahuan(
    val active: List<Pemberitahuan>,
    val readIds: Set<String>,
    val notifiedIds: Set<String>
)

@Factory
class ProsesNotifikasiUseCase(
    private val pemberitahuanRepo: PemberitahuanRepository,
    private val notifier: Notifier
) {
    operator fun invoke(): FlowResource<StatusPemberitahuan> {
        return combine(
            pemberitahuanRepo.getPemberitahuanAktif(),
            pemberitahuanRepo.getReadPemberitahuanIds(),
            pemberitahuanRepo.getNotifiedPemberitahuanIds()
        ) { activeRes, readRes, notifiedRes ->
            if (activeRes is Resource.Success && readRes is Resource.Success && notifiedRes is Resource.Success) {
                Resource.Success(
                    StatusPemberitahuan(
                        active = activeRes.data,
                        readIds = readRes.data,
                        notifiedIds = notifiedRes.data
                    )
                )
            } else if (activeRes is Resource.Loading || readRes is Resource.Loading || notifiedRes is Resource.Loading) {
                Resource.Loading()
            } else {
                Resource.Error(com.zaie.cufukaifai.core.domain.model.utils.DataError.Network("Gagal memuat notifikasi"))
            }
        }.onEach { res ->
            if (res is Resource.Success) {
                val data = res.data
                val activeIds = data.active.map { it.id }
                pemberitahuanRepo.bersihkanIdLama(activeIds)

                data.active.forEach { p ->
                    if (p.hantarNotifikasiSistem &&
                        p.id !in data.notifiedIds &&
                        p.id !in data.readIds
                    ) {
                        val dipaparkan = notifier.showNotification(
                            id = p.id,
                            tajuk = p.tajuk,
                            kandungan = p.subTajuk ?: p.kandungan
                        )
                        if (dipaparkan) {
                            pemberitahuanRepo.markAsNotified(p.id)
                        }
                    }
                }
            }
        }
    }
}
