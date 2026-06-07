package io.zaie.cufukaifai.core.data.remote.resit

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.DownloadStatus
import io.github.jan.supabase.storage.downloadAuthenticatedAsFlow
import io.github.jan.supabase.storage.storage
import io.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import io.zaie.cufukaifai.core.data.remote.safeCall
import io.zaie.cufukaifai.core.domain.model.Resit
import io.zaie.cufukaifai.core.domain.model.utils.DataError
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single

@Single
class ResitRepositoryImpl(
    private val dbManager: SupabaseClientManager
) : ResitRepository {

    companion object {
        private const val TABLE = "resit"
        private const val BUCKET = "resit"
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
                .insert(resit.toDto().copy(id = null, created_at = null))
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

    override fun muatTurunFailDenganProgress(path: String): FlowResource<ByteArray> = flow {
        val currentClient = dbManager.client.filterNotNull().first()
        val bucket = currentClient.storage.from(BUCKET)

        try {
            bucket.downloadAuthenticatedAsFlow(path).collect { status ->
                when (status) {
                    is DownloadStatus.ByteData -> {
                        emit(Resource.Success(status.data))
                    }

                    is DownloadStatus.Progress -> {
                        val progress = status.totalBytesReceived.toFloat() / status.contentLength
                        emit(Resource.Loading(progress))
                    }

                    else -> {
                        emit(Resource.Error(DataError.NotFound))
                    }
                }
            }
        } catch (e: Exception) {
            emit(
                Resource.Error(
                    DataError.Network(
                        e.message ?: "Ralat muat turun"
                    )
                )
            )
        }
    }
}
