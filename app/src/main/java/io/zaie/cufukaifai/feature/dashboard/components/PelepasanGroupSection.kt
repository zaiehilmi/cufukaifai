package io.zaie.cufukaifai.feature.dashboard.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.feature.dashboard.ReliefGroup
import io.zaie.cufukaifai.feature.dashboard.ReliefItem
import io.zaie.cufukaifai.ui.icons.FeatherChevronDown
import io.zaie.cufukaifai.util.formatRM

@Composable
fun PelepasanGroupSection(
    group: ReliefGroup,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onTapItem: (ReliefItem) -> Unit = {},
) {
    val rotationAngle by animateFloatAsState(
        targetValue = if (group.isExpanded) 180f else 0f,
        animationSpec = tween(300),
        label = "arrowRotation",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(tween(300)),
    ) {
        // Group header — boleh tap untuk expand/collapse
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    if (group.isExpanded) RoundedCornerShape(
                        topStart = 16.dp, topEnd = 16.dp,
                        bottomStart = 0.dp, bottomEnd = 0.dp
                    ) else MaterialTheme.shapes.large
                )
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = group.nama,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${group.jumlahDiguna.formatRM()} / ${group.hadMaksimum.formatRM()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Mini progress bar dalam header
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.outlineVariant),
                ) {
                    val groupPeratusan = if (group.hadMaksimum > 0)
                        (group.jumlahDiguna / group.hadMaksimum).toFloat().coerceIn(0f, 1f)
                    else 0f

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(groupPeratusan)
                            .height(4.dp)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }

                Icon(
                    imageVector = FeatherChevronDown,
                    contentDescription = if (group.isExpanded) "Tutup" else "Buka",
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(rotationAngle),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Expanded items
        AnimatedVisibility(
            visible = group.isExpanded,
            enter = expandVertically(tween(300)),
            exit = shrinkVertically(tween(300)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(
                            topStart = 0.dp, topEnd = 0.dp,
                            bottomStart = 16.dp, bottomEnd = 16.dp,
                        )
                    )
                    .background(MaterialTheme.colorScheme.surface),
            ) {
                group.items.forEachIndexed { index, item ->
                    ReliefItemRow(
                        item = item,
                        onClick = { onTapItem(item) },
                    )
                    if (index < group.items.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReliefItemRow(
    item: ReliefItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val animatedProgress by animateFloatAsState(
        targetValue = item.peratusan,
        animationSpec = tween(600),
        label = "itemProgressAnim",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = item.nama,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${(item.peratusan * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = when {
                    item.peratusan >= 1f -> MaterialTheme.colorScheme.primary
                    item.peratusan >= 0.8f -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = when {
                item.peratusan >= 1f -> MaterialTheme.colorScheme.primary
                item.peratusan >= 0.8f -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.secondary
            },
            trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
            strokeCap = StrokeCap.Round,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = item.jumlahDiguna.formatRM(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "had: ${item.hadMaksimum.formatRM()}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            )
        }
    }
}