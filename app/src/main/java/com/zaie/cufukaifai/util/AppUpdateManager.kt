package com.zaie.cufukaifai.util

import android.content.Context
import com.zaie.cufukaifai.core.data.local.UserPreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Single
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

data class AppUpdateState(
    val versiSemasa: VersiAplikasi,
    val kemaskiniTersedia: KemaskiniTersedia? = null,
    val tagDilihat: String? = null,
    val sedangSemak: Boolean = false,
    val ralatSemakan: Boolean = false,
    val sedangMuatTurun: Boolean = false,
    val kemajuanMuatTurun: Float? = null,
    val failApkSiap: File? = null,
    val ralatMuatTurun: Boolean = false,
) {
    val adaDotKemaskini: Boolean
        get() = kemaskiniTersedia != null && kemaskiniTersedia.tag != tagDilihat
}

@Single
class AppUpdateManager(
    private val context: Context,
    private val userPreferencesDataStore: UserPreferencesDataStore,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sudahSemakSesi = AtomicBoolean(false)

    val state: StateFlow<AppUpdateState>
        field = MutableStateFlow(
            AppUpdateState(versiSemasa = AppUpdateChecker.dapatkanVersiSemasa(context))
        )

    init {
        userPreferencesDataStore.tagKemaskiniDilihat
            .onEach { tag ->
                state.update { it.copy(tagDilihat = tag) }
            }
            .launchIn(scope)
    }

    fun bersihkanCachePadaPermulaan() {
        scope.launch {
            AppUpdateChecker.bersihkanCacheKemaskiniJikaPerlu(context)
        }
    }

    fun semakSekaliJikaPerlu() {
        if (!sudahSemakSesi.compareAndSet(false, true)) return
        laksanakanSemakan(isManual = false)
    }

    fun semakManual() {
        laksanakanSemakan(isManual = true)
    }

    private fun laksanakanSemakan(isManual: Boolean) {
        if (state.value.sedangSemak) return

        scope.launch {
            state.update { it.copy(sedangSemak = true, ralatSemakan = false) }
            when (val hasil = AppUpdateChecker.semakKemaskini(context)) {
                is HasilSemakanKemaskini.Tersedia -> {
                    state.update { semasa ->
                        val failKekal = semasa.failApkSiap?.takeIf {
                            it.exists() && semasa.kemaskiniTersedia?.tag == hasil.kemaskini.tag
                        }
                        semasa.copy(
                            kemaskiniTersedia = hasil.kemaskini,
                            sedangSemak = false,
                            ralatSemakan = false,
                            failApkSiap = failKekal,
                        )
                    }
                }

                HasilSemakanKemaskini.Terkini -> {
                    AppUpdateChecker.bersihkanSemuaCacheKemaskini(context)
                    state.update {
                        it.copy(
                            kemaskiniTersedia = null,
                            failApkSiap = null,
                            sedangSemak = false,
                            ralatSemakan = false,
                        )
                    }
                }

                HasilSemakanKemaskini.Ralat -> {
                    state.update {
                        it.copy(
                            sedangSemak = false,
                            ralatSemakan = isManual,
                        )
                    }
                }
            }
        }
    }

    fun tandakanKemaskiniDilihat() {
        val tag = state.value.kemaskiniTersedia?.tag ?: return
        if (tag == state.value.tagDilihat) return

        scope.launch {
            userPreferencesDataStore.simpanTagKemaskiniDilihat(tag)
        }
    }

    fun muatTurunDanPasang() {
        if (state.value.sedangMuatTurun) return
        val info = state.value.kemaskiniTersedia ?: return
        val failSediaAda = state.value.failApkSiap
        if (failSediaAda != null && failSediaAda.exists()) {
            scope.launch(Dispatchers.Main) {
                AppUpdateChecker.pasangApk(context, failSediaAda)
            }
            return
        }

        scope.launch {
            state.update {
                it.copy(
                    sedangMuatTurun = true,
                    kemajuanMuatTurun = null,
                    ralatMuatTurun = false,
                    failApkSiap = null,
                )
            }
            val fail = AppUpdateChecker.muatTurunApk(
                context = context,
                apkUrl = info.apkUrl,
                onProgress = { peratus ->
                    state.update { it.copy(kemajuanMuatTurun = peratus) }
                },
            )
            if (fail != null) {
                state.update {
                    it.copy(
                        sedangMuatTurun = false,
                        failApkSiap = fail,
                    )
                }
                withContext(Dispatchers.Main) {
                    AppUpdateChecker.pasangApk(context, fail)
                }
            } else {
                state.update {
                    it.copy(
                        sedangMuatTurun = false,
                        kemajuanMuatTurun = null,
                        ralatMuatTurun = true,
                    )
                }
            }
        }
    }
}
