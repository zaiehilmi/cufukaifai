package com.zaie.cufukaifai.core.domain.repository

import com.zaie.cufukaifai.core.data.local.SupabaseCredentials
import kotlinx.coroutines.flow.Flow

interface CredentialRepository {
    val credentials: Flow<SupabaseCredentials>

    suspend fun saveCredentials(url: String, anonKey: String)
    suspend fun clearCredentials()
}
