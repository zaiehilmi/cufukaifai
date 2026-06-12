package io.zaie.cufukaifai.feature.welcome


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.feature.welcome.components.WelcomeActionButtons
import io.zaie.cufukaifai.feature.welcome.components.WelcomeHero

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onLogin: () -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            WelcomeActionButtons(
                onGetStarted = onGetStarted,
                onLogin = onLogin
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 28.dp),
        ) {
            WelcomeHero(modifier = Modifier.weight(1f))
        }
    }
}
