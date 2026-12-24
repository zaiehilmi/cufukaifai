package com.zaie.cufukaifai.core.domain.usecase.auth

import com.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import com.zaie.cufukaifai.core.data.remote.migration.MigrationManager
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.CredentialRepository
import kotlinx.coroutines.delay
import org.koin.core.annotation.Factory
import kotlin.time.Duration.Companion.milliseconds

@Factory
class LoginUseCase(
    private val credentialRepository: CredentialRepository,
    private val supabaseClientManager: SupabaseClientManager,
    private val migrationManager: MigrationManager,
) {
    suspend operator fun invoke(url: String, anonKey: String): Resource<Unit> {
        val trimmedUrl = url.trim()
        if (!trimmedUrl.startsWith("https://")) {
            return Resource.Error(com.zaie.cufukaifai.core.domain.model.utils.DataError.Network("URL mesti bermula dengan https://"))
        }

        return try {
            credentialRepository.saveCredentials(
                url = trimmedUrl,
                anonKey = anonKey.trim(),
            )

            delay(1000.milliseconds)
            if (!supabaseClientManager.testConnection()) {
                credentialRepository.clearCredentials()
                return Resource.Error(
                    com.zaie.cufukaifai.core.domain.model.utils.DataError.Network(
                        "Tidak dapat menyambung. Semak URL dan key Supabase anda."
                    )
                )
            }

            val migrationResult = migrationManager.checkAndRunMigrations()
            if (migrationResult is Resource.Error) {
                credentialRepository.clearCredentials()
                Resource.Error(
                    com.zaie.cufukaifai.core.domain.model.utils.DataError.Network(
                        "Berjaya connect tapi migrasi database gagal. Pastikan skrip SQL Gateway telah dijalankan di konsol Supabase."
                    )
                )
            } else {
                Resource.Success(Unit)
            }
        } catch (e: Exception) {
            Resource.Error(com.zaie.cufukaifai.core.domain.model.utils.DataError.Network("Gagal menyambung: ${e.message}"))
        }
    }
}
