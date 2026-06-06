package io.zaie.cufukaifai.core.data.remote.resit

import io.github.jan.supabase.postgrest.from
import io.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import io.zaie.cufukaifai.core.data.remote.safeCall
import io.zaie.cufukaifai.core.domain.model.Resit
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single

@Single
class ResitRepositoryImpl(
    private val dbManager: SupabaseClientManager
) : ResitRepository {

    companion object {
        private const val TABLE = "resit"
    }

    override fun dapatkanSemua(kategoriId: String): FlowResource<List<Resit>> = flow {
        val result = dbManager.safeCall { client ->
            client
                .from(TABLE)
                .select {
                    filter {
                        ResitDto::kategori_id eq kategoriId
                    }
                }
                .decodeList<ResitDto>()
                .map { it.toDomain() }

        }
        emit(result)
    }

    override fun dapatkan(id: String): FlowResource<Resit?> = flow {
        val result = dbManager.safeCall { client ->
            client
                .from(TABLE)
                .select {
                    filter {
                        ResitDto::id eq id
                    }
                }
                .decodeSingleOrNull<ResitDto>()
                ?.toDomain()
        }

        emit(result)
    }

    override suspend fun tambah(resit: Resit): Resource<Unit> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .insert(resit.toDto())
        }

    override suspend fun kemaskini(resit: Resit): Resource<Unit> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .update(resit.toDto()) {
                    filter {
                        ResitDto::id eq resit.id
                    }
                }
        }


    override suspend fun padam(id: String): Resource<Unit> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .delete {
                    filter {
                        ResitDto::id eq id
                    }
                }
        }
}
