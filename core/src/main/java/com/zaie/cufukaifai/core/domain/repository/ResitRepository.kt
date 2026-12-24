package com.zaie.cufukaifai.core.domain.repository

import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource

interface ResitRepository {
    fun dapatkanSemua(): FlowResource<List<Resit>>
    fun dapatkanSemua(kategoriId: String): FlowResource<List<Resit>>
    fun dapatkanSemuaRebat(rebatId: String): FlowResource<List<Resit>>
    fun dapatkanBagiKategoriDanRebat(
        kategoriIds: List<String>,
        rebatIds: List<String>,
    ): FlowResource<List<Resit>>
    fun dapatkan(id: String): FlowResource<Resit?>
    suspend fun tambah(resit: Resit): Resource<Unit>
    suspend fun kemaskini(resit: Resit): Resource<Unit>
    suspend fun padam(id: String): Resource<Unit>

    /** @return url fail yang disimpan */
    suspend fun muatNaikFail(
        tahun: Int,
        vendor: String,
        namaFail: String,
        bytes: ByteArray
    ): Resource<String>

    fun muatTurunFail(path: String): FlowResource<ByteArray>
    fun muatTurunFailDenganProgress(path: String): FlowResource<ByteArray>
    suspend fun padamFail(url: String): Resource<Unit>
}
