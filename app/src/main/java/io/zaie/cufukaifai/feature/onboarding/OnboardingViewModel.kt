package io.zaie.cufukaifai.feature.onboarding

import androidx.lifecycle.ViewModel
import io.zaie.cufukaifai.feature.onboarding.model.MaritalStatus
import io.zaie.cufukaifai.feature.onboarding.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.MARITAL_STATUS,
    val profile: UserProfile = UserProfile(),
    val showSalarySlipSheet: Boolean = false,
    val isComplete: Boolean = false,
)

enum class OnboardingStep(val index: Int, val total: Int = 4) {
    MARITAL_STATUS(1),
    CHILDREN(2),
    OKU(3),
    SALARY_SLIP(4),
}

class OnboardingViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun setMaritalStatus(status: MaritalStatus) {
        _uiState.update { it.copy(profile = it.profile.copy(maritalStatus = status)) }
    }

    fun setChildCount(count: Int) {
        val clamped = count.coerceIn(0, 20)
        _uiState.update { it.copy(profile = it.profile.copy(childCount = clamped)) }
    }

    fun setOku(isOku: Boolean) {
        _uiState.update { it.copy(profile = it.profile.copy(isOku = isOku)) }
    }

    fun nextStep() {
        _uiState.update { state ->
            when (state.step) {
                OnboardingStep.MARITAL_STATUS -> state.copy(step = OnboardingStep.CHILDREN)
                OnboardingStep.CHILDREN -> state.copy(step = OnboardingStep.OKU)
                OnboardingStep.OKU -> state.copy(
                    showSalarySlipSheet = true,
                    step = OnboardingStep.SALARY_SLIP
                )

                OnboardingStep.SALARY_SLIP -> state
            }
        }
    }

    fun previousStep() {
        _uiState.update { state ->
            when (state.step) {
                OnboardingStep.MARITAL_STATUS -> state
                OnboardingStep.CHILDREN -> state.copy(step = OnboardingStep.MARITAL_STATUS)
                OnboardingStep.OKU -> state.copy(step = OnboardingStep.CHILDREN)
                OnboardingStep.SALARY_SLIP -> state.copy(
                    step = OnboardingStep.OKU,
                    showSalarySlipSheet = false,
                )
            }
        }
    }

    fun dismissSalarySlipSheet() {
        _uiState.update { it.copy(showSalarySlipSheet = false) }
    }

    fun skipSalarySlip() {
        _uiState.update {
            it.copy(
                showSalarySlipSheet = false,
                profile = it.profile.copy(hasSalarySlip = false),
                isComplete = true,
            )
        }
    }

    fun confirmSalarySlipUploaded() {
        _uiState.update {
            it.copy(
                showSalarySlipSheet = false,
                profile = it.profile.copy(hasSalarySlip = true),
                isComplete = true,
            )
        }
    }
}