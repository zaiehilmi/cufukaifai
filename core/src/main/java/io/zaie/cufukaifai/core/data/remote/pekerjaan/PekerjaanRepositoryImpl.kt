package io.zaie.cufukaifai.core.data.remote.pekerjaan

import io.github.jan.supabase.postgrest.from
import io.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import io.zaie.cufukaifai.core.data.remote.safeCall
import io.zaie.cufukaifai.core.domain.model.Pekerjaan
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.PekerjaanRepository
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single

@Single
class PekerjaanRepositoryImpl(
    private val dbManager: SupabaseClientManager
) : PekerjaanRepository {

    companion object {
        private const val TABLE = "pekerjaan"
    }

    override fun dapatkanSemua(tahunId: String): FlowResource<List<Pekerjaan>> = flow {
        val result = dbManager.safeCall { client ->
            client
                .from(TABLE)
                .select {
                    filter {
                        PekerjaanDto::tahun_id eq tahunId
                    }
                }
                .decodeList<PekerjaanDto>()
                .map { it.toDomain() }
        }

        emit(result)
    }

    override fun dapatkan(id: String): FlowResource<Pekerjaan?> = flow {
        val result = dbManager.safeCall { client ->
            client
                .from(TABLE)
                .select {
                    filter {
                        PekerjaanDto::id eq id
                    }
                }
                .decodeSingleOrNull<PekerjaanDto>()
                ?.toDomain()
        }

        emit(result)
    }

    override suspend fun tambah(pekerjaan: Pekerjaan): Resource<Unit> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .insert(pekerjaan.toDto())
        }


    override suspend fun kemaskini(pekerjaan: Pekerjaan): Resource<Unit> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .update(pekerjaan.toDto()) {
                    filter {
                        PekerjaanDto::id eq pekerjaan.id
                    }
                }
        }

    override suspend fun padam(id: String): Resource<Unit> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .delete {
                    filter {
                        PekerjaanDto::id eq id
                    }
                }
        }
}
