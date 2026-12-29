package com.zaie.cufukaifai.feature.tetapan.tetapanSupabase

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.data.local.SupabaseCredentials
import com.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import com.zaie.cufukaifai.core.data.session.AppSession
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.CredentialRepository
import com.zaie.cufukaifai.core.domain.usecase.auth.LoginUseCase
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import kotlin.coroutines.cancellation.CancellationException

data class TetapanSupabaseUiState(
    val url: String = "",
    val anonKey: String = "",
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val isDisconnected: Boolean = false,
    val error: UiText? = null,
) {
    val isFormValid: Boolean get() = url.isNotBlank() && anonKey.isNotBlank()
}

@KoinViewModel
class TetapanSupabaseViewModel(
    private val credentialRepository: CredentialRepository,
    private val loginUseCase: LoginUseCase,
    private val supabaseClientManager: SupabaseClientManager,
    private val appSession: AppSession,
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
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TetapanSupabaseVM", "Gagal memuatkan data", e)
                uiState.update { it.copy(error = UiText.of(R.string.supabase_error_load, e.message.orEmpty())) }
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
        if (!uiState.value.isFormValid || uiState.value.isLoading) return

        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = loginUseCase(uiState.value.url, uiState.value.anonKey)) {
                is Resource.Success -> {
                    uiState.update { it.copy(isLoading = false, isSaved = true) }
                }

                is Resource.Error -> {
                    uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.error.toUiText(),
                        )
                    }
                }

                else -> {}
            }
        }
    }

    fun putusSambungan() {
        if (uiState.value.isLoading) return

        viewModelScope.launch {
            try {
                uiState.update { it.copy(isLoading = true, error = null) }
                credentialRepository.clearCredentials()
                appSession.setTahunAktif(null)
                supabaseClientManager.kemaskiniClient(SupabaseCredentials("", ""))
                uiState.update { it.copy(isLoading = false, isDisconnected = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TetapanSupabaseVM", "Gagal memutus sambungan", e)
                uiState.update {
                    it.copy(
                        isLoading = false,
                        error = UiText.of(R.string.supabase_error_disconnect, e.message.orEmpty()),
                    )
                }
            }
        }
    }

    fun resetSavedState() {
        uiState.update { it.copy(isSaved = false) }
    }
}
