package io.zaie.cufukaifai.core.data.remote.tahunTaksiran

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import io.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import io.zaie.cufukaifai.core.data.remote.safeCall
import io.zaie.cufukaifai.core.domain.model.TahunTaksiran
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import io.zaie.cufukaifai.core.model.CreateTahunRequest
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TahunTaksiranRepositoryImpl @Inject constructor(
    private val dbManager: SupabaseClientManager,
) : TahunTaksiranRepository {

    companion object {
        private const val TABLE = "tahun_taksiran"
    }

    override fun getTahunList(): FlowResource<List<TahunTaksiran>> = flow {
        val result = dbManager.safeCall { client ->
            client
                .from(TABLE)
                .select {
                    order("tahun", order = Order.DESCENDING)
                }
                .decodeList<TahunTaksiranDto>()
                .map { it.toDomain() }
        }

        emit(result)
    }

    override suspend fun getTahunById(id: String): Resource<TahunTaksiran?> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .select {
                    filter {
                        TahunTaksiranDto::id eq id
                    }
                }
                .decodeSingleOrNull<TahunTaksiranDto>()
                ?.toDomain()
        }


    override suspend fun createTahun(request: CreateTahunRequest): Resource<TahunTaksiran> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .insert(request) {
                    select()
                }
                .decodeSingle<TahunTaksiranDto>()
                .toDomain()
        }


    override suspend fun updateStatus(id: String, status: TahunStatus): Resource<TahunTaksiran> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .update(mapOf("status" to status.toDto().name.lowercase())) {
                    filter {
                        TahunTaksiranDto::id eq id
                    }
                    select()
                }
                .decodeSingle<TahunTaksiranDto>()
                .toDomain()
        }

    override suspend fun deleteTahun(id: String): Resource<Unit> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .delete {
                    filter {
                        TahunTaksiranDto::id eq id
                    }
                }
        }
}
