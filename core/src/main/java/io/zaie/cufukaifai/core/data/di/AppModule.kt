package io.zaie.cufukaifai.core.data.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.zaie.cufukaifai.core.data.local.CredentialDataStore
import io.zaie.cufukaifai.core.data.local.credential.CredentialRepositoryImpl
import io.zaie.cufukaifai.core.domain.repository.CredentialRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Singleton

// ══════════════════════════════════════════════
// DataModule — bind interface ke implementation
// ══════════════════════════════════════════════

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindCredentialRepository(
        impl: CredentialRepositoryImpl,
    ): CredentialRepository
}

// ══════════════════════════════════════════════
// SupabaseModule — provide SupabaseClient
// ══════════════════════════════════════════════

@Module
@InstallIn(SingletonComponent::class)
object SupabaseModule {

    // SupabaseClient adalah Singleton — satu instance untuk keseluruhan app.
    // Client dibuat menggunakan credentials yang disimpan dalam DataStore.
    //
    // PENTING: Bila user tukar credentials (disconnect + reconnect),
    // kita perlu recreate client. Ini dihandle dalam SupabaseClientManager.
    @Provides
    @Singleton
    fun provideSupabaseClient(
        credentialDataStore: CredentialDataStore,
    ): SupabaseClient {
        // Baca credentials synchronously semasa app start
        // runBlocking selamat digunakan kat sini kerana ia dalam Hilt provider,
        // bukan dalam coroutine scope atau main thread UI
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
