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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class SupabaseClientManager @Inject constructor(
    credentialDataStore: CredentialDataStore,
) {
    private val TAG = this::class.simpleName
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _client = MutableStateFlow<SupabaseClient?>(null)
    val client: StateFlow<SupabaseClient?> = _client.asStateFlow()

    init {
        credentialDataStore.credentials
            .onEach { credentials ->
                if (credentials.isValid) {
                    // Close client lama jika ada
                    _client.value?.close()

                    // Create client baru dengan credentials terkini
                    _client.value = createSupabaseClient(
                        supabaseUrl = credentials.url,
                        supabaseKey = credentials.anonKey,
                    ) {
                        install(Postgrest)
                        install(Functions)
                        install(Storage)
                    }
                } else {
                    // Credentials kosong — user dah disconnect
                    _client.value?.close()
                    _client.value = null
                }
            }
            .launchIn(scope)
    }

    // Helper untuk akses client dalam non-Flow context
    // Throw kalau client belum ready (user belum login)
    fun requireClient(): SupabaseClient {
        return _client.value
            ?: throw IllegalStateException(
                "Supabase client belum dimulakan. " +
                        "Pastikan user telah memasukkan credentials yang valid."
            )
    }

    /**
     * Untuk menguji sambungan ke Supabase
     */
    suspend fun testConnection(): Boolean {
        val client = withTimeout(10_000) {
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
    val client = requireClient()
    Resource.Success(block(client))
} catch (e: IllegalStateException) {
    Resource.Error(DataError.ClientNotReady)
} catch (e: Exception) {
    Resource.Error(DataError.Network(e.message ?: "Unknown error"))
}
