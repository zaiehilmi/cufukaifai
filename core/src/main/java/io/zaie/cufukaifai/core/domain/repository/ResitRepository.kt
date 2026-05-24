package io.zaie.cufukaifai.core.domain.repository

import io.zaie.cufukaifai.core.domain.model.Resit
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource

interface ResitRepository {
    fun dapatkanSemua(kategoriId: String): FlowResource<List<Resit>>
    fun dapatkan(id: String): FlowResource<Resit?>
    suspend fun tambah(resit: Resit): Resource<Unit>
    suspend fun kemaskini(resit: Resit): Resource<Unit>
    suspend fun padam(id: String): Resource<Unit>
}
