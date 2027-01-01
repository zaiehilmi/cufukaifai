package com.zaie.cufukaifai.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.zaie.cufukaifai.feature.acara.AcaraScreen
import com.zaie.cufukaifai.feature.acara.butiran.ButiranAcaraScreen
import com.zaie.cufukaifai.feature.acara.tambah.TambahAcaraScreen
import com.zaie.cufukaifai.feature.auth.LoginScreen
import com.zaie.cufukaifai.feature.cukai.AnggaranCukaiScreen
import com.zaie.cufukaifai.feature.pelepasan.butiran.ButiranPelepasanScreen
import com.zaie.cufukaifai.feature.pelepasan.butiranRebat.ButiranRebatScreen
import com.zaie.cufukaifai.feature.pelepasan.tambahResit.TambahResitScreen
import com.zaie.cufukaifai.feature.profil.KemaskiniProfilScreen
import com.zaie.cufukaifai.feature.profil.butiranResit.ButiranResitScreen
import com.zaie.cufukaifai.feature.profil.preview.DokumenPreviewScreen
import com.zaie.cufukaifai.feature.profil.senaraiPekerjaan.SenaraiPekerjaanScreen
import com.zaie.cufukaifai.feature.profil.senaraiResit.SenaraiResitScreen
import com.zaie.cufukaifai.feature.profil.slipGaji.SenaraiSlipScreen
import com.zaie.cufukaifai.feature.profil.slipGaji.butiranSlip.ButiranSlipScreen
import com.zaie.cufukaifai.feature.profil.slipGaji.tambah.TambahSlipGajiPreviewScreen
import com.zaie.cufukaifai.feature.profil.slipGaji.tambah.TambahSlipGajiScreen
import com.zaie.cufukaifai.feature.profil.slipGaji.tambah.TambahSlipGajiViewModel
import com.zaie.cufukaifai.feature.profil.tambahPekerjaan.TambahPekerjaanScreen
import com.zaie.cufukaifai.feature.startup.SplashScreen
import com.zaie.cufukaifai.feature.suaikenal.SuaiKenalScreen
import com.zaie.cufukaifai.feature.tetapan.TetapanScreen
import com.zaie.cufukaifai.feature.tetapan.admin.AdminScreen
import com.zaie.cufukaifai.feature.tetapan.admin.UrusKategoriScreen
import com.zaie.cufukaifai.feature.tetapan.admin.UrusTahunScreen
import com.zaie.cufukaifai.feature.tetapan.eksport.EksportScreen
import com.zaie.cufukaifai.feature.tetapan.tema.TetapanTemaScreen
import com.zaie.cufukaifai.feature.tetapan.tentang.TentangAplikasiScreen
import com.zaie.cufukaifai.feature.tetapan.tetapanSupabase.TetapanSupabaseScreen
import com.zaie.cufukaifai.feature.welcome.WelcomeScreen
import org.koin.androidx.compose.koinViewModel

@Composable
fun CufukaifaiNavHost() {
    val backStack = rememberNavBackStack(Splash)

    // predictive back gesture experience
    val easingSpec = CubicBezierEasing(0.22f, 0.25f, 0.0f, 1.0f)
    val slideSpec = tween<IntOffset>(durationMillis = 380, easing = easingSpec)
    val fadeSpec = tween<Float>(durationMillis = 380, easing = easingSpec)
    val predictiveSlideSpec = tween<IntOffset>(durationMillis = 180, easing = LinearEasing)
    val predictiveFadeSpec = tween<Float>(durationMillis = 180, easing = LinearEasing)

    val tambahSlipGajiVm: TambahSlipGajiViewModel = koinViewModel()

    NavDisplay(
        backStack = backStack,
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        transitionSpec = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = slideSpec,
            ) togetherWith (slideOutHorizontally(
                targetOffsetX = { -it / 3 },
                animationSpec = slideSpec,
            ) + fadeOut(
                targetAlpha = 0.6f,
                animationSpec = fadeSpec,
            ))
        },
        popTransitionSpec = {
            (slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = slideSpec,
            ) + fadeIn(
                initialAlpha = 0.6f,
                animationSpec = fadeSpec,
            )) togetherWith slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = slideSpec,
            )
        },
        predictivePopTransitionSpec = { _ ->
            (slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = predictiveSlideSpec,
            ) + fadeIn(
                initialAlpha = 0.6f,
                animationSpec = predictiveFadeSpec,
            )) togetherWith slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = predictiveSlideSpec,
            )
        },
        entryProvider = entryProvider {
            entry<Splash> {
                SplashScreen(
                    onNavigateToWelcome = {
                        backStack.clear()
                        backStack.add(Welcome)
                    },
                    onNavigateToDashboard = {
                        backStack.clear()
                        backStack.add(BottomNavigationBar)
                    },
                )
            }

            entry<Welcome> {
                WelcomeScreen(
                    onGetStarted = { backStack.add(SuaiKenal) },
                    onLogin = { backStack.add(Login(fromOnboarding = false)) },
                )
            }

            entry<SuaiKenal> {
                SuaiKenalScreen(
                    onOnboardingComplete = {
                        backStack.add(Login(fromOnboarding = true))
                    },
                    onNavigateToUploadSlip = {
                        backStack.add(MuatnaikSlip(fromOnboarding = true))
                    },
                )
            }

            entry<MuatnaikSlip> { key ->
                TambahSlipGajiScreen(
                    fromOnboarding = key.fromOnboarding,
                    slipId = key.slipId,
                    tahunId = key.tahunId,
                    onBack = { backStack.removeLastOrNull() },
                    onNavigateToPreview = {
                        backStack.add(
                            MuatnaikSlipPreview(
                                fromOnboarding = key.fromOnboarding,
                                isEdit = key.slipId != null
                            )
                        )
                    },
                    viewModel = tambahSlipGajiVm
                )
            }

            entry<MuatnaikSlipPreview> { key ->
                TambahSlipGajiPreviewScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onSaveSuccess = {
                        if (key.fromOnboarding) {
                            backStack.clear()
                            backStack.add(Login(fromOnboarding = true))
                        } else {
                            backStack.removeLastOrNull() // buang Preview
                            backStack.removeLastOrNull() // buang Form
                        }
                    },
                    viewModel = tambahSlipGajiVm,
                )
            }

            entry<Login> {
                LoginScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onLoginSuccess = {
                        backStack.clear()
                        backStack.add(BottomNavigationBar)
                    },
                )
            }

            entry<BottomNavigationBar> {
                BottomNavHost(
                    onNavigate = { key ->
                        backStack.add(key)
                    }
                )
            }

            entry<ButiranPelepasan> { key ->
                ButiranPelepasanScreen(
                    kategoriId = key.kategoriId,
                    onBack = { backStack.removeLastOrNull() },
                    onNavigateToButiranResit = { resitId -> backStack.add(ButiranResit(resitId)) },
                )
            }

            entry<ButiranRebat> { key ->
                ButiranRebatScreen(
                    rebatId = key.rebatId,
                    onBack = { backStack.removeLastOrNull() },
                    onNavigateToButiranResit = { resitId -> backStack.add(ButiranResit(resitId)) },
                )
            }

            entry<TambahResit> { key ->
                TambahResitScreen(
                    kategoriId = key.kategoriId,
                    resitId = key.resitId,
                    isRebat = key.isRebat,
                    onBack = { backStack.removeLastOrNull() },
                    onNavigateToTambahKategori = {
                        backStack.add(UrusKategori())
                    }
                )
            }

            entry<KemaskiniProfil> {
                KemaskiniProfilScreen(
                    onBack = { backStack.removeLastOrNull() },
                )
            }

            entry<SenaraiSlip> {
                SenaraiSlipScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onTambahSlip = { tahunId ->
                        backStack.add(MuatnaikSlip(fromOnboarding = false, tahunId = tahunId))
                    },
                    onNavigateToButiran = { id ->
                        backStack.add(ButiranSlip(id))
                    }
                )
            }

            entry<ButiranSlip> { key ->
                ButiranSlipScreen(
                    slipId = key.slipId,
                    onBack = { backStack.removeLastOrNull() },
                    onEdit = { id ->
                        backStack.add(MuatnaikSlip(fromOnboarding = false, slipId = id))
                    },
                    onPreview = { url, title ->
                        backStack.add(DokumenPreview(url, title))
                    }
                )
            }

            entry<SenaraiResit> {
                SenaraiResitScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onNavigateToButiran = { id ->
                        backStack.add(ButiranResit(id))
                    }
                )
            }

            entry<SenaraiPekerjaan> {
                SenaraiPekerjaanScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onButiranPekerjaan = { tahunId, id ->
                        backStack.add(TambahPekerjaan(tahunId = tahunId, pekerjaanId = id))
                    }
                )
            }

            entry<TambahPekerjaan> { key ->
                TambahPekerjaanScreen(
                    tahunId = key.tahunId,
                    pekerjaanId = key.pekerjaanId,
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<ButiranResit> { key ->
                ButiranResitScreen(
                    resitId = key.resitId,
                    onBack = { backStack.removeLastOrNull() },
                    onEdit = { id ->
                        backStack.add(TambahResit(resitId = id))
                    },
                    onPreview = { url, title ->
                        backStack.add(DokumenPreview(url, title))
                    }
                )
            }

            entry<SenaraiAcara> {
                AcaraScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onNavigateToButiran = { id -> backStack.add(ButiranAcara(id)) },
                    onNavigateToButiranResit = { id -> backStack.add(ButiranResit(id)) },
                    onEditAcara = { id -> backStack.add(TambahAcara(id)) }
                )
            }

            entry<ButiranAcara> { key ->
                ButiranAcaraScreen(
                    notifikasiId = key.notifikasiId,
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<TambahAcara> { key ->
                TambahAcaraScreen(
                    notifikasiId = key.notifikasiId,
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<DokumenPreview> { key ->
                DokumenPreviewScreen(
                    url = key.url,
                    title = key.title,
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<Tetapan> {
                TetapanScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onNavigateToSupabase = { backStack.add(SupabaseSetting) },
                    onNavigateToEksport = { backStack.add(EksportRekod) },
                    onNavigateToAdmin = { backStack.add(Admin) },
                    onNavigateToTema = { backStack.add(TetapanTema) },
                    onNavigateToTentang = { backStack.add(TentangAplikasi) },
                )
            }

            entry<TetapanTema> {
                TetapanTemaScreen(
                    onBack = {
                        if (backStack.lastOrNull() is TetapanTema) {
                            backStack.removeLastOrNull()
                        }
                    },
                )
            }

            entry<TentangAplikasi> {
                TentangAplikasiScreen(
                    onBack = { backStack.removeLastOrNull() },
                )
            }

            entry<SupabaseSetting> {
                TetapanSupabaseScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onDisconnect = {
                        backStack.clear()
                        backStack.add(Welcome)
                    },
                )
            }

            entry<EksportRekod> {
                EksportScreen(
                    onBack = { backStack.removeLastOrNull() },
                )
            }

            entry<Admin> {
                AdminScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onNavigateToUrusTahun = { backStack.add(UrusTahun) },
                    onNavigateToUrusKategori = { backStack.add(UrusKategori()) },
                )
            }

            entry<UrusTahun> {
                UrusTahunScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onNavigateToUrusKategori = { tahunId ->
                        if (backStack.size >= 2 && backStack[backStack.size - 2] is UrusKategori) {
                            backStack.removeLastOrNull()
                            backStack.removeLastOrNull()
                        }
                        backStack.add(UrusKategori(tahunId = tahunId))
                    },
                )
            }

            entry<UrusKategori> { key ->
                UrusKategoriScreen(
                    initialTahunId = key.tahunId,
                    onBack = { backStack.removeLastOrNull() },
                    onUrusTahun = { backStack.add(UrusTahun) },
                )
            }

            entry<AnggaranCukai> { key ->
                AnggaranCukaiScreen(
                    tahunId = key.tahunId,
                    tahun = key.tahun,
                    onBack = { backStack.removeLastOrNull() },
                    onNavigateToKemaskiniProfil = {
                        backStack.add(KemaskiniProfil)
                    },
                    onNavigateToMuatNaikSlip = {
                        backStack.add(MuatnaikSlip(fromOnboarding = false, tahunId = key.tahunId))
                    },
                    onNavigateToButiranPelepasan = { kategoriId ->
                        backStack.add(ButiranPelepasan(kategoriId))
                    },
                )
            }
        }
    )
}
