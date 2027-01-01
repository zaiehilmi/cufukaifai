package com.zaie.cufukaifai.core.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.model.enum.ModTema
import com.zaie.cufukaifai.core.model.enum.PelepasanSortOption
import com.zaie.cufukaifai.core.model.enum.PilihanTema
import com.zaie.cufukaifai.core.model.enum.SumberWarnaTema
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
        private val KEY_PERINGATAN_PELEPASAN_AKTIF = booleanPreferencesKey("peringatan_pelepasan_aktif")
        private val KEY_AKTIVITI_SUPABASE_TERAKHIR_MS = longPreferencesKey("aktiviti_supabase_terakhir_ms")
        private val KEY_TAG_KEMASKINI_DILIHAT = stringPreferencesKey("tag_kemaskini_dilihat")
        private val KEY_PANDUAN_MULA_DITUTUP = booleanPreferencesKey("panduan_mula_ditutup")
        private val KEY_MOD_TEMA = stringPreferencesKey("mod_tema")
        private val KEY_SUMBER_WARNA_TEMA = stringPreferencesKey("sumber_warna_tema")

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

    suspend fun padamProfil(bagiTahunId: String) {
        if (bagiTahunId.isBlank()) return
        context.userPrefsDataStore.edit { prefs ->
            prefs.remove(profilKeyBagi(bagiTahunId))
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

    val peringatanPelepasanAktif: Flow<Boolean> =
        context.userPrefsDataStore.data.map { prefs ->
            prefs[KEY_PERINGATAN_PELEPASAN_AKTIF] ?: false
        }

    suspend fun simpanPeringatanPelepasanAktif(aktif: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[KEY_PERINGATAN_PELEPASAN_AKTIF] = aktif
        }
    }

    val aktivitiSupabaseTerakhirMs: Flow<Long> =
        context.userPrefsDataStore.data.map { prefs ->
            prefs[KEY_AKTIVITI_SUPABASE_TERAKHIR_MS] ?: 0L
        }

    suspend fun simpanAktivitiSupabaseTerakhirMs(masaMs: Long) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[KEY_AKTIVITI_SUPABASE_TERAKHIR_MS] = masaMs
        }
    }

    val tagKemaskiniDilihat: Flow<String?> =
        context.userPrefsDataStore.data.map { prefs ->
            prefs[KEY_TAG_KEMASKINI_DILIHAT]
        }

    suspend fun simpanTagKemaskiniDilihat(tag: String) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[KEY_TAG_KEMASKINI_DILIHAT] = tag
        }
    }

    val panduanMulaDitutup: Flow<Boolean> =
        context.userPrefsDataStore.data.map { prefs ->
            prefs[KEY_PANDUAN_MULA_DITUTUP] ?: false
        }

    suspend fun simpanPanduanMulaDitutup(ditutup: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[KEY_PANDUAN_MULA_DITUTUP] = ditutup
        }
    }

    val pilihanTema: Flow<PilihanTema> =
        context.userPrefsDataStore.data.map { prefs ->
            PilihanTema(
                modTema = ModTema.dariNama(prefs[KEY_MOD_TEMA]),
                sumberWarna = SumberWarnaTema.dariNama(prefs[KEY_SUMBER_WARNA_TEMA]),
            )
        }

    suspend fun simpanPilihanTema(pilihan: PilihanTema) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[KEY_MOD_TEMA] = pilihan.modTema.name
            prefs[KEY_SUMBER_WARNA_TEMA] = pilihan.sumberWarna.name
        }
    }
}
