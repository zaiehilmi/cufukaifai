package com.zaie.cufukaifai.core.data.remote.migration

import android.content.Context
import android.util.Log
import io.github.jan.supabase.postgrest.postgrest
import com.zaie.cufukaifai.core.data.local.UserPreferencesDataStore
import com.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import com.zaie.cufukaifai.core.data.remote.safeCall
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.koin.core.annotation.Single

data class Migration(
    val version: Int,
    val fileName: String
)

@Single
class MigrationManager(
    private val context: Context,
    private val supabaseClientManager: SupabaseClientManager,
    private val userPreferencesDataStore: UserPreferencesDataStore
) {
    private val tag = "MigrationManager"

    private val migrations = listOf(
        Migration(1, "v1_initial_schema.sql"),
        Migration(2, "v2_add_kategori_pengecualian.sql"),
        Migration(3, "v3_update_resit_for_pengecualian.sql"),
        Migration(4, "v4_rename_pengecualian_to_rebat.sql")
    )

    private fun readSqlFromAssets(fileName: String): String? {
        return try {
            context.assets.open("migrations/$fileName").bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            Log.e(tag, "Gagal membaca fail SQL: $fileName", e)
            null
        }
    }

    suspend fun checkAndRunMigrations(): Resource<Unit> {
        val lastAppliedVersion = userPreferencesDataStore.lastMigrationVersion.first()
        val latestVersionInCode = migrations.maxOfOrNull { it.version } ?: 0

        if (lastAppliedVersion >= latestVersionInCode) {
            Log.i(tag, "Versi database terkini ($lastAppliedVersion). Tiada migrasi diperlukan.")
            return Resource.Success(Unit)
        }

        Log.i(
            tag,
            "Memulakan semakan migrasi (Lokal: $lastAppliedVersion, Terkini: $latestVersionInCode)..."
        )

        for (migration in migrations) {
            if (migration.version <= lastAppliedVersion) continue

            val sql = readSqlFromAssets(migration.fileName)
            if (sql == null) {
                Log.e(tag, "Skrip SQL tidak dijumpai untuk versi ${migration.version}")
                return Resource.Error(com.zaie.cufukaifai.core.domain.model.utils.DataError.Network("Skrip migrasi tidak dijumpai"))
            }

            Log.d(tag, "Menjalankan migrasi versi ${migration.version} (${migration.fileName})...")
            val result = supabaseClientManager.safeCall { client ->
                client.postgrest.rpc(
                    function = "jalankan_migrasi",
                    parameters = buildJsonObject {
                        put("p_version", migration.version)
                        put("p_sql", sql)
                    }
                )
            }

            if (result is Resource.Error) {
                Log.e(tag, "Gagal menjalankan migrasi versi ${migration.version}: ${result.error}")
                return Resource.Error(result.error)
            }
        }

        // Simpan versi terkini selepas semua berjaya
        userPreferencesDataStore.saveLastMigrationVersion(latestVersionInCode)
        Log.i(tag, "Semua migrasi selesai berjaya. Versi lokal kini: $latestVersionInCode")
        return Resource.Success(Unit)
    }
}
