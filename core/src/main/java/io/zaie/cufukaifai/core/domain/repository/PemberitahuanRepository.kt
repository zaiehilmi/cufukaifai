package io.zaie.cufukaifai.core.domain.repository

import io.zaie.cufukaifai.core.data.remote.pemberitahuan.PemberitahuanDto
import io.zaie.cufukaifai.core.domain.model.Pemberitahuan
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource

interface PemberitahuanRepository {
    fun getPemberitahuanAktif(): FlowResource<List<Pemberitahuan>>
    suspend fun tambahPemberitahuan(pemberitahuan: PemberitahuanDto): Resource<Pemberitahuan>
    suspend fun kemaskiniPemberitahuan(
        id: String,
        pemberitahuan: PemberitahuanDto
    ): Resource<Pemberitahuan>

    suspend fun padamPemberitahuan(id: String): Resource<Unit>
    suspend fun markAsRead(id: String)
    suspend fun markAsNotified(id: String)
    suspend fun bersihkanIdLama(activeIds: List<String>)
    fun getReadPemberitahuanIds(): FlowResource<Set<String>>
    fun getNotifiedPemberitahuanIds(): FlowResource<Set<String>>
}
