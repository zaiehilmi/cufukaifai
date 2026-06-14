package io.zaie.cufukaifai.core.data.remote

import android.util.Log
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.Storage
import io.zaie.cufukaifai.core.data.local.CredentialDataStore
import io.zaie.cufukaifai.core.domain.model.utils.DataError
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.koin.core.annotation.Single
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds


@Single
class SupabaseClientManager(
    credentialDataStore: CredentialDataStore,
) {
    private val TAG = this::class.simpleName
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
                    Log.i(TAG, "Membina SupabaseClient baru...")
                    client.value = createSupabaseClient(
                        supabaseUrl = credentials.url,
                        supabaseKey = credentials.anonKey,
                    ) {
                        install(Postgrest)
                        install(Functions)
                        install(Storage)
                    }
                    Log.i(TAG, "SupabaseClient kini sedia.")
                } else {
                    // Credentials kosong — user dah disconnect
                    Log.e(TAG, "Credentials tidak valid. Menutup client.")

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
        val client = withTimeout(10_000.milliseconds) {
            client.filterNotNull().first()
        }
        client.from("tahun_taksiran").select { limit(1) }

        Log.i(TAG, "Sambungan dihubungkan!")
        return true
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
