package com.zaie.cufukaifai.core.data.remote.pekerjaan

import io.github.jan.supabase.postgrest.from
import com.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import com.zaie.cufukaifai.core.data.remote.safeCall
import com.zaie.cufukaifai.core.domain.model.Pekerjaan
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.PekerjaanRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single

@OptIn(ExperimentalCoroutinesApi::class)
@Single
class PekerjaanRepositoryImpl(
    private val dbManager: SupabaseClientManager
) : PekerjaanRepository {

    companion object {
        private const val TABLE = "pekerjaan"
    }

    private val refreshTrigger = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }
    private val trigger = combine(refreshTrigger, dbManager.client.filterNotNull()) { _, _ -> }

    private suspend fun refresh() {
        refreshTrigger.emit(Unit)
    }

    override fun dapatkanSemua(): FlowResource<List<Pekerjaan>> =
        trigger.flatMapLatest {
            flow {
                emit(Resource.Loading())
                val result = dbManager.safeCall { client ->
                    client
                        .from(TABLE)
                        .select()
                        .decodeList<PekerjaanDto>()
                        .map { it.toDomain() }
                }

                emit(result)
            }
        }

    override fun dapatkanSemua(tahunId: String): FlowResource<List<Pekerjaan>> =
        trigger.flatMapLatest {
            flow {
                emit(Resource.Loading())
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
        }

    override fun dapatkan(id: String): FlowResource<Pekerjaan?> = trigger.flatMapLatest {
        flow {
            emit(Resource.Loading())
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
    }

    override suspend fun tambah(pekerjaan: Pekerjaan): Resource<Pekerjaan> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .insert(pekerjaan.toDto()) {
                    select()
                }
                .decodeSingle<PekerjaanDto>()
                .toDomain()
        }.also { res ->
            if (res is Resource.Success) refresh()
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
            Unit
        }.also { res ->
            if (res is Resource.Success) refresh()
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
            Unit
        }.also { res ->
            if (res is Resource.Success) refresh()
        }
}
