package com.zaie.cufukaifai.feature.pelepasan.butiran.components

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.feature.pelepasan.components.PelepasanPenuhLottie
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
@Composable
fun KesimpulanButiranPelepasanCard(
    modifier: Modifier = Modifier,
    peratusan: Float = 0.0f,
    jumlahTelahDigunakan: Double = 0.0,
    baki: Double = 0.0,
    hadMaksimum: Double = 0.0,
    isAutoClaim: Boolean = false,
) {
    val motionScheme = MaterialTheme.motionScheme
    val isHighUsage = peratusan >= 0.8f
    val isFull = peratusan >= 1f
    val clampedProgress = peratusan.coerceIn(0f, 1f)

    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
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

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .animateContentSize(animationSpec = motionScheme.defaultSpatialSpec()),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            // Peratusan hero — selari dengan kad hero Dashboard & Anggaran Cukai
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "${(peratusan * 100).toInt()}%",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            color = contentColor,
                        )

                        if (isAutoClaim) {
                            Surface(
                                shape = MaterialTheme.shapes.extraLarge,
                                color = accentColor,
                                contentColor = if (isHighUsage) {
                                    MaterialTheme.colorScheme.onTertiary
                                } else {
                                    MaterialTheme.colorScheme.onPrimary
                                },
                            ) {
                                Text(
                                    text = R.string.pelepasan_butiran_auto_claim(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    Text(
                        text = if (isAutoClaim) {
                            R.string.pelepasan_butiran_auto_full()
                        } else {
                            R.string.pelepasan_butiran_used_of_limit()
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor.copy(alpha = 0.78f),
                    )
                }

                if (isFull) {
                    PelepasanPenuhLottie(modifier = Modifier.size(68.dp))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Expressive wavy progress indicator
            LinearWavyProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                color = accentColor,
                trackColor = contentColor.copy(alpha = 0.22f),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // RM breakdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AmountLabel(
                    label = R.string.pelepasan_butiran_digunakan(),
                    amount = jumlahTelahDigunakan.formatRM(),
                    contentColor = contentColor,
                )
                AmountLabel(
                    label = R.string.pelepasan_butiran_baki(),
                    amount = baki.formatRM(),
                    contentColor = contentColor,
                    align = Alignment.End,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = R.string.pelepasan_butiran_had_maks(hadMaksimum.formatRM()),
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = 0.72f),
            )
        }
    }
}

@Composable
private fun AmountLabel(
    label: String,
    amount: String,
    contentColor: androidx.compose.ui.graphics.Color,
    align: Alignment.Horizontal = Alignment.Start,
) {
    Column(horizontalAlignment = align) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor.copy(alpha = 0.75f),
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = contentColor,
        )
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun KesimpulanButiranPelepasanCardPreview() {
    CufukaifaiTheme {
        Surface {
            Column(
                modifier = Modifier.padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                KesimpulanButiranPelepasanCard(
                    peratusan = 0.5f,
                    jumlahTelahDigunakan = 1250.0,
                    baki = 1250.0,
                    hadMaksimum = 2500.0,
                )
                KesimpulanButiranPelepasanCard(
                    peratusan = 1.0f,
                    jumlahTelahDigunakan = 9000.0,
                    baki = 0.0,
                    hadMaksimum = 9000.0,
                    isAutoClaim = true,
                )
            }
        }
    }
}
