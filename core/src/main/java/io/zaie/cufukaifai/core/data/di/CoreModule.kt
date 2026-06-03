package io.zaie.cufukaifai.core.data.di

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.zaie.cufukaifai.core.data.local.CredentialDataStore
import io.zaie.cufukaifai.core.data.local.credential.CredentialRepositoryImpl
import io.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import io.zaie.cufukaifai.core.data.remote.tahunTaksiran.TahunTaksiranRepositoryImpl
import io.zaie.cufukaifai.core.domain.repository.CredentialRepository
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.koin.dsl.module

val coreModule = module {
    single { CredentialDataStore(get()) }
    single<CredentialRepository> { CredentialRepositoryImpl(get()) }
    single { SupabaseClientManager(get()) }
    single<TahunTaksiranRepository> { TahunTaksiranRepositoryImpl(get()) }

    single {
        val credentialDataStore: CredentialDataStore = get()
        val credentials = runBlocking { credentialDataStore.credentials.first() }

        createSupabaseClient(
            supabaseUrl = credentials.url.ifBlank { "https://placeholder.supabase.co" },
            supabaseKey = credentials.anonKey.ifBlank { "placeholder-key" },
        ) {
            install(Postgrest)
            install(Functions)
            install(Storage)
        }
    }
}
