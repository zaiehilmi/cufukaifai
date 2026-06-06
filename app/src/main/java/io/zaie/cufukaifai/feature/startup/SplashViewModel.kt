package io.zaie.cufukaifai.feature.startup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.repository.CredentialRepository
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
    private val credentialRepository: CredentialRepository,
) : ViewModel() {

    val destination: StateFlow<StartupDestination>
        field = MutableStateFlow<StartupDestination>(StartupDestination.Loading)

    init {
        checkCredentials()
    }

    private fun checkCredentials() {
        viewModelScope.launch {
            val credentials = credentialRepository.credentials.first()
            destination.value = if (credentials.isValid) {
                StartupDestination.Dashboard
            } else {
                StartupDestination.Welcome
            }
        }
    }
}
