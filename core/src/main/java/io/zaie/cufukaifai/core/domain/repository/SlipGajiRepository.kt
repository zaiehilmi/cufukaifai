package io.zaie.cufukaifai.core.domain.repository

import io.zaie.cufukaifai.core.domain.model.SlipGaji
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource

interface SlipGajiRepository {
    fun dapatkanSemua(pekerjaanId: String): FlowResource<List<SlipGaji>>
    fun dapatkan(id: String): FlowResource<SlipGaji?>
    suspend fun tambah(slipGaji: SlipGaji): Resource<Unit>
    suspend fun kemaskini(slipGaji: SlipGaji): Resource<Unit>
    suspend fun padam(id: String): Resource<Unit>
}
