package com.zaie.cufukaifai.core.data.remote.tahunTaksiran

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import com.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.data.remote.safeCall
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.adalahDipadam
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import com.zaie.cufukaifai.core.model.CreateTahunRequest
import com.zaie.cufukaifai.core.util.sekarang
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.koin.core.annotation.Single

@OptIn(ExperimentalCoroutinesApi::class)
@Single
class TahunTaksiranRepositoryImpl(
    private val dbManager: SupabaseClientManager,
) : TahunTaksiranRepository {

    companion object {
        private const val TABLE = "tahun_taksiran"
    }

    private val refreshTrigger = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }
    private val trigger = combine(refreshTrigger, dbManager.client.filterNotNull()) { _, _ -> }

    private suspend fun refresh() {
        refreshTrigger.emit(Unit)
    }

    override fun getTahunList(): FlowResource<List<TahunTaksiran>> =
        trigger.flatMapLatest {
            flow {
                emit(Resource.Loading())
                val result = dbManager.safeCall { client ->
                    client
                        .from(TABLE)
                        .select {
                            order("tahun", order = Order.DESCENDING)
                        }
                        .decodeList<TahunTaksiranDto>()
                        .map { it.toDomain() }
                        .filter { !it.adalahDipadam }
                }
                emit(result)
            }
        }

    override fun getTahunDipadamList(): FlowResource<List<TahunTaksiran>> =
        trigger.flatMapLatest {
            flow {
                emit(Resource.Loading())
                emit(dapatkanSenaraiTahunDipadam())
            }
        }

    override suspend fun dapatkanSenaraiTahunDipadam(): Resource<List<TahunTaksiran>> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .select {
                    order("tahun", order = Order.DESCENDING)
                }
                .decodeList<TahunTaksiranDto>()
                .map { it.toDomain() }
                .filter { it.adalahDipadam }
                .sortedByDescending { it.deletedAt }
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
        }.also { res ->
            if (res is Resource.Success) refresh()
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
        }.also { res ->
            if (res is Resource.Success) refresh()
        }

    override suspend fun softDeleteTahun(id: String): Resource<TahunTaksiran> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .update(buildJsonObject { put("deleted_at", sekarang().toString()) }) {
                    filter {
                        TahunTaksiranDto::id eq id
                    }
                    select()
                }
                .decodeSingle<TahunTaksiranDto>()
                .toDomain()
        }.also { res ->
            if (res is Resource.Success) refresh()
        }

    override suspend fun pulihkanTahun(id: String): Resource<TahunTaksiran> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .update(buildJsonObject { put("deleted_at", JsonNull) }) {
                    filter {
                        TahunTaksiranDto::id eq id
                    }
                    select()
                }
                .decodeSingle<TahunTaksiranDto>()
                .toDomain()
        }.also { res ->
            if (res is Resource.Success) refresh()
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
            Unit
        }.also { res ->
            if (res is Resource.Success) refresh()
        }
}
