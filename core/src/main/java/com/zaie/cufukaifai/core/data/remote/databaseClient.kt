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
import com.zaie.cufukaifai.core.data.local.SupabaseCredentials
import com.zaie.cufukaifai.core.domain.model.utils.DataError
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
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
    private val rebuildMutex = Mutex()
    private var activeCredentials: SupabaseCredentials? = null

    val client: StateFlow<SupabaseClient?>
        field = MutableStateFlow<SupabaseClient?>(null)

    init {
        credentialDataStore.credentials
            .distinctUntilChanged()
            .onEach { kemaskiniClient(it) }
            .launchIn(scope)
    }

    @OptIn(SupabaseInternal::class)
    internal fun binaClient(url: String, anonKey: String): SupabaseClient =
        createSupabaseClient(
            supabaseUrl = url,
            supabaseKey = anonKey,
        ) {
            httpEngine = OkHttp.create()
            install(Postgrest)
            install(Functions)
            install(Storage)
        }

    suspend fun kemaskiniClient(
        credentials: SupabaseCredentials,
        paksaBinaSemula: Boolean = false,
    ): Boolean = rebuildMutex.withLock {
        if (!paksaBinaSemula && credentials == activeCredentials && (client.value != null || !credentials.isValid)) {
            return@withLock client.value != null
        }

        val oldClient = client.value
        client.value = null
        activeCredentials = null
        try {
            oldClient?.close()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(tag, "Gagal menutup SupabaseClient lama: ${e.message}")
        }

        if (!credentials.isValid) {
            Log.e(tag, "Credentials tidak valid. Client ditutup.")
            return@withLock false
        }

        return@withLock try {
            Log.i(tag, "Membina SupabaseClient baru...")
            val newClient = binaClient(credentials.url, credentials.anonKey)
            activeCredentials = credentials
            client.value = newClient
            Log.i(tag, "SupabaseClient kini sedia.")
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(tag, "Gagal membina SupabaseClient: ${e.message}", e)
            false
        }
    }

    internal suspend fun testConnection(targetClient: SupabaseClient): Boolean = try {
        targetClient.from("tahun_taksiran").select {
            limit(1)
        }
        true
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(tag, "testConnection gagal: ${e.message}")
        false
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
