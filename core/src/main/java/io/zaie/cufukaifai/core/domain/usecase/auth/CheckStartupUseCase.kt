package io.zaie.cufukaifai.core.domain.usecase.auth

import io.zaie.cufukaifai.core.data.remote.migration.MigrationManager
import io.zaie.cufukaifai.core.domain.repository.CredentialRepository
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Factory

sealed interface StartupResult {
    data object Welcome : StartupResult
    data object Dashboard : StartupResult
}

@Factory
class CheckStartupUseCase(
    private val credentialRepository: CredentialRepository,
    private val migrationManager: MigrationManager,
) {
    suspend operator fun invoke(): StartupResult {
        val credentials = credentialRepository.credentials.first()
        return if (credentials.isValid) {
            migrationManager.checkAndRunMigrations()
            StartupResult.Dashboard
        } else {
            StartupResult.Welcome
        }
    }
}
