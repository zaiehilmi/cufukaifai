package com.zaie.cufukaifai.feature.profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.data.session.AppSession
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.ProfilPenggunaRepository
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class KemaskiniProfilUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val tahunList: List<TahunTaksiran> = emptyList(),
    val tahunDipilih: TahunTaksiran? = null,
    val profil: ProfilPengguna = ProfilPengguna(),
)

@KoinViewModel
class KemaskiniProfilViewModel(
    private val profilRepo: ProfilPenggunaRepository,
    private val tahunRepo: TahunTaksiranRepository,
    private val appSession: AppSession,
) : ViewModel() {

    val uiState: StateFlow<KemaskiniProfilUiState>
        field = MutableStateFlow(KemaskiniProfilUiState())

    private var muatProfilJob: Job? = null

    init {
        muatSenaraiTahun()
    }

    private fun muatSenaraiTahun() {
        viewModelScope.launch {
            tahunRepo.getTahunList().collect { res ->
                when (res) {
                    is Resource.Success -> {
                        val senarai = res.data
                        val tahunDipilih = uiState.value.tahunDipilih
                            ?: appSession.tahunAktif.value?.let { aktif ->
                                senarai.find { it.id == aktif.id }
                            }
                            ?: senarai.firstOrNull()

                        uiState.update {
                            it.copy(
                                tahunList = senarai,
                                tahunDipilih = tahunDipilih,
                            )
                        }
                        muatProfilBagi(tahunDipilih?.id)
                    }

                    is Resource.Error -> {
                        muatProfilBagi(appSession.tahunAktif.value?.id)
                    }

                    is Resource.Loading -> {
                        if (uiState.value.tahunList.isEmpty()) {
                            uiState.update { it.copy(isLoading = true) }
                        }
                    }
                }
            }
        }
    }

    private fun muatProfilBagi(tahunId: String?) {
        muatProfilJob?.cancel()
        muatProfilJob = viewModelScope.launch {
            val profil = profilRepo.dapatkanProfil(bagiTahunId = tahunId).first()
            uiState.update {
                it.copy(
                    isLoading = false,
                    profil = profil,
                )
            }
        }
    }

    fun pilihTahun(tahun: TahunTaksiran) {
        if (uiState.value.tahunDipilih?.id == tahun.id) return
        uiState.update { it.copy(tahunDipilih = tahun, isLoading = true) }
        muatProfilBagi(tahun.id)
    }

    fun setStatusPerkahwinan(status: StatusPerkahwinan) {
        uiState.update { state ->
            val pasanganTiadaPendapatan =
                if (status == StatusPerkahwinan.BUJANG) false else state.profil.pasanganTiadaPendapatan
            state.copy(
                profil = state.profil.copy(
                    statusPerkahwinan = status,
                    pasanganTiadaPendapatan = pasanganTiadaPendapatan,
                )
            )
        }
    }

    fun setPasanganTiadaPendapatan(tiadaPendapatan: Boolean) {
        uiState.update { state ->
            state.copy(
                profil = state.profil.copy(pasanganTiadaPendapatan = tiadaPendapatan)
            )
        }
    }

    fun setBilanganAnak(bilangan: Int) {
        val clamped = bilangan.coerceIn(0, 20)
        uiState.update { state ->
            state.copy(profil = state.profil.copy(bilanganAnak = clamped))
        }
    }

    fun setOku(isOku: Boolean) {
        uiState.update { state ->
            state.copy(profil = state.profil.copy(isOku = isOku))
        }
    }

    fun simpan(onSuccess: () -> Unit) {
        val state = uiState.value
        viewModelScope.launch {
            uiState.update { it.copy(isSaving = true) }
            profilRepo.simpanProfil(
                bagiTahunId = state.tahunDipilih?.id,
                profil = state.profil,
            )
            uiState.update { it.copy(isSaving = false) }
            onSuccess()
        }
    }
}
