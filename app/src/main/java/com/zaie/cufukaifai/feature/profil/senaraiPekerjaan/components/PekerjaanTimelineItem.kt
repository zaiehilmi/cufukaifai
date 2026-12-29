package com.zaie.cufukaifai.feature.profil.senaraiPekerjaan.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.model.Pekerjaan
import com.zaie.cufukaifai.core.util.keStringTarikh
import com.zaie.cufukaifai.ui.icons.FeatherEdit2
import com.zaie.cufukaifai.ui.icons.FeatherTrash2
import com.zaie.cufukaifai.ui.icons.HeroiconsEllipsisVertical
import com.zaie.cufukaifai.ui.invoke

@Composable
fun PekerjaanTimelineItem(
    pekerjaan: Pekerjaan,
    isFirst: Boolean,
    isLast: Boolean,
    onPress: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        TimelineVisual(isFirst = isFirst, isLast = isLast)

        PekerjaanCard(
            pekerjaan = pekerjaan,
            onPress = onPress,
            onDelete = onDelete
        )
    }
}

@Composable
private fun TimelineVisual(
    isFirst: Boolean,
    isLast: Boolean,
    modifier: Modifier = Modifier
) {
    val color = MaterialTheme.colorScheme.outlineVariant
    Column(
        modifier = modifier.width(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(2.dp)
                .weight(1f)
                .drawBehind {
                    if (!isFirst) {
                        drawLine(
                            color = color,
                            start = Offset(size.width / 2, 0f),
                            end = Offset(size.width / 2, size.height),
                            strokeWidth = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }
                }
        )

        Box(
            modifier = Modifier
                .size(10.dp)
                .background(MaterialTheme.colorScheme.tertiary, CircleShape)
        )

        Box(
            modifier = Modifier
                .width(2.dp)
                .weight(1f)
                .drawBehind {
                    if (!isLast) {
                        drawLine(
                            color = color,
                            start = Offset(size.width / 2, 0f),
                            end = Offset(size.width / 2, size.height),
                            strokeWidth = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }
                }
        )
    }
}

@Composable
private fun PekerjaanCard(
    pekerjaan: Pekerjaan,
    onPress: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onPress,
        modifier = modifier
            .padding(vertical = 8.dp)
            .padding(end = 16.dp, start = 4.dp)
            .fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PekerjaanInfo(
                pekerjaan = pekerjaan,
                modifier = Modifier.weight(1f)
            )

            PekerjaanActionMenu(
                onPress = onPress,
                onDelete = onDelete
            )
        }
    }
}

@Composable
private fun PekerjaanInfo(
    pekerjaan: Pekerjaan,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = pekerjaan.namaMajikan,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (!pekerjaan.noPendaftaran.isNullOrBlank()) {
            Text(
                text = pekerjaan.noPendaftaran!!,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        val tarikhMula = pekerjaan.tarikhMula?.keStringTarikh() ?: R.string.pekerjaan_mula()
        val tarikhTamat = pekerjaan.tarikhTamat?.keStringTarikh() ?: R.string.pekerjaan_kini()

        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
        ) {
            Text(
                text = "$tarikhMula — $tarikhTamat",
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun PekerjaanActionMenu(
    onPress: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { showMenu = true }) {
            Icon(
                imageVector = HeroiconsEllipsisVertical,
                contentDescription = R.string.common_opsyen(),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            shape = MaterialTheme.shapes.extraLarge,
        ) {
            DropdownMenuItem(
                text = { Text(R.string.common_kemaskini()) },
                onClick = {
                    showMenu = false
                    onPress()
                },
                leadingIcon = { Icon(FeatherEdit2, contentDescription = null) }
            )
            DropdownMenuItem(
                text = {
                    Text(
                        R.string.common_padam(),
                        color = MaterialTheme.colorScheme.error
                    )
                },
                onClick = {
                    showMenu = false
                    onDelete()
                },
                leadingIcon = {
                    Icon(
                        FeatherTrash2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            )
        }
    }
}
