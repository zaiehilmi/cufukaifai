package io.zaie.cufukaifai.core.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.zaie.cufukaifai.core.model.enum.PelepasanSortOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences"
)

@Single
class UserPreferencesDataStore(
    private val context: Context
) {
    companion object {
        private val KEY_PELEPASAN_SORT_OPTION = stringPreferencesKey("pelepasan_sort_option")
        private val KEY_VERSI_MIGRASI_TERAKHIR = intPreferencesKey("versi_migrasi_terakhir")
    }

    val lastMigrationVersion: Flow<Int> =
        context.userPrefsDataStore.data.map { prefs ->
            prefs[KEY_VERSI_MIGRASI_TERAKHIR] ?: 0
        }

    suspend fun saveLastMigrationVersion(version: Int) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[KEY_VERSI_MIGRASI_TERAKHIR] = version
        }
    }

    val pelepasanSortOption: Flow<PelepasanSortOption> =
        context.userPrefsDataStore.data.map { prefs ->
            val name = prefs[KEY_PELEPASAN_SORT_OPTION]
            if (name != null) {
                try {
                    PelepasanSortOption.valueOf(name)
                } catch (e: IllegalArgumentException) {
                    PelepasanSortOption.BAKI_TERBANYAK
                }
            } else {
                PelepasanSortOption.BAKI_TERBANYAK
            }
        }

    suspend fun savePelepasanSortOption(option: PelepasanSortOption) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[KEY_PELEPASAN_SORT_OPTION] = option.name
        }
    }
}
