package com.zaie.cufukaifai.feature.welcome.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.airbnb.lottie.compose.rememberLottieDynamicProperties
import com.airbnb.lottie.compose.rememberLottieDynamicProperty
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.R.string.*
import com.zaie.cufukaifai.core.model.enum.ModTema
import com.zaie.cufukaifai.core.model.enum.SumberWarnaTema
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme

@Composable
fun WelcomeHero(
    modifier: Modifier = Modifier,
) {
    val isInspectionMode = LocalInspectionMode.current
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f

    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.lottie_welcome_owl)
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = !isInspectionMode,
        iterations = LottieConstants.IterateForever,
    )

    val warnaBadan = colorScheme.primary.toArgb()
    val warnaAksen = colorScheme.primaryContainer.toArgb()
    val warnaMata = (if (isDark) Color.White else colorScheme.primaryContainer).toArgb()
    val warnaGelap = (if (isDark) colorScheme.onPrimary else colorScheme.onPrimaryContainer).toArgb()

    val dynamicProperties = rememberLottieDynamicProperties(
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaBadan,
            keyPath = arrayOf("Halo", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaBadan,
            keyPath = arrayOf("OwlBody", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaAksen,
            keyPath = arrayOf("WingLeft", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaAksen,
            keyPath = arrayOf("WingRight", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaAksen,
            keyPath = arrayOf("ChestGem", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaMata,
            keyPath = arrayOf("EyeLeft", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaMata,
            keyPath = arrayOf("EyeRight", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaGelap,
            keyPath = arrayOf("PupilLeft", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaGelap,
            keyPath = arrayOf("PupilRight", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaGelap,
            keyPath = arrayOf("Beak", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaBadan,
            keyPath = arrayOf("SparkLeft", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = warnaBadan,
            keyPath = arrayOf("SparkRight", "**"),
        ),
    )

    Column(
        modifier = modifier
            .padding(top = 48.dp),
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(color = colorScheme.primary)
                ) {
                    append(welcome_hero_title_1())
                }
                append(welcome_hero_title_2())
            },
            style = MaterialTheme.typography.displaySmall,
            color = colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = welcome_hero_desc_1(),
            style = MaterialTheme.typography.titleLarge,
            color = colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = welcome_hero_desc_2(),
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            LottieAnimation(
                composition = composition,
                progress = { if (isInspectionMode) 0.20f else progress },
                dynamicProperties = dynamicProperties,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(180.dp),
            )
        }
    }
}

@Preview(name = "Welcome Hero - Light", showBackground = true, heightDp = 640)
@Composable
private fun WelcomeHeroLightPreview() {
    CufukaifaiTheme(
        modTema = ModTema.CERAH,
        sumberWarna = SumberWarnaTema.JENAMA,
    ) {
        Surface {
            WelcomeHero(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp),
            )
        }
    }
}

@Preview(name = "Welcome Hero - Dark", showBackground = true, heightDp = 640)
@Composable
private fun WelcomeHeroDarkPreview() {
    CufukaifaiTheme(
        modTema = ModTema.GELAP,
        sumberWarna = SumberWarnaTema.JENAMA,
    ) {
        Surface {
            WelcomeHero(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp),
            )
        }
    }
}
