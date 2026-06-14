package io.zaie.cufukaifai.core.data.remote.kategoriPelepasan

import io.github.jan.supabase.postgrest.from
import io.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import io.zaie.cufukaifai.core.data.remote.safeCall
import io.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single

@Single
class KategoriPelepasanRepositoryImpl(
    val dbManager: SupabaseClientManager
) : KategoriPelepasanRepository {

    companion object {
        private const val TABLE = "kategori_pelepasan"
    }

    override fun dapatkanSemua(): FlowResource<List<KategoriPelepasan>> = flow {
        val result = dbManager.safeCall { client ->
            client
                .from(TABLE)
                .select()
                .decodeList<KategoriPelepasanDto>()
                .map { it.toDomain() }
        }

        emit(result)
    }

    override fun dapatkanMengikutTahun(tahunId: String): FlowResource<List<KategoriPelepasan>> =
        flow {
            val result = dbManager.safeCall { client ->
                client
                    .from(TABLE)
                    .select {
                        filter {
                            KategoriPelepasanDto::tahun_id eq tahunId
                        }
                    }
                    .decodeList<KategoriPelepasanDto>()
                    .map { it.toDomain() }
            }
            emit(result)
        }

    override fun dapatkanSejarah(kod: String): FlowResource<List<KategoriPelepasan>> = flow {
        val result = dbManager.safeCall { client ->
            client
                .from(TABLE)
                .select {
                    filter {
                        KategoriPelepasanDto::kod eq kod
                    }
                }
                .decodeList<KategoriPelepasanDto>()
                .map { it.toDomain() }
        }
        emit(result)
    }

    override fun dapatkan(id: String): FlowResource<KategoriPelepasan?> = flow {
        val result = dbManager.safeCall { client ->
            client.from(TABLE)
                .select {
                    filter {
                        KategoriPelepasanDto::id eq id
                    }
                }
                .decodeSingleOrNull<KategoriPelepasanDto>()
                ?.toDomain()

        }

        emit(result)
    }

    override suspend fun tambah(kategori: KategoriPelepasan): Resource<Unit> =
        dbManager.safeCall { client ->
            client.from(TABLE).insert(kategori.toDto().copy(id = null, created_at = null))
        }

    override suspend fun tambahBanyak(senaraiKategori: List<KategoriPelepasan>): Resource<Unit> =
        dbManager.safeCall { client ->
            client.from(TABLE)
                .insert(senaraiKategori.map { it.toDto().copy(id = null, created_at = null) })
        }

    override suspend fun kemaskini(kategori: KategoriPelepasan): Resource<Unit> =
        dbManager.safeCall { client ->
            client.from(TABLE).update(kategori.toDto()) {
                filter {
                    KategoriPelepasanDto::id eq kategori.id
                }
            }
        }

    override suspend fun padam(id: String): Resource<Unit> =
        dbManager.safeCall { client ->
            client.from(TABLE).delete {
                filter {
                    KategoriPelepasanDto::id eq id
                }
            }
        }
}
