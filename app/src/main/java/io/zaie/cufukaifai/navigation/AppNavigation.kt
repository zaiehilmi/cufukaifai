package io.zaie.cufukaifai.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.zaie.cufukaifai.feature.auth.LoginScreen
import io.zaie.cufukaifai.feature.dashboard.DashboardScreen
import io.zaie.cufukaifai.feature.onboarding.OnboardingScreen
import io.zaie.cufukaifai.feature.welcome.WelcomeScreen

@Composable
fun CufukaifaiNavHost() {
    val backStack = rememberNavBackStack(Welcome)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {

            entry<Welcome> {
                WelcomeScreen(
                    onGetStarted = { backStack.add(Onboarding) },
                    onLogin = { backStack.add(Login(fromOnboarding = false)) },
                )
            }

            entry<Onboarding> {
                OnboardingScreen(
                    onOnboardingComplete = {
                        backStack.add(Login(fromOnboarding = true))
                    },
                    onNavigateToUploadSlip = {
                        backStack.add(UploadSlip)
                    },
                )
            }

            entry<UploadSlip> {
                // UploadSlipScreen() — buat kemudian
            }

            entry<Login> {
                LoginScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onLoginSuccess = {
                        // Bersihkan semua history — user tak boleh back ke welcome/onboarding
                        backStack.clear()
                        backStack.add(Dashboard)
                    },
                )
            }

            entry<Dashboard> {
                DashboardScreen()
            }
        },
    )
}