package io.zaie.cufukaifai.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.zaie.cufukaifai.feature.auth.LoginScreen
import io.zaie.cufukaifai.feature.onboarding.OnboardingScreen
import io.zaie.cufukaifai.feature.welcome.WelcomeScreen

@Composable
fun CufukaifaiNavHost() {
    val backStack = rememberNavBackStack(Welcome)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        // Decorators penting — jangan skip
        // rememberSaveableStateHolderNavEntryDecorator → simpan state across recomposition
        // rememberViewModelStoreNavEntryDecorator → scope ViewModel kepada setiap entry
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
                        backStack.clear()
                        backStack.add(Dashboard)
                    },
                    onNavigateToUploadSlip = {
                        backStack.add(UploadSlip)
                    },
                )
            }

            entry<Login> {
                LoginScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onLoginSuccess = {
                        // TODO: gi dashboard
                        backStack.clear()
                        backStack.add(Dashboard)
                    }
                )
            }

            entry<UploadSlip> {
                // UploadSlipScreen() — buat kemudian
            }

            entry<Dashboard> {
                // DashboardScreen() — buat kemudian
            }
        },
    )
}