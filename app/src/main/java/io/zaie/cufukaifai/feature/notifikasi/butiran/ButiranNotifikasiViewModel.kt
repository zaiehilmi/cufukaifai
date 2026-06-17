package io.zaie.cufukaifai.feature.notifikasi.butiran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.Pemberitahuan
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.PemberitahuanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class ButiranNotifikasiUiState(
    val pemberitahuan: Pemberitahuan? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@KoinViewModel
class ButiranNotifikasiViewModel(
    private val repo: PemberitahuanRepository
) : ViewModel() {

    val uiState: StateFlow<ButiranNotifikasiUiState>
        field = MutableStateFlow(ButiranNotifikasiUiState())

    fun muatButiran(id: String) {
        viewModelScope.launch {
            // Nota: Tambah method getById dalam repository jika perlu, 
            // buat masa ini kita cari dari list aktif atau fetch semula
            uiState.update { it.copy(isLoading = true) }
            repo.getPemberitahuanAktif().collect { res ->
                if (res is Resource.Success) {
                    val item = res.data.find { it.id == id }
                    uiState.update {
                        it.copy(
                            pemberitahuan = item,
                            isLoading = false,
                            error = if (item == null) "Notifikasi tidak dijumpai" else null
                        )
                    }
                    // Mark as read bila dibuka
                    item?.let { repo.markAsRead(it.id) }
                } else if (res is Resource.Error) {
                    uiState.update { it.copy(isLoading = false, error = res.error.asString()) }
                }
            }
        }
    }
}
