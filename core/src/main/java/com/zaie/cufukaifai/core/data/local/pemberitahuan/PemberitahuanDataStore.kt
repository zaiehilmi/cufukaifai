package com.zaie.cufukaifai.core.data.local.pemberitahuan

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
        private val KEY_NOTIFIED_IDS = stringSetPreferencesKey("notified_pemberitahuan_ids")
    }

    val readIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[KEY_READ_IDS] ?: emptySet()
    }

    val notifiedIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[KEY_NOTIFIED_IDS] ?: emptySet()
    }

    suspend fun markAsRead(id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_READ_IDS] ?: emptySet()
            prefs[KEY_READ_IDS] = current + id
        }
    }

    suspend fun markAsNotified(id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_NOTIFIED_IDS] ?: emptySet()
            prefs[KEY_NOTIFIED_IDS] = current + id
        }
    }

    suspend fun resetStatus(id: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_READ_IDS] = (prefs[KEY_READ_IDS] ?: emptySet()) - id
            prefs[KEY_NOTIFIED_IDS] = (prefs[KEY_NOTIFIED_IDS] ?: emptySet()) - id
        }
    }

    /**
     * Membersihkan ID yang sudah tidak aktif dalam senarai dari telefon.
     * @param activeIds Senarai ID yang masih sah (dalam julat tarikh).
     */
    suspend fun bersihkanIdLama(activeIds: List<String>) {
        context.dataStore.edit { prefs ->
            val currentRead = prefs[KEY_READ_IDS] ?: emptySet()
            val currentNotified = prefs[KEY_NOTIFIED_IDS] ?: emptySet()

            prefs[KEY_READ_IDS] = currentRead.filter { it in activeIds }.toSet()
            prefs[KEY_NOTIFIED_IDS] = currentNotified.filter { it in activeIds }.toSet()
        }
    }
}
