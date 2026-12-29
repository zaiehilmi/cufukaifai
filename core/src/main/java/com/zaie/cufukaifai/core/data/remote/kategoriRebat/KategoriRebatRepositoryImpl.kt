package com.zaie.cufukaifai.core.data.remote.kategoriRebat

import io.github.jan.supabase.postgrest.from
import com.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import com.zaie.cufukaifai.core.data.remote.safeCall
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.KategoriRebatRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single

@OptIn(ExperimentalCoroutinesApi::class)
@Single
class KategoriRebatRepositoryImpl(
    private val clientManager: SupabaseClientManager
) : KategoriRebatRepository {

    override fun getKategoriRebat(tahunId: String): FlowResource<List<KategoriRebat>> =
        clientManager.client.filterNotNull().flatMapLatest {
            flow {
                emit(Resource.Loading())
                val result = clientManager.safeCall { client ->
                    client.from("kategori_rebat")
                        .select {
                            filter {
                                eq("tahun_id", tahunId)
                                eq("aktif", true)
                            }
                        }
                        .decodeList<KategoriRebatDto>()
                        .map { it.toDomain() }
                        .sortedBy { it.susunan }
                }
                emit(result)
            }
        }

    override suspend fun getKategoriRebatById(id: String): Resource<KategoriRebat> {
        return clientManager.safeCall { client ->
            client.from("kategori_rebat")
                .select {
                    filter {
                        eq("id", id)
                    }
                }
                .decodeSingle<KategoriRebatDto>()
                .toDomain()
        }
    }

    override suspend fun tambah(item: KategoriRebat): Resource<Unit> {
        return clientManager.safeCall { client ->
            client.from("kategori_rebat").insert(item.toDto().copy(id = null, created_at = null))
        }
    }

    override suspend fun tambahBanyak(items: List<KategoriRebat>): Resource<Unit> {
        return clientManager.safeCall { client ->
            client.from("kategori_rebat").insert(items.map { it.toDto().copy(id = null, created_at = null) })
        }
    }

    override suspend fun kemaskini(item: KategoriRebat): Resource<Unit> {
        return clientManager.safeCall { client ->
            client.from("kategori_rebat").update(item.toDto()) {
                filter { eq("id", item.id) }
            }
        }
    }

    override suspend fun padam(id: String): Resource<Unit> {
        return clientManager.safeCall { client ->
            client.from("kategori_rebat").delete {
                filter { eq("id", id) }
            }
        }
    }

    override fun dapatkanSejarah(nama: String): FlowResource<List<KategoriRebat>> =
        clientManager.client.filterNotNull().flatMapLatest {
            flow {
                emit(Resource.Loading())
                val result = clientManager.safeCall { client ->
                    client.from("kategori_rebat")
                        .select {
                            filter {
                                eq("nama", nama)
                            }
                        }
                        .decodeList<KategoriRebatDto>()
                        .map { it.toDomain() }
                }
                emit(result)
            }
        }
}
