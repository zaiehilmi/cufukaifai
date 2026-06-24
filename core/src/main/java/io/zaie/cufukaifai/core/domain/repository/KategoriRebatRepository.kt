package io.zaie.cufukaifai.core.domain.repository

import io.zaie.cufukaifai.core.domain.model.KategoriRebat
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource

interface KategoriRebatRepository {
    fun getKategoriRebat(tahunId: String): FlowResource<List<KategoriRebat>>
    suspend fun getKategoriRebatById(id: String): Resource<KategoriRebat>
    suspend fun tambah(item: KategoriRebat): Resource<Unit>
    suspend fun tambahBanyak(items: List<KategoriRebat>): Resource<Unit>
    suspend fun kemaskini(item: KategoriRebat): Resource<Unit>
    suspend fun padam(id: String): Resource<Unit>
    fun dapatkanSejarah(nama: String): FlowResource<List<KategoriRebat>>
}
