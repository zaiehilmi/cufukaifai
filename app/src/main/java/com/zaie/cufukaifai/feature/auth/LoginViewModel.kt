package com.zaie.cufukaifai.feature.auth


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.usecase.auth.LoginUseCase
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class LoginUiState(
    val url: String = "",
    val anonKey: String = "",
    val isLoading: Boolean = false,
    val error: UiText? = null,
    val isSuccess: Boolean = false,
) {
    val isFormValid: Boolean
        get() = url.isNotBlank() && anonKey.isNotBlank()
}

@KoinViewModel
class LoginViewModel(
    private val loginUseCase: LoginUseCase,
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

            when (val result = loginUseCase(state.url, state.anonKey)) {
                is Resource.Success -> {
                    uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }

                is Resource.Error -> {
                    uiState.update { it.copy(isLoading = false, error = result.error.toUiText()) }
                }

                else -> {}
            }
        }
    }

    fun dismissError() =
        uiState.update { it.copy(error = null) }
}
