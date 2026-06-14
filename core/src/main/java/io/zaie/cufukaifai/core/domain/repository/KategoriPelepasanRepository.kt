package io.zaie.cufukaifai.core.domain.repository

import io.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource

interface KategoriPelepasanRepository {
    fun dapatkanSemua(): FlowResource<List<KategoriPelepasan>>
    fun dapatkanMengikutTahun(tahunId: String): FlowResource<List<KategoriPelepasan>>
    fun dapatkanSejarah(kod: String): FlowResource<List<KategoriPelepasan>>
    fun dapatkan(id: String): FlowResource<KategoriPelepasan?>
    suspend fun tambah(kategori: KategoriPelepasan): Resource<Unit>
    suspend fun tambahBanyak(senaraiKategori: List<KategoriPelepasan>): Resource<Unit>
    suspend fun kemaskini(kategori: KategoriPelepasan): Resource<Unit>
    suspend fun padam(id: String): Resource<Unit>
}
