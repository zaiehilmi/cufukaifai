package com.zaie.cufukaifai.feature.startup

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.data.remote.migration.MigrationManager
import com.zaie.cufukaifai.core.domain.repository.CredentialRepository
import com.zaie.cufukaifai.feature.tetapan.admin.PembersihanTahunWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

sealed interface StartupDestination {
    data object Loading : StartupDestination
    data object Welcome : StartupDestination
    data object Dashboard : StartupDestination
}

@KoinViewModel
class SplashViewModel(
    private val context: Context,
    private val credentialRepository: CredentialRepository,
    private val migrationManager: MigrationManager,
) : ViewModel() {

    val destination: StateFlow<StartupDestination>
        field = MutableStateFlow<StartupDestination>(StartupDestination.Loading)

    init {
        checkCredentials()
    }

    private fun checkCredentials() {
        viewModelScope.launch {
            val credentials = credentialRepository.credentials.first()
            if (credentials.isValid) {
                // Jalankan migrasi jika perlu (untuk handle update app)
                migrationManager.checkAndRunMigrations()
                PembersihanTahunWorker.jalankanSegera(context)
                destination.value = StartupDestination.Dashboard
            } else {
                destination.value = StartupDestination.Welcome
            }
        }
    }
}
