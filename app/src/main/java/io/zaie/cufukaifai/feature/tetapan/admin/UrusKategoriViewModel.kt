package io.zaie.cufukaifai.feature.tetapan.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import kotlin.time.Clock

data class UrusKategoriUiState(
    val isLoading: Boolean = false,
    val kategoriList: List<KategoriPelepasan> = emptyList(),
    val filterAktif: Boolean? = null,
    val error: String? = null,
    val isSuccess: Boolean = false,
)

@KoinViewModel
class UrusKategoriViewModel(
    private val repository: KategoriPelepasanRepository
) : ViewModel() {

    val uiState: StateFlow<UrusKategoriUiState>
        field = MutableStateFlow(UrusKategoriUiState())

    init {
        muatSemuaKategori()
    }

    fun muatSemuaKategori() {
        uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            repository.dapatkanSemua().collect { result ->
                when (result) {
                    is Resource.Success -> {
                        uiState.update { it.copy(isLoading = false, kategoriList = result.data) }
                    }

                    is Resource.Error -> {
                        uiState.update {
                            it.copy(
                                isLoading = false,
                                error = result.error.toString()
                            )
                        }
                    }

                    is Resource.Loading -> {
                        uiState.update { it.copy(isLoading = true) }
                    }
                }
            }
        }
    }

    fun setFilterAktif(aktif: Boolean?) {
        uiState.update { it.copy(filterAktif = aktif) }
    }

    fun tambahKategori(
        nama: String,
        kod: String,
        had: Double,
        deskripsi: String,
        tahunId: String = "2025" // Default untuk sekarang
    ) {
        viewModelScope.launch {
            val kategori = KategoriPelepasan(
                id = "",
                tahunId = tahunId,
                kod = kod,
                nama = nama,
                hadMaksimum = had,
                aktif = true,
                isCustom = true,
                susunan = uiState.value.kategoriList.size + 1,
                deskripsiRingkas = deskripsi,
                createdAt = Clock.System.now()
            )
            val result = repository.tambah(kategori)
            if (result is Resource.Success) {
                muatSemuaKategori()
            } else if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.toString()) }
            }
        }
    }

    fun toggleAktif(kategori: KategoriPelepasan) {
        viewModelScope.launch {
            val updated = kategori.copy(aktif = !kategori.aktif)
            val result = repository.kemaskini(updated)
            if (result is Resource.Success) {
                muatSemuaKategori()
            }
        }
    }

    fun padamKategori(id: String) {
        viewModelScope.launch {
            val result = repository.padam(id)
            if (result is Resource.Success) {
                muatSemuaKategori()
            }
        }
    }

    fun clearError() = uiState.update { it.copy(error = null) }
}
