package io.zaie.cufukaifai.core.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

class DatabaseInstance {
    lateinit var client: SupabaseClient
        private set

    fun init(url: String, key: String) {
        client = createSupabaseClient(
            supabaseUrl = url,
            supabaseKey = key
        ) {
            install(Postgrest)
            install(Functions)
            install(Storage)
        }
    }
}