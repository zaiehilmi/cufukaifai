package io.zaie.cufukaifai.core.domain.repository

import io.zaie.cufukaifai.core.domain.model.KategoriRebat
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import kotlinx.coroutines.flow.Flow

interface KategoriRebatRepository {
    fun getKategoriRebat(tahunId: String): Flow<Resource<List<KategoriRebat>>>
    suspend fun getKategoriRebatById(id: String): Resource<KategoriRebat>
    suspend fun tambah(item: KategoriRebat): Resource<Unit>
    suspend fun tambahBanyak(items: List<KategoriRebat>): Resource<Unit>
    suspend fun kemaskini(item: KategoriRebat): Resource<Unit>
    suspend fun padam(id: String): Resource<Unit>
    fun dapatkanSejarah(nama: String): Flow<Resource<List<KategoriRebat>>>
}
