package io.zaie.cufukaifai.feature.pelepasan.tambahResit

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.Resit
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.koin.core.annotation.KoinViewModel
import kotlin.time.Clock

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

@KoinViewModel
class TambahResitViewModel(
    private val repository: ResitRepository,
    application: Application
) : AndroidViewModel(application) {

    val uiState: StateFlow<TambahResitUiState>
        field = MutableStateFlow(TambahResitUiState())

    fun setVendor(value: String) =
        uiState.update { it.copy(vendor = value) }

    fun setAmaun(value: String) =
        uiState.update { it.copy(amaun = value.filter { c -> c.isDigit() || c == '.' }) }

    fun setTarikh(value: String) =
        uiState.update { it.copy(tarikh = value) }

    fun setNota(value: String) =
        uiState.update { it.copy(nota = value) }

    fun setGambar(uri: Uri?, nama: String?) =
        uiState.update { it.copy(gambarUri = uri, gambarNama = nama) }

    fun clearGambar() =
        uiState.update { it.copy(gambarUri = null, gambarNama = null) }

    fun clearError() =
        uiState.update { it.copy(error = null) }

    fun submit(kategoriId: String, onSuccess: () -> Unit) {
        val state = uiState.value
        if (!state.isFormValid) return

        uiState.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            var gambarUrl: String? = null

            // 1. Upload gambar jika ada
            state.gambarUri?.let { uri ->
                val bytes = getApplication<Application>().contentResolver.openInputStream(uri)
                    ?.use { it.readBytes() }
                if (bytes != null) {
                    val tarikhObj = parseDate(state.tarikh)
                    val uploadResult = repository.muatNaikFail(
                        tahun = tarikhObj.year,
                        vendor = state.vendor,
                        namaFail = state.gambarNama ?: "resit.jpg",
                        bytes = bytes
                    )
                    when (uploadResult) {
                        is Resource.Success -> {
                            gambarUrl = uploadResult.data
                        }

                        is Resource.Error -> {
                            uiState.update {
                                it.copy(
                                    isSubmitting = false,
                                    error = "Gagal memuat naik gambar: ${uploadResult.error.asString()}"
                                )
                            }
                            return@launch
                        }


                        else -> {
                            Log.w("ViewModel", "Status muat naik tidak diketahui")
                        }
                    }
                }
            }

            // 2. Insert resit
            val resit = Resit(
                id = "", // Biar Postgres generate
                kategoriId = kategoriId,
                tarikh = parseDate(state.tarikh),
                amaun = state.amaun.toDoubleOrNull() ?: 0.0,
                vendor = state.vendor,
                nota = state.nota,
                gambarUrl = gambarUrl,
                createdAt = Clock.System.now() // Biar Postgres generate, tapi domain perlukan value
            )

            val result = repository.tambah(resit)

            uiState.update { it.copy(isSubmitting = false) }

            if (result is Resource.Success) {
                onSuccess()
            } else if (result is Resource.Error) {
                uiState.update { it.copy(error = result.error.asString()) }
            }

        }
    }
}

private fun parseDate(dateStr: String): LocalDate {
    // Formatter dari TambahResitDatePicker guna "d MMM yyyy"
    // Kita perlu convert ke LocalDate ISO "yyyy-MM-dd"
    // Contoh: "12 Mac 2024" -> "2024-03-12"
    // Untuk memudahkan, kita patut simpan Tarikh dalam format ISO dalam state
    // atau buat parsing yang betul.

    // Buat sementara, kita assume format d MMM yyyy dan parsing manual atau guna SimpleDateFormat
    return try {
        val sdf =
            java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale.forLanguageTag("ms-MY"))
        val date = sdf.parse(dateStr)
        val cal = java.util.Calendar.getInstance()
        cal.time = date!!
        LocalDate(
            cal.get(java.util.Calendar.YEAR),
            cal.get(java.util.Calendar.MONTH) + 1,
            cal.get(java.util.Calendar.DAY_OF_MONTH)
        )
    } catch (_: Exception) {
        val localDate = java.time.LocalDate.now()
        LocalDate(localDate.year, localDate.monthValue, localDate.dayOfMonth)
    }
}
