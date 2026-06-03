package io.zaie.cufukaifai.feature.pelepasan.tambahResit

import android.net.Uri
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class TambahResitUiState(
    val vendor: String = "",
    val amaun: String = "",
    val tarikh: String = "",
    val nota: String = "",
    val gambarUri: Uri? = null,
    val gambarNama: String? = null,
    val isSubmitting: Boolean = false,
    val error: String? = null,
) {
    val isFormValid: Boolean
        get() = vendor.isNotBlank() &&
                amaun.isNotBlank() &&
                tarikh.isNotBlank()
}

class TambahResitViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(TambahResitUiState())
    val uiState: StateFlow<TambahResitUiState> = _uiState.asStateFlow()

    fun setVendor(value: String) =
        _uiState.update { it.copy(vendor = value) }

    fun setAmaun(value: String) =
        _uiState.update { it.copy(amaun = value.filter { c -> c.isDigit() || c == '.' }) }

    fun setTarikh(value: String) =
        _uiState.update { it.copy(tarikh = value) }

    fun setNota(value: String) =
        _uiState.update { it.copy(nota = value) }

    fun setGambar(uri: Uri?, nama: String?) =
        _uiState.update { it.copy(gambarUri = uri, gambarNama = nama) }

    fun clearGambar() =
        _uiState.update { it.copy(gambarUri = null, gambarNama = null) }

    fun submit(kategoriId: String, onSuccess: () -> Unit) {
        if (!_uiState.value.isFormValid) return
        _uiState.update { it.copy(isSubmitting = true) }

        // TODO: insert ke Supabase
        // 1. Insert resit ke table resit dengan kategori_id
        // 2. Upload gambar ke Supabase Storage jika ada
        // 3. Kemaskini ringkasan_tahunan via Edge Function

        _uiState.update { it.copy(isSubmitting = false) }
        onSuccess()
    }
}
