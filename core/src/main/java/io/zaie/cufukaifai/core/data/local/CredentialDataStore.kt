package io.zaie.cufukaifai.core.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton


// Extension untuk create DataStore instance — satu instance sahaja per app
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cufukaifai_credentials"
)

data class SupabaseCredentials(
    val url: String,
    val anonKey: String,
) {
    val isValid: Boolean get() = url.isNotBlank() && anonKey.isNotBlank()
}

@Singleton
class CredentialDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    companion object {
        private val KEY_SUPABASE_URL = stringPreferencesKey("supabase_url")
        private val KEY_ANON_KEY = stringPreferencesKey("supabase_anon_key")
    }

    // Flow yang emit setiap kali credentials berubah
    val credentials: Flow<SupabaseCredentials> = context.dataStore.data.map { prefs ->
        SupabaseCredentials(
            url = prefs[KEY_SUPABASE_URL] ?: "",
            anonKey = prefs[KEY_ANON_KEY] ?: "",
        )
    }

    suspend fun saveCredentials(url: String, anonKey: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SUPABASE_URL] = url.trim()
            prefs[KEY_ANON_KEY] = anonKey.trim()
        }
    }

    suspend fun clearCredentials() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_SUPABASE_URL)
            prefs.remove(KEY_ANON_KEY)
        }
    }
}
