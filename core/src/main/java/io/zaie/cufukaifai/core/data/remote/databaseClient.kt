package io.zaie.cufukaifai.core.data.remote

import android.util.Log
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.annotations.SupabaseInternal
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.Storage
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.zaie.cufukaifai.core.data.local.CredentialDataStore
import io.zaie.cufukaifai.core.domain.model.utils.DataError
import io.zaie.cufukaifai.core.domain.model.utils.Resource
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

                        httpConfig {
                            install(Logging) {
                                logger = object : Logger {
                                    override fun log(message: String) {
                                        val lines = message.lines()
                                        val output = StringBuilder()
                                        var inBody = false

                                        lines.forEach { line ->
                                            val t = line.trim()
                                            when {
                                                t.startsWith("REQUEST:") || t.startsWith("METHOD:") ||
                                                        t.startsWith("RESPONSE:") || t.startsWith("FROM:") -> {
                                                    output.append(t).append("\n")
                                                }

                                                t.startsWith("BODY START") || t.startsWith("Body:") -> {
                                                    inBody = true
                                                    output.append("BODY START\n")
                                                }

                                                t.startsWith("BODY END") -> {
                                                    inBody = false
                                                    output.append("BODY END\n")
                                                }

                                                inBody -> {
                                                    if (t.isNotBlank() && t != "None") {
                                                        output.append(line).append("\n")
                                                    }
                                                }
                                            }
                                        }

                                        val result = output.toString().trim()
                                            .replace(
                                                "BODY START\nBODY END",
                                                ""
                                            ) // Buang jika body kosong
                                            .trim()

//                                        if (result.isNotBlank()) {
//                                            val isResponse =
//                                                lines.any { it.trim().startsWith("RESPONSE:") }
//                                            if (isResponse) {
//                                                Log.d(
//                                                    "Supabase-HTTP",
//                                                    "┌── RESPONSE ───────────────────────\n$result\n└──────────────────────────────────"
//                                                )
//                                            } else {
//                                                Log.d(
//                                                    "Supabase-HTTP",
//                                                    "┌── REQUEST ────────────────────────\n$result\n└──────────────────────────────────"
//                                                )
//                                            }
//                                        }
                                    }
                                }
                                level = LogLevel.ALL
                            }
                        }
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
