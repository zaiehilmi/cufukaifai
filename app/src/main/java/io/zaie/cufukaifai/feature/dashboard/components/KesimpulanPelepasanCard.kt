package io.zaie.cufukaifai.feature.dashboard.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.core.util.formatPeratus
import io.zaie.cufukaifai.core.util.formatRM

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KesimpulanPelepasanCard(
    modifier: Modifier = Modifier,
    jumlahDiguna: Double,
    hadMaksimum: Double,
    jumlahPengecualian: Double = 0.0,
) {
    val peratusan = if (hadMaksimum > 0)
        (jumlahDiguna / hadMaksimum).toFloat().coerceIn(0f, 1f)
    else 0f

    val peratusanPengecualian = if (hadMaksimum > 0)
        (jumlahPengecualian / hadMaksimum).toFloat()
    else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = peratusan,
        animationSpec = tween(durationMillis = 800),
        label = "progressAnim",
    )

    val totalDeduction = jumlahDiguna + jumlahPengecualian

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
        ) {
            Text(
                text = if (jumlahPengecualian > 0) "Jumlah Pelepasan & Pengecualian" else "Jumlah Pelepasan",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = totalDeduction.formatRM(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Had Pelepasan: ${hadMaksimum.formatRM()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f),
                )
                if (jumlahPengecualian > 0) {
                    Text(
                        text = "·",
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.4f),
                    )
                    Text(
                        text = "+ ${jumlahPengecualian.formatRM()} Pengecualian",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress Bar dengan Pengecualian di hujung (Gaya Stacked)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            ) {
                // Track (Background)
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f)
                ) {}

                // Used Relief (Segment 1)
                LinearWavyProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxSize(),
                    color = if (peratusan >= 0.8f)
                        MaterialTheme.colorScheme.tertiary
                    else
                        MaterialTheme.colorScheme.primary,
                    trackColor = androidx.compose.ui.graphics.Color.Transparent,
                )

                // Tax Exemption (Segment 2) - Anchored to the far end
                if (peratusanPengecualian > 0) {
                    // Kita pastikan ada lebar minimum 6.dp supaya nampak
                    val exemptionWidth = peratusanPengecualian.coerceIn(0.01f, 1f)

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Surface(
                            modifier = Modifier
                                .widthIn(min = 6.dp)
                                .fillMaxWidth(exemptionWidth)
                                .fillMaxHeight(),
                            color = MaterialTheme.colorScheme.secondary
                        ) {}
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val bakiPelepasan = (hadMaksimum - jumlahDiguna).coerceAtLeast(0.0)
                Text(
                    text = "Baki Pelepasan: ${bakiPelepasan.formatRM()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f),
                )

                val totalPercent = peratusan + peratusanPengecualian
                Text(
                    text = totalPercent.formatPeratus(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}
