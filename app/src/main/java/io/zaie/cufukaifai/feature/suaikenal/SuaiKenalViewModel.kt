package io.zaie.cufukaifai.feature.suaikenal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.ProfilPengguna
import io.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import io.zaie.cufukaifai.core.domain.repository.ProfilPenggunaRepository
import io.zaie.cufukaifai.feature.suaikenal.model.MaritalStatus
import io.zaie.cufukaifai.feature.suaikenal.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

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

@KoinViewModel
class SuaiKenalViewModel(
    private val profilRepo: ProfilPenggunaRepository,
) : ViewModel() {

    val uiState: StateFlow<OnboardingUiState>
        field = MutableStateFlow(OnboardingUiState())

    fun setMaritalStatus(status: MaritalStatus) {
        uiState.update { it.copy(profile = it.profile.copy(maritalStatus = status)) }
    }

    fun setChildCount(count: Int) {
        val clamped = count.coerceIn(0, 20)
        uiState.update { it.copy(profile = it.profile.copy(childCount = clamped)) }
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
        val current = uiState.value.profile
        val profil = ProfilPengguna(
            statusPerkahwinan = when (current.maritalStatus) {
                MaritalStatus.SINGLE -> StatusPerkahwinan.BUJANG
                MaritalStatus.MARRIED -> StatusPerkahwinan.BERKAHWIN
            },
            bilanganAnak = current.childCount,
            isOku = current.isOku,
        )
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
                    profile = it.profile.copy(hasSalarySlip = false),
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
                    profile = it.profile.copy(hasSalarySlip = true),
                    isComplete = true,
                )
            }
        }
    }
}
