package com.zaie.cufukaifai.core.domain.repository

import com.zaie.cufukaifai.core.domain.model.SlipGaji
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource

interface SlipGajiRepository {
    fun dapatkanSemua(): FlowResource<List<SlipGaji>>
    fun dapatkanSemua(pekerjaanId: String): FlowResource<List<SlipGaji>>
    fun dapatkanBagiTahun(tahunId: String): FlowResource<List<SlipGaji>>
    fun dapatkan(id: String): FlowResource<SlipGaji?>
    suspend fun tambah(slipGaji: SlipGaji): Resource<Unit>
    suspend fun kemaskini(slipGaji: SlipGaji): Resource<Unit>
    suspend fun padam(id: String): Resource<Unit>

    /** @return url fail yang disimpan */
    suspend fun muatNaikFail(
        pekerjaanId: String,
        namaMajikan: String,
        tahun: Int,
        bulan: Int,
        namaFail: String,
        bytes: ByteArray
    ): Resource<String>

    fun muatTurunFail(path: String): FlowResource<ByteArray>
    fun muatTurunFailDenganProgress(path: String): FlowResource<ByteArray>
    suspend fun padamFail(url: String): Resource<Unit>
}
