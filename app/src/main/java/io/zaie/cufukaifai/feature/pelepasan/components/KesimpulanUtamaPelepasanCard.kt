package io.zaie.cufukaifai.feature.pelepasan.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.core.model.PelepasanItemModel
import io.zaie.cufukaifai.core.util.formatPeratus
import io.zaie.cufukaifai.core.util.formatRM

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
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
                else -> MaterialTheme.colorScheme.surfaceContainer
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
                    color = if (isFull)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.secondary,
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
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = nama,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isFull)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (isAutoClaim) {
                    Surface(
                        color = if (isFull)
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f)
                        else
                            MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(4.dp),
                    ) {
                        Text(
                            text = "✨ Auto",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Group indicator badge
            SuggestionChip(
                onClick = {},
                label = {
                    Text(
                        text = kumpulan,
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
                shape = MaterialTheme.shapes.extraLarge,
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = if (isFull)
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    else
                        MaterialTheme.colorScheme.secondaryContainer,
                    labelColor = if (isFull)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onSecondaryContainer,
                ),
                border = null,
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Status indicator
        when {
            isFull -> StatusBadge(
                text = "✓ Penuh",
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )

            isEmpty -> StatusBadge(
                text = "Kosong",
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            )

            else -> Text(
                text = peratusan.formatPeratus(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun StatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
) {
    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
        )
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
                text = "Had: ${hadMaksimum.formatRM()}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            )
        } else {
            Text(
                text = "${jumlahDiguna.formatRM()} digunakan",
                style = MaterialTheme.typography.labelSmall,
                color = if (isFull)
                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                else
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
            Text(
                text = "baki ${baki.formatRM()}",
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
