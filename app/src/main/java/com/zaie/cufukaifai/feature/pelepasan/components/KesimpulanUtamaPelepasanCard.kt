package com.zaie.cufukaifai.feature.pelepasan.components

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.model.PelepasanItemModel
import com.zaie.cufukaifai.core.util.formatPeratus
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KesimpulanUtamaPelepasanCard(
    item: PelepasanItemModel,
    namaKumpulan: String,
    onPress: () -> Unit,
) {
    val motionScheme = MaterialTheme.motionScheme
    val isEmpty = item.jumlahDiguna == 0.0
    val isFull = item.peratusan >= 1f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = motionScheme.defaultSpatialSpec()
            ),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = when {
                isFull -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surfaceContainerHigh
            },
        ),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isFull -> Color.Transparent
                isEmpty -> MaterialTheme.colorScheme.outlineVariant
                else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        onClick = onPress,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TopRow(
                nama = item.nama,
                isEmpty = isEmpty,
                isFull = isFull,
                isAutoClaim = item.isAutoClaim,
                kumpulan = namaKumpulan,
                peratusan = item.peratusan
            )

            // Progress bar — hidden kalau kosong
            if (!isEmpty) {
                LinearWavyProgressIndicator(
                    progress = { item.peratusan },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp),
                    color = when {
                        isFull -> MaterialTheme.colorScheme.primary
                        item.peratusan >= 0.8f -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.secondary
                    },
                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                )
            }

            // ── Bottom row: RM values ──
            BottomRow(
                isFull = isFull,
                isEmpty = isEmpty,
                hadMaksimum = item.hadMaksimum,
                jumlahDiguna = item.jumlahDiguna,
                baki = item.baki
            )
        }
    }
}

@Composable
private fun TopRow(
    modifier: Modifier = Modifier,
    nama: String,
    isFull: Boolean,
    isEmpty: Boolean,
    isAutoClaim: Boolean = false,
    kumpulan: String,
    peratusan: Float = 0.0f
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = nama,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (isFull)
                    MaterialTheme.colorScheme.onPrimaryContainer
                else
                    MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Group indicator badge
                Surface(
                    color = if (isFull)
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    else
                        MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.extraLarge,
                ) {
                    Text(
                        text = kumpulan,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isFull)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                if (isAutoClaim) {
                    Surface(
                        color = if (isFull)
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f)
                        else
                            MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.extraLarge,
                    ) {
                        Text(
                            text = R.string.dashboard_badge_auto(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            softWrap = false
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
            // Status indicator
            when {
                isFull -> StatusBadge(
                    text = R.string.pelepasan_status_penuh(),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    leadingContent = {
                        PelepasanPenuhLottie(modifier = Modifier.size(18.dp))
                    },
                )

                isEmpty -> StatusBadge(
                    text = R.string.pelepasan_status_kosong(),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                )

                else -> Text(
                    text = peratusan.formatPeratus(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (peratusan >= 0.8f)
                        MaterialTheme.colorScheme.tertiary
                    else
                        MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(containerColor)
            .padding(
                start = if (leadingContent != null) 6.dp else 10.dp,
                end = 10.dp,
                top = 4.dp,
                bottom = 4.dp,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            leadingContent?.invoke()
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
            )
        }
    }
}

@Composable
private fun BottomRow(
    modifier: Modifier = Modifier,
    isFull: Boolean = true,
    isEmpty: Boolean = false,
    hadMaksimum: Double = 0.0,
    jumlahDiguna: Double = 0.0,
    baki: Double = 0.0
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (isEmpty) {
            Text(
                text = R.string.pelepasan_label_had(hadMaksimum.formatRM().removePrefix("RM ")),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            )
        } else {
            Text(
                text = R.string.pelepasan_digunakan_amount(jumlahDiguna.formatRM()),
                style = MaterialTheme.typography.labelSmall,
                color = if (isFull)
                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                else
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
            Text(
                text = R.string.pelepasan_baki_amount(baki.formatRM()),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (isFull)
                    MaterialTheme.colorScheme.onPrimaryContainer
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewComponent() {
    CufukaifaiTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                KesimpulanUtamaPelepasanCard(
                    item = PelepasanItemModel(
                        id = "1",
                        kod = "GAYA_HIDUP",
                        nama = "Gaya Hidup, Sukan & Pembacaan",
                        hadMaksimum = 2500.0,
                        jumlahDiguna = 1250.0,
                        isAutoClaim = false
                    ),
                    namaKumpulan = "Gaya Hidup",
                    onPress = {}
                )

                KesimpulanUtamaPelepasanCard(
                    item = PelepasanItemModel(
                        id = "2",
                        kod = "INDIVIDU",
                        nama = "Individu & Saudara Tanggungan",
                        hadMaksimum = 9000.0,
                        jumlahDiguna = 9000.0,
                        isAutoClaim = true
                    ),
                    namaKumpulan = "INDIVIDU",
                    onPress = {}
                )

                KesimpulanUtamaPelepasanCard(
                    item = PelepasanItemModel(
                        id = "3",
                        kod = "YURAN_BELAJAR",
                        nama = "Yuran Belajar (Sendiri)",
                        hadMaksimum = 7000.0,
                        jumlahDiguna = 0.0,
                        isAutoClaim = false
                    ),
                    namaKumpulan = "Pendidikan",
                    onPress = {}
                )
            }
        }
    }
}
