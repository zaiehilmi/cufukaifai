package com.zaie.cufukaifai.core.data.local

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

private val Context.credentialDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cufukaifai_credentials"
)

data class SupabaseCredentials(
    val url: String,
    val anonKey: String,
) {
    val isValid: Boolean get() = url.isNotBlank() && anonKey.isNotBlank()
}

@Single
class CredentialDataStore(
    private val context: Context,
) {
    companion object {
        private val KEY_SUPABASE_URL = stringPreferencesKey("supabase_url_enc")
        private val KEY_ANON_KEY = stringPreferencesKey("supabase_anon_key_enc")

        private const val KEYSET_NAME = "cufukaifai_keyset"
        private const val PREF_FILE_NAME = "cufukaifai_tink_prefs"
        private const val MASTER_KEY_URI = "android-keystore://cufukaifai_master_key"
    }

    private val aead: Aead by lazy {
        AeadConfig.register()
        AndroidKeysetManager.Builder()
            .withSharedPref(context, KEYSET_NAME, PREF_FILE_NAME)
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    val credentials: Flow<SupabaseCredentials> = context.credentialDataStore.data.map { prefs ->
        SupabaseCredentials(
            url = decrypt(prefs[KEY_SUPABASE_URL]),
            anonKey = decrypt(prefs[KEY_ANON_KEY]),
        )
    }

    suspend fun saveCredentials(url: String, anonKey: String) {
        context.credentialDataStore.edit { prefs ->
            prefs[KEY_SUPABASE_URL] = encrypt(url.trim())
            prefs[KEY_ANON_KEY] = encrypt(anonKey.trim())
        }
    }

    suspend fun clearCredentials() {
        context.credentialDataStore.edit { prefs ->
            prefs.remove(KEY_SUPABASE_URL)
            prefs.remove(KEY_ANON_KEY)
        }
    }

    private fun encrypt(value: String): String {
        if (value.isBlank()) return ""
        return try {
            val encrypted = aead.encrypt(value.toByteArray(), null)
            Base64.encodeToString(encrypted, Base64.NO_WRAP)
        } catch (e: Exception) {
            ""
        }
    }

    private fun decrypt(encryptedValue: String?): String {
        if (encryptedValue.isNullOrBlank()) return ""
        return try {
            val decoded = Base64.decode(encryptedValue, Base64.NO_WRAP)
            val decrypted = aead.decrypt(decoded, null)
            String(decrypted)
        } catch (e: Exception) {
            ""
        }
    }
}
