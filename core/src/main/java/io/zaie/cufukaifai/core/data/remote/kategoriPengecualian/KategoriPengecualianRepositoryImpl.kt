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
}
