package io.zaie.cufukaifai.feature.profil.senaraiPekerjaan.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.core.domain.model.Pekerjaan
import io.zaie.cufukaifai.core.util.keStringTarikh
import io.zaie.cufukaifai.ui.icons.FeatherEdit2
import io.zaie.cufukaifai.ui.icons.FeatherTrash2
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentBriefcase
import io.zaie.cufukaifai.ui.icons.HeroiconsEllipsisVertical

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
    Column(
        modifier = modifier.width(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(2.dp)
                .weight(1f)
                .background(if (isFirst) Color.Transparent else MaterialTheme.colorScheme.outlineVariant)
        )

        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = FluentuiSystemIconsDocumentBriefcase,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(16.dp)
            )
        }

        Box(
            modifier = Modifier
                .width(2.dp)
                .weight(1f)
                .background(if (isLast) Color.Transparent else MaterialTheme.colorScheme.outlineVariant)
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
            fontWeight = FontWeight.Bold,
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

        val tarikhMula = pekerjaan.tarikhMula?.keStringTarikh() ?: "Mula"
        val tarikhTamat = pekerjaan.tarikhTamat?.keStringTarikh() ?: "Kini"

        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
        ) {
            Text(
                text = "$tarikhMula — $tarikhTamat",
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.Medium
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
                contentDescription = "Opsyen",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            shape = MaterialTheme.shapes.extraLarge,
        ) {
            DropdownMenuItem(
                text = { Text("Kemaskini") },
                onClick = {
                    showMenu = false
                    onPress()
                },
                leadingIcon = { Icon(FeatherEdit2, contentDescription = null) }
            )
            DropdownMenuItem(
                text = {
                    Text(
                        "Padam",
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
