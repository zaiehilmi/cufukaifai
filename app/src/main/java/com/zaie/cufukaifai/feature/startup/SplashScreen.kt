package com.zaie.cufukaifai.feature.startup

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.airbnb.lottie.compose.rememberLottieDynamicProperties
import com.airbnb.lottie.compose.rememberLottieDynamicProperty
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.model.enum.ModTema
import com.zaie.cufukaifai.core.model.enum.SumberWarnaTema
import com.zaie.cufukaifai.ui.theme.CufBackground
import com.zaie.cufukaifai.ui.theme.CufDarkBackground
import com.zaie.cufukaifai.ui.theme.CufDarkOnPrimary
import com.zaie.cufukaifai.ui.theme.CufDarkPrimary
import com.zaie.cufukaifai.ui.theme.CufDarkPrimaryContainer
import com.zaie.cufukaifai.ui.theme.CufOnPrimaryContainer
import com.zaie.cufukaifai.ui.theme.CufPrimary
import com.zaie.cufukaifai.ui.theme.CufPrimaryContainer
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SplashScreen(
    onNavigateToWelcome: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    viewModel: SplashViewModel = koinViewModel(),
) {
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    var minMasaSelesai by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(1200.milliseconds)
        minMasaSelesai = true
    }

    LaunchedEffect(destination, minMasaSelesai) {
        if (!minMasaSelesai) return@LaunchedEffect
        when (destination) {
            StartupDestination.Loading -> Unit
            StartupDestination.Welcome -> onNavigateToWelcome()
            StartupDestination.Dashboard -> onNavigateToDashboard()
        }
    }

    SplashContent()
}

@Composable
internal fun SplashContent(
    modifier: Modifier = Modifier,
) {
    val isInspectionMode = LocalInspectionMode.current
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f

    var warnaTemaAktif by remember { mutableStateOf(isInspectionMode) }
    LaunchedEffect(Unit) {
        warnaTemaAktif = true
    }

    val specWarna = tween<Color>(durationMillis = 350)
    val latarSasaran = if (warnaTemaAktif) colorScheme.background else if (isDark) CufDarkBackground else CufBackground
    val badanSasaran = if (warnaTemaAktif) colorScheme.primary else if (isDark) CufDarkPrimary else CufPrimary
    val aksenSasaran = if (warnaTemaAktif) colorScheme.primaryContainer else if (isDark) CufDarkPrimaryContainer else CufPrimaryContainer
    val mataSasaran = if (isDark) Color.White else if (warnaTemaAktif) colorScheme.primaryContainer else CufPrimaryContainer
    val gelapSasaran = if (warnaTemaAktif) {
        if (isDark) colorScheme.onPrimary else colorScheme.onPrimaryContainer
    } else {
        if (isDark) CufDarkOnPrimary else CufOnPrimaryContainer
    }

    val warnaLatar by animateColorAsState(latarSasaran, specWarna, label = "splashBg")
    val warnaBadan by animateColorAsState(badanSasaran, specWarna, label = "splashBody")
    val warnaAksen by animateColorAsState(aksenSasaran, specWarna, label = "splashAccent")
    val warnaMata by animateColorAsState(mataSasaran, specWarna, label = "splashEye")
    val warnaGelap by animateColorAsState(gelapSasaran, specWarna, label = "splashDark")

    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.lottie_splash_owl)
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = !isInspectionMode,
        iterations = LottieConstants.IterateForever,
    )

    val dynamicProperties = rememberLottieDynamicProperties(
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaBadan.toArgb(),
            keyPath = arrayOf("OwlBody", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaAksen.toArgb(),
            keyPath = arrayOf("OwlWings", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaAksen.toArgb(),
            keyPath = arrayOf("ChestGem", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaMata.toArgb(),
            keyPath = arrayOf("EyeLeft", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaMata.toArgb(),
            keyPath = arrayOf("EyeRight", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaGelap.toArgb(),
            keyPath = arrayOf("PupilLeft", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaGelap.toArgb(),
            keyPath = arrayOf("PupilRight", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaGelap.toArgb(),
            keyPath = arrayOf("Beak", "**"),
        ),
    )

    Surface(
        modifier = modifier.fillMaxSize(),
        color = warnaLatar,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            LottieAnimation(
                composition = composition,
                progress = { if (isInspectionMode) 0f else progress },
                dynamicProperties = dynamicProperties,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(160.dp),
            )
        }
    }
}

@Preview(name = "Splash - Light (Jenama)", showBackground = true)
@Composable
private fun SplashLightPreview() {
    CufukaifaiTheme(
        modTema = ModTema.CERAH,
        sumberWarna = SumberWarnaTema.JENAMA,
    ) {
        SplashContent()
    }
}

@Preview(name = "Splash - Dark (Jenama)", showBackground = true)
@Composable
private fun SplashDarkPreview() {
    CufukaifaiTheme(
        modTema = ModTema.GELAP,
        sumberWarna = SumberWarnaTema.JENAMA,
    ) {
        SplashContent()
    }
}
