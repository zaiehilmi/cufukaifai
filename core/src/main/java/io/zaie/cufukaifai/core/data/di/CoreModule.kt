package io.zaie.cufukaifai.core.data.di

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.zaie.cufukaifai.core.data.local.CredentialDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
@ComponentScan(
    "io.zaie.cufukaifai.core.data",
    "io.zaie.cufukaifai.core.domain.usecase",
    "io.zaie.cufukaifai.core.domain.util"
)
class CoreModule {

    @Single
    fun supabaseClient(credentialDataStore: CredentialDataStore): SupabaseClient {
        val credentials = runBlocking { credentialDataStore.credentials.first() }

        return createSupabaseClient(
            supabaseUrl = credentials.url.ifBlank { "https://placeholder.supabase.co" },
            supabaseKey = credentials.anonKey.ifBlank { "placeholder-key" },
        ) {
            install(Postgrest)
            install(Functions)
            install(Storage)
        }
    }
}
