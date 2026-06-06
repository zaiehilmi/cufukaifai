package io.zaie.cufukaifai.feature.auth


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import io.zaie.cufukaifai.core.domain.repository.CredentialRepository
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class LoginUiState(
    val url: String = "",
    val anonKey: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
) {
    val isFormValid: Boolean
        get() = url.isNotBlank() && anonKey.isNotBlank()
}

@KoinViewModel
class LoginViewModel(
    private val credentialRepository: CredentialRepository,
    private val supabaseClientManager: SupabaseClientManager,
) : ViewModel() {

    val uiState: StateFlow<LoginUiState>
        field = MutableStateFlow(LoginUiState())

    fun setUrl(value: String) =
        uiState.update { it.copy(url = value, error = null) }

    fun setAnonKey(value: String) =
        uiState.update { it.copy(anonKey = value, error = null) }

    fun connect() {
        val state = uiState.value
        if (!state.isFormValid) return

        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val url = state.url.trim()
                if (!url.startsWith("https://")) {
                    uiState.update {
                        it.copy(isLoading = false, error = "URL mesti bermula dengan https://")
                    }
                    return@launch
                }

                credentialRepository.saveCredentials(
                    url = url,
                    anonKey = state.anonKey.trim(),
                )

                supabaseClientManager.testConnection()
                
                uiState.update { it.copy(isLoading = false, isSuccess = true) }

            } catch (e: TimeoutCancellationException) {
                uiState.update {
                    it.copy(isLoading = false, error = "Sambungan tamat masa. Semak URL kau.")
                }
            } catch (e: Exception) {
                uiState.update {
                    it.copy(isLoading = false, error = "Gagal menyambung: ${e.message}")
                }
            }
        }
    }

    fun dismissError() =
        uiState.update { it.copy(error = null) }
}
