package io.zaie.cufukaifai.feature.tetapan.tetapanSupabase

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.repository.CredentialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class TetapanSupabaseUiState(
    val url: String = "",
    val anonKey: String = "",
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
) {
    val isFormValid: Boolean get() = url.isNotBlank() && anonKey.isNotBlank()
}

@KoinViewModel
class TetapanSupabaseViewModel(
    private val credentialRepository: CredentialRepository,
) : ViewModel() {

    val uiState: StateFlow<TetapanSupabaseUiState>
        field = MutableStateFlow(TetapanSupabaseUiState())

    init {
        loadCredentials()
    }

    private fun loadCredentials() {
        viewModelScope.launch {
            try {
                credentialRepository.credentials.first().let { creds ->
                    uiState.update { it.copy(url = creds.url, anonKey = creds.anonKey) }
                }
            } catch (e: Exception) {
                Log.e("TetapanSupabaseVM", "Gagal memuatkan data", e)
                uiState.update { it.copy(error = "Gagal memuatkan data: ${e.message}") }
            }
        }
    }

    fun onUrlChange(url: String) {
        uiState.update { it.copy(url = url, error = null) }
    }

    fun onAnonKeyChange(key: String) {
        uiState.update { it.copy(anonKey = key, error = null) }
    }

    fun simpan() {
        if (!uiState.value.isFormValid) return

        viewModelScope.launch {
            try {
                uiState.update { it.copy(isLoading = true, error = null) }
                credentialRepository.saveCredentials(uiState.value.url, uiState.value.anonKey)
                uiState.update { it.copy(isLoading = false, isSaved = true) }
            } catch (e: Exception) {
                Log.e("TetapanSupabaseVM", "Gagal menyimpan data", e)
                uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Gagal menyimpan: ${e.message}"
                    )
                }
            }
        }
    }

    fun putusSambungan() {
        viewModelScope.launch {
            try {
                credentialRepository.clearCredentials()
            } catch (e: Exception) {
                Log.e("TetapanSupabaseVM", "Gagal memutus sambungan", e)
            }
        }
    }

    fun resetSavedState() {
        uiState.update { it.copy(isSaved = false) }
    }
}
