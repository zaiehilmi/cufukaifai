package io.zaie.cufukaifai.feature.startup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.zaie.cufukaifai.core.domain.repository.CredentialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface StartupDestination {
    data object Loading : StartupDestination
    data object Welcome : StartupDestination
    data object Dashboard : StartupDestination
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val credentialRepository: CredentialRepository,
) : ViewModel() {

    private val _destination = MutableStateFlow<StartupDestination>(StartupDestination.Loading)
    val destination: StateFlow<StartupDestination> = _destination.asStateFlow()

    init {
        checkCredentials()
    }

    private fun checkCredentials() {
        viewModelScope.launch {
            val credentials = credentialRepository.credentials.first()
            _destination.value = if (credentials.isValid) {
                StartupDestination.Dashboard
            } else {
                StartupDestination.Welcome
            }
        }
    }
}