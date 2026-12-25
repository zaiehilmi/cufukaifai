package com.zaie.cufukaifai.core.domain.usecase.auth

import com.zaie.cufukaifai.core.data.local.SupabaseCredentials
import com.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import com.zaie.cufukaifai.core.data.remote.migration.MigrationManager
import com.zaie.cufukaifai.core.data.session.AppSession
import com.zaie.cufukaifai.core.domain.model.utils.DataError
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.CredentialRepository
import org.koin.core.annotation.Factory
import kotlin.coroutines.cancellation.CancellationException

@Factory
class LoginUseCase(
    private val credentialRepository: CredentialRepository,
    private val supabaseClientManager: SupabaseClientManager,
    private val migrationManager: MigrationManager,
    private val appSession: AppSession,
) {
    suspend operator fun invoke(url: String, anonKey: String): Resource<Unit> {
        val trimmedUrl = url.trim().trimEnd('/')
        val trimmedKey = anonKey.trim()
        if (!trimmedUrl.startsWith("https://")) {
            return Resource.Error(DataError.Network("URL mesti bermula dengan https://"))
        }

        return try {
            val hasil = migrationManager.sahkanDanJalankanMigrasi(trimmedUrl, trimmedKey)
            if (hasil is Resource.Error) {
                return hasil
            }

            if (hasil is Resource.Success) {
                credentialRepository.saveCredentials(
                    url = trimmedUrl,
                    anonKey = trimmedKey,
                )
                if (hasil.data) {
                    migrationManager.tandakanMigrasiTerkini()
                }
                appSession.setTahunAktif(null)
                val sedia = supabaseClientManager.kemaskiniClient(
                    credentials = SupabaseCredentials(trimmedUrl, trimmedKey),
                    paksaBinaSemula = true,
                )
                if (!sedia) {
                    return Resource.Error(DataError.Network("Gagal memulakan sambungan Supabase."))
                }
            }

            Resource.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(DataError.Network("Gagal menyambung: ${e.message}"))
        }
    }
}
