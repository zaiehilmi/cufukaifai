package com.zaie.cufukaifai.feature.tetapan

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.data.local.UserPreferencesDataStore
import com.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import com.zaie.cufukaifai.core.model.enum.PilihanTema
import com.zaie.cufukaifai.core.util.sekarang
import com.zaie.cufukaifai.util.AppUpdateManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class TetapanUiState(
    val peringatanPelepasanAktif: Boolean = false,
    val pilihanTema: PilihanTema = PilihanTema(),
    val versiSemasa: String = "",
    val adaKemaskiniTersedia: Boolean = false,
    val adaDotKemaskini: Boolean = false,
)

@KoinViewModel
class TetapanViewModel(
    private val context: Context,
    private val userPreferencesDataStore: UserPreferencesDataStore,
    private val supabaseClientManager: SupabaseClientManager,
    private val appUpdateManager: AppUpdateManager,
) : ViewModel() {

    val uiState: StateFlow<TetapanUiState>
        field = MutableStateFlow(TetapanUiState())

    init {
        userPreferencesDataStore.peringatanPelepasanAktif
            .onEach { aktif ->
                uiState.update { it.copy(peringatanPelepasanAktif = aktif) }
            }
            .launchIn(viewModelScope)

        userPreferencesDataStore.pilihanTema
            .onEach { tema ->
                uiState.update { it.copy(pilihanTema = tema) }
            }
            .launchIn(viewModelScope)

        appUpdateManager.state
            .onEach { s ->
                uiState.update {
                    it.copy(
                        versiSemasa = s.versiSemasa.nama,
                        adaKemaskiniTersedia = s.kemaskiniTersedia != null,
                        adaDotKemaskini = s.adaDotKemaskini,
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun tukarPeringatanPelepasan(aktif: Boolean) {
        viewModelScope.launch {
            userPreferencesDataStore.simpanPeringatanPelepasanAktif(aktif)

            if (!aktif) {
                PeringatanPelepasanWorker.cancel(context)
                return@launch
            }

            PeringatanPelepasanWorker.enqueue(context)
            val sekarangMs = sekarang().toEpochMilliseconds()
            if (supabaseClientManager.testConnection() ||
                userPreferencesDataStore.aktivitiSupabaseTerakhirMs.first() == 0L
            ) {
                userPreferencesDataStore.simpanAktivitiSupabaseTerakhirMs(sekarangMs)
            }
        }
    }
}
