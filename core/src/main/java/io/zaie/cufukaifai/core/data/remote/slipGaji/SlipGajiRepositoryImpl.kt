package io.zaie.cufukaifai.core.data.remote.slipGaji

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.DownloadStatus
import io.github.jan.supabase.storage.downloadAuthenticatedAsFlow
import io.github.jan.supabase.storage.storage
import io.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import io.zaie.cufukaifai.core.data.remote.safeCall
import io.zaie.cufukaifai.core.domain.model.SlipGaji
import io.zaie.cufukaifai.core.domain.model.utils.DataError
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import org.koin.core.annotation.Single
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
@Single
class SlipGajiRepositoryImpl(
    private val dbManager: SupabaseClientManager
) : SlipGajiRepository {

    companion object {
        private const val TABLE = "slip_gaji"
        private const val BUCKET = "slip_gaji"
    }

    private val refreshTrigger = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }

    private suspend fun refresh() {
        refreshTrigger.emit(Unit)
    }

    override fun dapatkanSemua(): FlowResource<List<SlipGaji>> =
        refreshTrigger.flatMapLatest {
            flow {
                emit(Resource.Loading())
                val result = dbManager.safeCall { client ->
                    client
                        .from(TABLE)
                        .select()
                        .decodeList<SlipGajiDto>()
                        .map { it.toDomain() }
                }

                emit(result)
            }
        }

    override fun dapatkanSemua(pekerjaanId: String): FlowResource<List<SlipGaji>> =
        refreshTrigger.flatMapLatest {
            flow {
                emit(Resource.Loading())
                val result = dbManager.safeCall { client ->
                    client
                        .from(TABLE)
                        .select {
                            filter {
                                SlipGajiDto::pekerjaan_id eq pekerjaanId
                            }
                        }
                        .decodeList<SlipGajiDto>()
                        .map { it.toDomain() }
                }

                emit(result)
            }
        }

    override fun dapatkanBagiTahun(tahunId: String): FlowResource<List<SlipGaji>> =
        refreshTrigger.flatMapLatest {
            flow {
                emit(Resource.Loading())
                val result = dbManager.safeCall { client ->
                    client
                        .from(TABLE)
                        .select {
                            filter {
                                SlipGajiDto::tahun_id eq tahunId
                            }
                        }
                        .decodeList<SlipGajiDto>()
                        .map { it.toDomain() }
                }

                emit(result)
            }
        }

    override fun dapatkan(id: String): FlowResource<SlipGaji?> = refreshTrigger.flatMapLatest {
        flow {
            emit(Resource.Loading())
            val result = dbManager.safeCall { client ->
                client
                    .from(TABLE)
                    .select {
                        filter {
                            SlipGajiDto::id eq id
                        }
                    }
                    .decodeSingleOrNull<SlipGajiDto>()
                    ?.toDomain()
            }

            emit(result)
        }
    }

    override suspend fun tambah(slipGaji: SlipGaji): Resource<Unit> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .insert(slipGaji.toDto())
            Unit
        }.also { res ->
            if (res is Resource.Success) refresh()
        }


    override suspend fun kemaskini(slipGaji: SlipGaji): Resource<Unit> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .update(slipGaji.toDto()) {
                    filter {
                        SlipGajiDto::id eq slipGaji.id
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
                        SlipGajiDto::id eq id
                    }
                }
            Unit
        }.also { res ->
            if (res is Resource.Success) refresh()
        }

    override suspend fun muatNaikFail(
        namaMajikan: String,
        tahun: Int,
        bulan: Int,
        namaFail: String,
        bytes: ByteArray
    ): Resource<String> =
        dbManager.safeCall { client ->
            val ext = namaFail.substringAfterLast(".", "jpg")
            val namaBulan = try {
                Month.of(bulan).getDisplayName(TextStyle.FULL, Locale.forLanguageTag("ms-MY"))
            } catch (_: Exception) {
                "Bulan_$bulan"
            }

            val path = "$tahun/$namaMajikan/bulan_$bulan ($namaBulan).$ext"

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

    override suspend fun padamFail(url: String): Resource<Unit> =
        dbManager.safeCall { client ->
            val path = url.substringAfter("/public/$BUCKET/", "")
            if (path.isNotEmpty()) {
                client.storage.from(BUCKET).delete(path)
            }
        }
}
