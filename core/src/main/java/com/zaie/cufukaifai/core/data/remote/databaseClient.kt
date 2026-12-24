package com.zaie.cufukaifai.core.data.remote

import android.util.Log
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.annotations.SupabaseInternal
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.DownloadStatus
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.downloadAuthenticatedAsFlow
import io.github.jan.supabase.storage.storage
import io.ktor.client.engine.okhttp.OkHttp
import com.zaie.cufukaifai.core.data.local.CredentialDataStore
import com.zaie.cufukaifai.core.domain.model.utils.DataError
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.annotation.Single
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds


@Single
class SupabaseClientManager(
    credentialDataStore: CredentialDataStore,
) {
    private val tag = this::class.simpleName
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val client: StateFlow<SupabaseClient?>
        field = MutableStateFlow<SupabaseClient?>(null)

    init {
        credentialDataStore.credentials
            .onEach { credentials ->
                if (credentials.isValid) {
                    // tutup yang lama
                    val oldClient = client.value
                    client.value = null
                    oldClient?.close()

                    // buka yang terkini
                    Log.i(tag, "Membina SupabaseClient baru...")

                    @OptIn(SupabaseInternal::class)
                    client.value = createSupabaseClient(
                        supabaseUrl = credentials.url,
                        supabaseKey = credentials.anonKey,
                    ) {
                        httpEngine = OkHttp.create()
                        install(Postgrest)
                        install(Functions)
                        install(Storage)
                    }
                    Log.i(tag, "SupabaseClient kini sedia.")
                } else {
                    // Credentials kosong — user dah disconnect
                    Log.e(tag, "Credentials tidak valid. Menutup client.")

                    client.value?.close()
                    client.value = null
                }
            }
            .launchIn(scope)
    }

    /**
     * Untuk menguji sambungan ke Supabase
     */
    suspend fun testConnection(): Boolean {
        return safeCall {
            it.from("tahun_taksiran").select {
                limit(1)
            }
        } is Resource.Success
    }
}

suspend fun <T> SupabaseClientManager.safeCall(
    block: suspend (SupabaseClient) -> T
): Resource<T> = try {
    // Tunggu sehingga client sedia (timeout 5 saat)
    val currentClient = withTimeoutOrNull(5000.milliseconds) {
        if (client.value != null) return@withTimeoutOrNull client.value
        client.filterNotNull().first()
    } ?: throw IllegalStateException("Supabase client belum sedia.")

    Resource.Success(block(currentClient))
} catch (e: IllegalStateException) {
    Log.e("SupabaseClientManager", "Client Not Ready: ${e.message}")
    Resource.Error(DataError.ClientNotReady)
} catch (e: CancellationException) {
    Log.d("SupabaseClientManager", "safeCall dibatalkan (CancellationException)")
    throw e
} catch (e: Exception) {
//    if (e is CancellationException) {
//        Log.d("SupabaseClientManager", "safeCall dibatalkan (CancellationException)")
//        throw e
//    }
    Log.e("SupabaseClientManager", "Ralat dalam safeCall: ${e.message}", e)
    val error = when {
        e.message?.contains("row-level security policy", ignoreCase = true) == true -> {
            DataError.PermissionDenied
        }

        else -> DataError.Network(e.message ?: "Unknown error")
    }
    Resource.Error(error)
}

fun SupabaseClientManager.downloadWithProgress(
    bucketName: String,
    path: String,
): FlowResource<ByteArray> = flow {
    val currentClient = withTimeoutOrNull(5000.milliseconds) {
        client.value ?: client.filterNotNull().first()
    }
    if (currentClient == null) {
        emit(Resource.Error(DataError.ClientNotReady))
        return@flow
    }
    val bucket = currentClient.storage.from(bucketName)
    try {
        bucket.downloadAuthenticatedAsFlow(path).collect { status ->
            when (status) {
                is DownloadStatus.ByteData -> emit(Resource.Success(status.data))
                is DownloadStatus.Progress -> {
                    val progress = if (status.contentLength > 0L) {
                        (status.totalBytesReceived.toFloat() / status.contentLength).coerceIn(0f, 1f)
                    } else null
                    emit(Resource.Loading(progress))
                }
                else -> emit(Resource.Error(DataError.NotFound))
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        emit(Resource.Error(DataError.Network(e.message ?: "Ralat muat turun")))
    }
}
