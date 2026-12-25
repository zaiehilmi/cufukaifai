package com.zaie.cufukaifai.core.data.remote.resit

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import com.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import com.zaie.cufukaifai.core.data.remote.downloadWithProgress
import com.zaie.cufukaifai.core.data.remote.safeCall
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import org.koin.core.annotation.Single

@OptIn(ExperimentalCoroutinesApi::class)
@Single
class ResitRepositoryImpl(
    private val dbManager: SupabaseClientManager
) : ResitRepository {

    companion object {
        private const val TABLE = "resit"
        private const val BUCKET = "resit"
    }

    private val refreshTrigger = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }
    private val trigger = combine(refreshTrigger, dbManager.client.filterNotNull()) { _, _ -> }

    private suspend fun refresh() {
        refreshTrigger.emit(Unit)
    }

    override fun dapatkanSemua(): FlowResource<List<Resit>> =
        trigger.flatMapLatest {
            flow {
                emit(Resource.Loading())
                val result = dbManager.safeCall { client ->
                    client
                        .from(TABLE)
                        .select()
                        .decodeList<ResitDto>()
                        .map { it.toDomain() }
                }
                emit(result)
            }
        }

    override fun dapatkanSemua(kategoriId: String): FlowResource<List<Resit>> =
        trigger.flatMapLatest {
            flow {
                emit(Resource.Loading())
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
        }

    override fun dapatkanSemuaRebat(rebatId: String): FlowResource<List<Resit>> =
        trigger.flatMapLatest {
            flow {
                emit(Resource.Loading())
                val result = dbManager.safeCall { client ->
                    client
                        .from(TABLE)
                        .select {
                            filter {
                                ResitDto::kategori_rebat_id eq rebatId
                            }
                        }
                        .decodeList<ResitDto>()
                        .map { it.toDomain() }

                }
                emit(result)
            }
        }

    override fun dapatkanBagiKategoriDanRebat(
        kategoriIds: List<String>,
        rebatIds: List<String>,
    ): FlowResource<List<Resit>> {
        if (kategoriIds.isEmpty() && rebatIds.isEmpty()) {
            return flowOf(Resource.Success(emptyList()))
        }
        return trigger.flatMapLatest {
            flow {
                emit(Resource.Loading())
                val result = dbManager.safeCall { client ->
                    client
                        .from(TABLE)
                        .select {
                            filter {
                                or {
                                    if (kategoriIds.isNotEmpty()) {
                                        ResitDto::kategori_id isIn kategoriIds
                                    }
                                    if (rebatIds.isNotEmpty()) {
                                        ResitDto::kategori_rebat_id isIn rebatIds
                                    }
                                }
                            }
                        }
                        .decodeList<ResitDto>()
                        .map { it.toDomain() }
                }
                emit(result)
            }
        }
    }

    override fun dapatkan(id: String): FlowResource<Resit?> = trigger.flatMapLatest {
        flow {
            emit(Resource.Loading())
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
    }

    override suspend fun tambah(resit: Resit): Resource<Unit> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .insert(resit.toDto().copy(id = null, created_at = null))
            Unit
        }.also { res ->
            if (res is Resource.Success) refresh()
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
                        ResitDto::id eq id
                    }
                }
            Unit
        }.also { res ->
            if (res is Resource.Success) refresh()
        }

    override suspend fun muatNaikFail(
        tahun: Int,
        vendor: String,
        namaFail: String,
        bytes: ByteArray
    ): Resource<String> =
        dbManager.safeCall { client ->
            val ext = namaFail.substringAfterLast(".", "jpg")
            val cleanVendor = vendor.replace(" ", "_")
                .filter { it.isLetterOrDigit() || it == '_' }

            val timestamp = System.currentTimeMillis()
            val path = "$tahun/${timestamp}_$cleanVendor.$ext"

            val bucket = client.storage.from(BUCKET)
            bucket.upload(path, bytes) {
                upsert = true
            }
            bucket.publicUrl(path)
        }

    override fun muatTurunFail(path: String): FlowResource<ByteArray> = flow {
        emit(Resource.Loading())
        val result = dbManager.safeCall { client ->
            val bucket = client.storage.from(BUCKET)
            bucket.downloadAuthenticated(path)
        }
        emit(result)
    }

    override fun muatTurunFailDenganProgress(path: String): FlowResource<ByteArray> =
        dbManager.downloadWithProgress(BUCKET, path)

    override suspend fun padamFail(url: String): Resource<Unit> =
        dbManager.safeCall { client ->
            val path = url.substringAfter("/public/$BUCKET/", "")
            if (path.isNotEmpty()) {
                client.storage.from(BUCKET).delete(path)
            }
        }
}
