package com.zaie.cufukaifai.core.data.local.credential

import com.zaie.cufukaifai.core.data.local.CredentialDataStore
import com.zaie.cufukaifai.core.data.local.SupabaseCredentials
import com.zaie.cufukaifai.core.data.local.UserPreferencesDataStore
import com.zaie.cufukaifai.core.domain.repository.CredentialRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Single

@Single
class CredentialRepositoryImpl(
    private val dataStore: CredentialDataStore,
    private val userPrefs: UserPreferencesDataStore,
) : CredentialRepository {

    override val credentials: Flow<SupabaseCredentials> = dataStore.credentials

    override suspend fun saveCredentials(url: String, anonKey: String) {
        dataStore.saveCredentials(url, anonKey)
        userPrefs.saveLastMigrationVersion(0)
    }

    override suspend fun clearCredentials() {
        dataStore.clearCredentials()
        userPrefs.saveLastMigrationVersion(0)
    }
}
