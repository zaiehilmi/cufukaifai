package com.zaie.cufukaifai.feature.dashboard.components

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieClipSpec
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.airbnb.lottie.compose.rememberLottieDynamicProperties
import com.airbnb.lottie.compose.rememberLottieDynamicProperty
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.util.formatPeratus
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
@Composable
fun KesimpulanPelepasanCard(
    modifier: Modifier = Modifier,
    jumlahDiguna: Double,
    hadMaksimum: Double,
    jumlahRebat: Double = 0.0,
) {
    val motionScheme = MaterialTheme.motionScheme
    val peratusan = if (hadMaksimum > 0)
        (jumlahDiguna / hadMaksimum).toFloat().coerceIn(0f, 1f)
    else 0f

    val peratusanRebat = if (hadMaksimum > 0)
        (jumlahRebat / hadMaksimum).toFloat()
    else 0f

    val isHighUsage = peratusan >= 0.8f

    val animatedProgress by animateFloatAsState(
        targetValue = peratusan,
        animationSpec = motionScheme.slowSpatialSpec(),
        label = "progressExpressive",
    )

    val containerColor = if (isHighUsage) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }

    val contentColor = if (isHighUsage) {
        MaterialTheme.colorScheme.onTertiaryContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    val accentColor = if (isHighUsage) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.primary
    }

    val totalDeduction = jumlahDiguna + jumlahRebat
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val isInspectionMode = LocalInspectionMode.current

    var masukSelesai by remember { mutableStateOf(false) }
    val peekComposition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.lottie_dashboard_peek_owl)
    )
    val clipSpec = remember(masukSelesai) {
        if (masukSelesai) {
            LottieClipSpec.Frame(min = 65, max = 284)
        } else {
            LottieClipSpec.Frame(min = 0, max = 65)
        }
    }
    val peekState = animateLottieCompositionAsState(
        composition = peekComposition,
        isPlaying = !isInspectionMode,
        clipSpec = clipSpec,
        iterations = if (masukSelesai) LottieConstants.IterateForever else 1,
    )
    LaunchedEffect(masukSelesai, peekState.isAtEnd) {
        if (!masukSelesai && peekState.isAtEnd) {
            masukSelesai = true
        }
    }

    val owlDepthColor = lerp(accentColor, Color.Black, 0.28f).toArgb()
    val owlSocketColor = lerp(accentColor, Color.Black, 0.34f).toArgb()
    val owlDarkColor = (if (isDark) MaterialTheme.colorScheme.onPrimary else contentColor).toArgb()
    val owlDynamicProperties = rememberLottieDynamicProperties(
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = accentColor.toArgb(),
            keyPath = arrayOf("OwlBody", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = owlDepthColor,
            keyPath = arrayOf("OwlDepth", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = owlSocketColor,
            keyPath = arrayOf("EyeSocketLeft", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = owlSocketColor,
            keyPath = arrayOf("EyeSocketRight", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = Color.White.toArgb(),
            keyPath = arrayOf("EyeLeft", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = Color.White.toArgb(),
            keyPath = arrayOf("EyeRight", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = owlDarkColor,
            keyPath = arrayOf("PupilLeft", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = owlDarkColor,
            keyPath = arrayOf("PupilRight", "**"),
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = owlDarkColor,
            keyPath = arrayOf("Beak", "**"),
        ),
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = motionScheme.defaultSpatialSpec()),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            LottieAnimation(
                composition = peekComposition,
                progress = { if (isInspectionMode) 1f else peekState.progress },
                dynamicProperties = owlDynamicProperties,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(88.dp),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            ) {
                Text(
                    text = if (jumlahRebat > 0) {
                        R.string.dashboard_jumlah_pelepasan_rebat()
                    } else {
                        R.string.dashboard_jumlah_pelepasan()
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor.copy(alpha = 0.78f),
                    modifier = Modifier.padding(end = 68.dp),
                )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = totalDeduction.formatRM(),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = contentColor,
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = R.string.dashboard_had_pelepasan(hadMaksimum.formatRM()),
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor.copy(alpha = 0.75f),
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Progress Bar dengan Rebat di hujung (Gaya Stacked)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
            ) {
                // Track (Background)
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = contentColor.copy(alpha = 0.22f)
                ) {}

                // Used Relief (Segment 1)
                LinearWavyProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxSize(),
                    color = accentColor,
                    trackColor = Color.Transparent,
                )

                // Tax Rebat (Segment 2) - Anchored to the far end
                if (peratusanRebat > 0) {
                    val rebatWidth = peratusanRebat.coerceIn(0.01f, 1f)

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Surface(
                            modifier = Modifier
                                .widthIn(min = 6.dp)
                                .fillMaxWidth(rebatWidth)
                                .fillMaxHeight(),
                            color = MaterialTheme.colorScheme.secondary
                        ) {}
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val bakiPelepasan = (hadMaksimum - jumlahDiguna).coerceAtLeast(0.0)
                Text(
                    text = R.string.dashboard_baki_pelepasan(bakiPelepasan.formatRM()),
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor.copy(alpha = 0.75f),
                    modifier = Modifier.weight(1f),
                )

                val totalPercent = peratusan + peratusanRebat
                Text(
                    text = totalPercent.formatPeratus(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            if (jumlahRebat > 0) {
                Spacer(modifier = Modifier.height(14.dp))
                RebatRingkasanStrip(jumlahRebat = jumlahRebat)
            }
        }
        }
    }
}

@Composable
private fun RebatRingkasanStrip(
    jumlahRebat: Double,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary),
            )

            Text(
                text = R.string.dashboard_rebat_cukai(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )

            Text(
                text = "+ ${jumlahRebat.formatRM()}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Small Screen", showBackground = true, widthDp = 320)
@Composable
private fun KesimpulanPelepasanCardPreview() {
    CufukaifaiTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                KesimpulanPelepasanCard(
                    jumlahDiguna = 12500.0,
                    hadMaksimum = 25000.0,
                )
                KesimpulanPelepasanCard(
                    jumlahDiguna = 21000.0,
                    hadMaksimum = 25000.0,
                    jumlahRebat = 400.0,
                )
            }
        }
    }
}
