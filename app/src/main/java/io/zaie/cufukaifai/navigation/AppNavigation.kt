package io.zaie.cufukaifai.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.zaie.cufukaifai.feature.auth.LoginScreen
import io.zaie.cufukaifai.feature.dashboard.DashboardScreen
import io.zaie.cufukaifai.feature.muatnaikSlip.MuatnaikSlipPreviewScreen
import io.zaie.cufukaifai.feature.muatnaikSlip.MuatnaikSlipScreen
import io.zaie.cufukaifai.feature.muatnaikSlip.MuatnaikSlipViewModel
import io.zaie.cufukaifai.feature.pelepasan.PelepasanScreen
import io.zaie.cufukaifai.feature.pelepasan.butiran.ButiranPelepasanScreen
import io.zaie.cufukaifai.feature.pelepasan.tambahResit.TambahResitScreen
import io.zaie.cufukaifai.feature.profil.KemaskiniProfilScreen
import io.zaie.cufukaifai.feature.profil.ProfilScreen
import io.zaie.cufukaifai.feature.profil.SenaraiSlipScreen
import io.zaie.cufukaifai.feature.startup.SplashScreen
import io.zaie.cufukaifai.feature.suaikenal.SuaiKenalScreen
import io.zaie.cufukaifai.feature.tetapan.EksportScreen
import io.zaie.cufukaifai.feature.tetapan.TetapanScreen
import io.zaie.cufukaifai.feature.tetapan.TetapanSupabaseScreen
import io.zaie.cufukaifai.feature.tetapan.admin.AdminScreen
import io.zaie.cufukaifai.feature.tetapan.admin.UrusKategoriScreen
import io.zaie.cufukaifai.feature.tetapan.admin.UrusTahunScreen
import io.zaie.cufukaifai.feature.welcome.WelcomeScreen

@Composable
fun CufukaifaiNavHost() {
    val backStack = rememberNavBackStack(Splash)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {

            entry<Splash> {
                SplashScreen(
                    onNavigateToWelcome = {
                        backStack.clear()
                        backStack.add(Welcome)
                    },
                    onNavigateToDashboard = {
                        backStack.clear()
                        backStack.add(Dashboard)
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
                // ViewModel dikongsi antara UploadSlip dan SlipPreview
                // supaya data tak hilang masa navigate ke preview
                val uploadVm: MuatnaikSlipViewModel = viewModel()
                MuatnaikSlipScreen(
                    fromOnboarding = key.fromOnboarding,
                    onBack = { backStack.removeLastOrNull() },
                    onNavigateToPreview = {
                        backStack.add(MuatnaikSlipPreview(fromOnboarding = key.fromOnboarding))
                    },
                    viewModel = uploadVm,
                )
            }

            entry<MuatnaikSlipPreview> { key ->
                // Ambil ViewModel yang sama dari parent entry UploadSlip
                val uploadVm: MuatnaikSlipViewModel = viewModel()
                MuatnaikSlipPreviewScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onSaveSuccess = {
                        if (key.fromOnboarding) {
                            // Clear sampai Onboarding, terus ke Login
                            backStack.clear()
                            backStack.add(Login(fromOnboarding = true))
                        } else {
                            // Dari Profile — pop balik ke Profile
                            backStack.removeLastOrNull() // pop SlipPreview
                            backStack.removeLastOrNull() // pop UploadSlip
                        }
                    },
                    viewModel = uploadVm,
                )
            }

            entry<Login> {
                LoginScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onLoginSuccess = {
                        backStack.clear()
                        backStack.add(Dashboard)
                    },
                )
            }

            entry<Dashboard> {
                DashboardScreen(
                    onNavigateToProfil = { backStack.add(Profil) },
                    onNavigateToPelepasan = { backStack.add(Pelepasan) },
                    onTapKategori = { kategoriId -> backStack.add(ButiranPelepasan(kategoriId)) },
                )
            }

            entry<Pelepasan> {
                PelepasanScreen(
                    onTapKategori = { kategoriId -> backStack.add(ButiranPelepasan(kategoriId)) },
                )
            }

            entry<ButiranPelepasan> { key ->
                ButiranPelepasanScreen(
                    kategoriId = key.kategoriId,
                    onBack = { backStack.removeLastOrNull() },
                    onTambahResit = { kategoriId -> backStack.add(TambahResit(kategoriId)) },
                )
            }

            entry<TambahResit> { key ->
                TambahResitScreen(
                    kategoriId = key.kategoriId,
                    onBack = { backStack.removeLastOrNull() },
                )
            }

            entry<Profil> {
                ProfilScreen(
                    onNavigateToEditProfil = { backStack.add(KemaskiniProfil) },
                    onNavigateToSenaraiSlip = { backStack.add(SenaraiSlip) },
                    onNavigateToTetapan = { backStack.add(Tetapan) },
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
                    onTambahSlip = {
                        backStack.add(MuatnaikSlip(fromOnboarding = false))
                    },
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
                )
            }
        },
    )
}