package com.zaie.cufukaifai.feature.welcome


import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.feature.welcome.components.WelcomeActionButtons
import com.zaie.cufukaifai.feature.welcome.components.WelcomeHero
import com.zaie.cufukaifai.ui.theme.bottomFade

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onLogin: () -> Unit,
) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .bottomFade(),
        bottomBar = {
            WelcomeActionButtons(
                onGetStarted = onGetStarted,
                onLogin = onLogin
            )
        }
    ) { innerPadding ->
        WelcomeHero(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 28.dp)
        )
    }
}
