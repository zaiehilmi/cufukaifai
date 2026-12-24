package com.zaie.cufukaifai.feature.profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.data.session.AppSession
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.repository.ProfilPenggunaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class ProfilUiState(
    val profil: ProfilPengguna = ProfilPengguna(),
    val tahunAktif: TahunTaksiran? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@KoinViewModel
class ProfilViewModel(
    private val profilRepo: ProfilPenggunaRepository,
    private val appSession: AppSession,
) : ViewModel() {

    val uiState: StateFlow<ProfilUiState>
        field = MutableStateFlow(ProfilUiState())

    init {
        observeProfil()
    }

    private fun observeProfil() {
        viewModelScope.launch {
            appSession.tahunAktif
                .flatMapLatest { tahun ->
                    profilRepo.dapatkanProfil(bagiTahunId = tahun?.id).map { profil ->
                        Pair(tahun, profil)
                    }
                }
                .collect { (tahun, profil) ->
                    uiState.update {
                        it.copy(
                            profil = profil,
                            tahunAktif = tahun,
                        )
                    }
                }
        }
    }
}
