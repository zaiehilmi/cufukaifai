package com.zaie.cufukaifai.feature.tetapan.tema

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.data.local.UserPreferencesDataStore
import com.zaie.cufukaifai.core.model.enum.ModTema
import com.zaie.cufukaifai.core.model.enum.PilihanTema
import com.zaie.cufukaifai.core.model.enum.SumberWarnaTema
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class TetapanTemaUiState(
    val pilihanTersimpan: PilihanTema = PilihanTema(),
    val drafModTema: ModTema = ModTema.IKUT_SISTEM,
    val drafSumberWarna: SumberWarnaTema = SumberWarnaTema.WARNA_BULANAN,
    val sudahDimuatkan: Boolean = false,
    val sedangMenyimpan: Boolean = false,
) {
    val drafPilihan: PilihanTema
        get() = PilihanTema(modTema = drafModTema, sumberWarna = drafSumberWarna)

    val adaPerubahan: Boolean
        get() = sudahDimuatkan && drafPilihan != pilihanTersimpan
}

@KoinViewModel
class TetapanTemaViewModel(
    private val userPreferencesDataStore: UserPreferencesDataStore,
) : ViewModel() {

    val uiState: StateFlow<TetapanTemaUiState>
        field = MutableStateFlow(TetapanTemaUiState())

    init {
        userPreferencesDataStore.pilihanTema
            .onEach { tersimpan ->
                uiState.update { state ->
                    if (!state.sudahDimuatkan) {
                        state.copy(
                            pilihanTersimpan = tersimpan,
                            drafModTema = tersimpan.modTema,
                            drafSumberWarna = tersimpan.sumberWarna,
                            sudahDimuatkan = true,
                        )
                    } else {
                        state.copy(pilihanTersimpan = tersimpan)
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun pilihModTema(mod: ModTema) {
        uiState.update { it.copy(drafModTema = mod) }
    }

    fun pilihSumberWarna(sumber: SumberWarnaTema) {
        uiState.update { it.copy(drafSumberWarna = sumber) }
    }

    fun simpanTema(onSelesai: () -> Unit) {
        val state = uiState.value
        if (!state.adaPerubahan || state.sedangMenyimpan) return

        val pilihanBaharu = state.drafPilihan
        uiState.update { it.copy(sedangMenyimpan = true) }

        viewModelScope.launch {
            try {
                userPreferencesDataStore.simpanPilihanTema(pilihanBaharu)
                uiState.update { it.copy(pilihanTersimpan = pilihanBaharu) }
                onSelesai()
            } finally {
                uiState.update { it.copy(sedangMenyimpan = false) }
            }
        }
    }
}
