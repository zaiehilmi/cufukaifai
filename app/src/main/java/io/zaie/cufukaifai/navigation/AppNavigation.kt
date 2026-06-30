package io.zaie.cufukaifai.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.zaie.cufukaifai.feature.acara.AcaraScreen
import io.zaie.cufukaifai.feature.acara.butiran.ButiranAcaraScreen
import io.zaie.cufukaifai.feature.acara.tambah.TambahAcaraScreen
import io.zaie.cufukaifai.feature.auth.LoginScreen
import io.zaie.cufukaifai.feature.pelepasan.butiran.ButiranPelepasanScreen
import io.zaie.cufukaifai.feature.pelepasan.butiranRebat.ButiranRebatScreen
import io.zaie.cufukaifai.feature.pelepasan.tambahResit.TambahResitScreen
import io.zaie.cufukaifai.feature.profil.KemaskiniProfilScreen
import io.zaie.cufukaifai.feature.profil.butiranResit.ButiranResitScreen
import io.zaie.cufukaifai.feature.profil.preview.DokumenPreviewScreen
import io.zaie.cufukaifai.feature.profil.senaraiPekerjaan.SenaraiPekerjaanScreen
import io.zaie.cufukaifai.feature.profil.senaraiResit.SenaraiResitScreen
import io.zaie.cufukaifai.feature.profil.slipGaji.SenaraiSlipScreen
import io.zaie.cufukaifai.feature.profil.slipGaji.butiranSlip.ButiranSlipScreen
import io.zaie.cufukaifai.feature.profil.slipGaji.tambah.TambahSlipGajiPreviewScreen
import io.zaie.cufukaifai.feature.profil.slipGaji.tambah.TambahSlipGajiScreen
import io.zaie.cufukaifai.feature.profil.slipGaji.tambah.TambahSlipGajiViewModel
import io.zaie.cufukaifai.feature.profil.tambahPekerjaan.TambahPekerjaanScreen
import io.zaie.cufukaifai.feature.startup.SplashScreen
import io.zaie.cufukaifai.feature.suaikenal.SuaiKenalScreen
import io.zaie.cufukaifai.feature.tetapan.TetapanScreen
import io.zaie.cufukaifai.feature.tetapan.admin.AdminScreen
import io.zaie.cufukaifai.feature.tetapan.admin.UrusKategoriScreen
import io.zaie.cufukaifai.feature.tetapan.admin.UrusTahunScreen
import io.zaie.cufukaifai.feature.tetapan.eksport.EksportScreen
import io.zaie.cufukaifai.feature.tetapan.tetapanSupabase.TetapanSupabaseScreen
import io.zaie.cufukaifai.feature.welcome.WelcomeScreen
import org.koin.androidx.compose.koinViewModel

@Composable
fun CufukaifaiNavHost() {
    val backStack = rememberNavBackStack(Splash)
    val motionScheme = MaterialTheme.motionScheme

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
                animationSpec = motionScheme.defaultSpatialSpec()
            ) togetherWith slideOutHorizontally(
                targetOffsetX = { -it / 3 },
                animationSpec = motionScheme.defaultSpatialSpec()
            ) + fadeOut(animationSpec = motionScheme.defaultEffectsSpec())
        },
        popTransitionSpec = {
            (slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = motionScheme.defaultSpatialSpec()
            ) + fadeIn(animationSpec = motionScheme.defaultEffectsSpec())
                    ) togetherWith slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = motionScheme.defaultSpatialSpec()
            )
        },
        predictivePopTransitionSpec = { _ ->
            (slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = motionScheme.defaultSpatialSpec()
            ) + fadeIn(animationSpec = motionScheme.defaultEffectsSpec())
                    ) togetherWith slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = motionScheme.defaultSpatialSpec()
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
                        backStack.add(UrusKategori)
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
                    onNavigateToUrusKategori = { backStack.add(UrusKategori) },
                )
            }

            entry<UrusTahun> {
                UrusTahunScreen(
                    onBack = { backStack.removeLastOrNull() },
                )
            }

            entry<UrusKategori> {
                UrusKategoriScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onUrusTahun = { backStack.add(UrusTahun) },
                )
            }
        }
    )
}
