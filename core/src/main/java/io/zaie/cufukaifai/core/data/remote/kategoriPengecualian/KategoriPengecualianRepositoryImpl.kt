package io.zaie.cufukaifai.core.data.remote.kategoriPengecualian

import io.github.jan.supabase.postgrest.from
import io.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import io.zaie.cufukaifai.core.data.remote.safeCall
import io.zaie.cufukaifai.core.domain.model.KategoriPengecualian
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.KategoriPengecualianRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single

@Single
class KategoriPengecualianRepositoryImpl(
    private val clientManager: SupabaseClientManager
) : KategoriPengecualianRepository {

    override fun getKategoriPengecualian(tahunId: String): Flow<Resource<List<KategoriPengecualian>>> =
        flow {
            emit(Resource.Loading())
            val result = clientManager.safeCall { client ->
                client.from("kategori_pengecualian")
                    .select {
                        filter {
                            eq("tahun_id", tahunId)
                            eq("aktif", true)
                        }
                    }
                    .decodeList<KategoriPengecualianDto>()
                    .map { it.toDomain() }
                    .sortedBy { it.susunan }
            }
            emit(result)
        }

    override suspend fun getKategoriPengecualianById(id: String): Resource<KategoriPengecualian> {
        return clientManager.safeCall { client ->
            client.from("kategori_pengecualian")
                .select {
                    filter {
                        eq("id", id)
                    }
                }
                .decodeSingle<KategoriPengecualianDto>()
                .toDomain()
        }
    }

    override suspend fun tambah(item: KategoriPengecualian): Resource<Unit> {
        return clientManager.safeCall { client ->
            client.from("kategori_pengecualian").insert(item.toDto())
        }
    }

    override suspend fun tambahBanyak(items: List<KategoriPengecualian>): Resource<Unit> {
        return clientManager.safeCall { client ->
            client.from("kategori_pengecualian").insert(items.map { it.toDto() })
        }
    }

    override suspend fun kemaskini(item: KategoriPengecualian): Resource<Unit> {
        return clientManager.safeCall { client ->
            client.from("kategori_pengecualian").update(item.toDto()) {
                filter { eq("id", item.id) }
            }
        }
    }

    override suspend fun padam(id: String): Resource<Unit> {
        return clientManager.safeCall { client ->
            client.from("kategori_pengecualian").delete {
                filter { eq("id", id) }
            }
        }
    }

    override fun dapatkanSejarah(nama: String): Flow<Resource<List<KategoriPengecualian>>> = flow {
        emit(Resource.Loading())
        val result = clientManager.safeCall { client ->
            client.from("kategori_pengecualian")
                .select {
                    filter {
                        eq("nama", nama)
                    }
                }
                .decodeList<KategoriPengecualianDto>()
                .map { it.toDomain() }
        }
        emit(result)
    }
}
