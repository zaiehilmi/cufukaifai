package com.zaie.cufukaifai.feature.dashboard.components

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
