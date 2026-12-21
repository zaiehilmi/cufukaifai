package io.zaie.cufukaifai.core.domain.repository

import io.zaie.cufukaifai.core.domain.model.Pekerjaan
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource

interface PekerjaanRepository {
    fun dapatkanSemua(): FlowResource<List<Pekerjaan>>
    fun dapatkanSemua(tahunId: String): FlowResource<List<Pekerjaan>>
    fun dapatkan(id: String): FlowResource<Pekerjaan?>
    suspend fun tambah(pekerjaan: Pekerjaan): Resource<Pekerjaan>
    suspend fun kemaskini(pekerjaan: Pekerjaan): Resource<Unit>
    suspend fun padam(id: String): Resource<Unit>
}
