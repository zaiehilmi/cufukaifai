package io.zaie.cufukaifai.core.domain.repository

import io.zaie.cufukaifai.core.domain.model.KategoriPengecualian
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import kotlinx.coroutines.flow.Flow

interface KategoriPengecualianRepository {
    fun getKategoriPengecualian(tahunId: String): Flow<Resource<List<KategoriPengecualian>>>
    suspend fun getKategoriPengecualianById(id: String): Resource<KategoriPengecualian>
    suspend fun tambah(item: KategoriPengecualian): Resource<Unit>
    suspend fun tambahBanyak(items: List<KategoriPengecualian>): Resource<Unit>
    suspend fun kemaskini(item: KategoriPengecualian): Resource<Unit>
    suspend fun padam(id: String): Resource<Unit>
    fun dapatkanSejarah(nama: String): Flow<Resource<List<KategoriPengecualian>>>
}
