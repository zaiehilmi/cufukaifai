package io.zaie.cufukaifai.feature.auth


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import io.zaie.cufukaifai.core.domain.repository.CredentialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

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

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val credentialRepository: CredentialRepository,
    private val supabaseClientManager: SupabaseClientManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun setUrl(value: String) =
        _uiState.update { it.copy(url = value, error = null) }

    fun setAnonKey(value: String) =
        _uiState.update { it.copy(anonKey = value, error = null) }

    fun connect() {
        val state = _uiState.value
        if (!state.isFormValid) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                // Validate URL format
                val url = state.url.trim()
                if (!url.startsWith("https://")) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "URL mesti bermula dengan https://",
                        )
                    }
                    return@launch
                }

                // Simpan credentials ke DataStore
                // SupabaseClientManager akan auto-detect perubahan dan recreate client
                credentialRepository.saveCredentials(
                    url = url,
                    anonKey = state.anonKey.trim(),
                )

                // Tunggu client ready
                // Dalam production boleh tambah connection test di sini
                // contoh: supabaseClientManager.requireClient().from("tahun_taksiran").select()

                _uiState.update { it.copy(isLoading = false, isSuccess = true) }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Gagal menyambung: ${e.message}",
                    )
                }
            }
        }
    }

    fun dismissError() =
        _uiState.update { it.copy(error = null) }
}