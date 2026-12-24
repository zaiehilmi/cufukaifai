package com.zaie.cufukaifai.feature.suaikenal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.core.domain.repository.ProfilPenggunaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.MARITAL_STATUS,
    val profile: ProfilPengguna = ProfilPengguna(),
    val showSalarySlipSheet: Boolean = false,
    val isComplete: Boolean = false,
)

enum class OnboardingStep(val index: Int, val total: Int = 4) {
    MARITAL_STATUS(1),
    CHILDREN(2),
    OKU(3),
    SALARY_SLIP(4),
}

@KoinViewModel
class SuaiKenalViewModel(
    private val profilRepo: ProfilPenggunaRepository,
) : ViewModel() {

    val uiState: StateFlow<OnboardingUiState>
        field = MutableStateFlow(OnboardingUiState())

    fun setMaritalStatus(status: StatusPerkahwinan) {
        uiState.update { it.copy(profile = it.profile.copy(statusPerkahwinan = status)) }
    }

    fun setChildCount(count: Int) {
        val clamped = count.coerceIn(0, 20)
        uiState.update { it.copy(profile = it.profile.copy(bilanganAnak = clamped)) }
    }

    fun setOku(isOku: Boolean) {
        uiState.update { it.copy(profile = it.profile.copy(isOku = isOku)) }
    }

    fun nextStep() {
        uiState.update { state ->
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
        uiState.update { state ->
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
        uiState.update { it.copy(showSalarySlipSheet = false) }
    }

    fun simpanProfilOnboarding(onSelesai: () -> Unit = {}) {
        val profil = uiState.value.profile
        viewModelScope.launch {
            profilRepo.simpanProfil(bagiTahunId = null, profil = profil)
            onSelesai()
        }
    }

    fun skipSalarySlip() {
        simpanProfilOnboarding {
            uiState.update {
                it.copy(
                    showSalarySlipSheet = false,
                    isComplete = true,
                )
            }
        }
    }

    fun confirmSalarySlipUploaded() {
        simpanProfilOnboarding {
            uiState.update {
                it.copy(
                    showSalarySlipSheet = false,
                    isComplete = true,
                )
            }
        }
    }
}
