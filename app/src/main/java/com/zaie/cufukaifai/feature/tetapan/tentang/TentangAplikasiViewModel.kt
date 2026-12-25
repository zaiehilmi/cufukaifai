package com.zaie.cufukaifai.feature.tetapan.tentang

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.util.sekarang
import com.zaie.cufukaifai.util.AppUpdateManager
import com.zaie.cufukaifai.util.KemaskiniTersedia
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import org.koin.core.annotation.KoinViewModel

data class TentangAplikasiUiState(
    val versiNama: String = "",
    val versiKod: Long = 0L,
    val kemaskiniTersedia: KemaskiniTersedia? = null,
    val sedangSemak: Boolean = false,
    val ralatSemakan: Boolean = false,
    val sedangMuatTurun: Boolean = false,
    val kemajuanMuatTurun: Float? = null,
    val failApkSediaDipasang: Boolean = false,
    val ralatMuatTurun: Boolean = false,
    val tahunSemasa: Int = sekarang().toLocalDateTime(TimeZoneContext.System.currentTimeZone()).year,
)

@KoinViewModel
class TentangAplikasiViewModel(
    private val appUpdateManager: AppUpdateManager,
) : ViewModel() {

    val uiState: StateFlow<TentangAplikasiUiState>
        field = MutableStateFlow(TentangAplikasiUiState())

    init {
        appUpdateManager.state
            .onEach { s ->
                uiState.update {
                    it.copy(
                        versiNama = s.versiSemasa.nama,
                        versiKod = s.versiSemasa.kod,
                        kemaskiniTersedia = s.kemaskiniTersedia,
                        sedangSemak = s.sedangSemak,
                        ralatSemakan = s.ralatSemakan,
                        sedangMuatTurun = s.sedangMuatTurun,
                        kemajuanMuatTurun = s.kemajuanMuatTurun,
                        failApkSediaDipasang = s.failApkSiap?.exists() == true,
                        ralatMuatTurun = s.ralatMuatTurun,
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun tandakanDilihat() {
        appUpdateManager.tandakanKemaskiniDilihat()
    }

    fun semakKemaskini() {
        appUpdateManager.semakManual()
    }

    fun muatTurunDanPasang() {
        appUpdateManager.muatTurunDanPasang()
    }
}
