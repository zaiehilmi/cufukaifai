package io.zaie.cufukaifai.core.data.local.pemberitahuan

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cufukaifai_pemberitahuan"
)

@Single
class PemberitahuanDataStore(
    private val context: Context,
) {
    companion object {
        private val KEY_READ_IDS = stringSetPreferencesKey("read_pemberitahuan_ids")
    }

    val readIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[KEY_READ_IDS] ?: emptySet()
    }

    suspend fun markAsRead(id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_READ_IDS] ?: emptySet()
            prefs[KEY_READ_IDS] = current + id
        }
    }
}
