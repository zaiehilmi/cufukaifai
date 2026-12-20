package io.zaie.cufukaifai.core.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.zaie.cufukaifai.core.domain.model.ProfilPengguna
import io.zaie.cufukaifai.core.model.enum.PelepasanSortOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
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
        private val KEY_PROFIL_TERKINI = stringPreferencesKey("profil_pengguna_terkini")

        private fun profilKeyBagi(tahunId: String) =
            stringPreferencesKey("profil_pengguna_$tahunId")
    }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun dapatkanProfil(bagiTahunId: String?): Flow<ProfilPengguna> =
        context.userPrefsDataStore.data.map { prefs ->
            val rawTahun = bagiTahunId?.let { prefs[profilKeyBagi(it)] }
            val raw = rawTahun ?: prefs[KEY_PROFIL_TERKINI]
            if (raw.isNullOrBlank()) {
                ProfilPengguna()
            } else {
                try {
                    json.decodeFromString<ProfilPengguna>(raw)
                } catch (_: Exception) {
                    ProfilPengguna()
                }
            }
        }

    suspend fun simpanProfil(bagiTahunId: String?, profil: ProfilPengguna) {
        val encoded = json.encodeToString(profil)
        context.userPrefsDataStore.edit { prefs ->
            if (!bagiTahunId.isNullOrBlank()) {
                prefs[profilKeyBagi(bagiTahunId)] = encoded
            }
            prefs[KEY_PROFIL_TERKINI] = encoded
        }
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
