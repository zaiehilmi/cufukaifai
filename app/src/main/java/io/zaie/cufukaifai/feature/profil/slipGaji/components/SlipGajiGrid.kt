package io.zaie.cufukaifai.feature.profil.slipGaji.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.zaie.cufukaifai.core.domain.model.Pekerjaan
import io.zaie.cufukaifai.core.domain.model.SlipGaji
import io.zaie.cufukaifai.core.model.enum.Bulan
import io.zaie.cufukaifai.core.util.formatRM
import io.zaie.cufukaifai.core.util.sekarang
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime

/**
 * Grid untuk memaparkan ringkasan slip gaji mengikut bulan dalam setahun.
 * Menggunakan susunan 2x6 (2 kolum, 6 baris).
 */
@Composable
fun SlipGajiGrid(
    slips: List<SlipGaji>,
    pekerjaanList: List<Pekerjaan>,
    onPressSlip: (String) -> Unit,
    modifier: Modifier = Modifier,
    tahunDipilih: Int? = null,
) {
    val currentDateTime = remember { sekarang().toLocalDateTime(TimeZone.currentSystemDefault()) }
    val isCurrentYear = tahunDipilih == null || tahunDipilih == currentDateTime.year
    val currentMonthValue = currentDateTime.month.number

    val slipsByMonth = Bulan.entries.associateWith { bulan ->
        slips.filter { it.bulan == bulan.nilai }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Bulan.entries.chunked(2).forEach { rowMonths ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowMonths.forEach { bulan ->
                    SlipGajiGridItem(
                        bulan = bulan,
                        slips = slipsByMonth[bulan] ?: emptyList(),
                        pekerjaanList = pekerjaanList,
                        onPressSlip = onPressSlip,
                        isCurrentMonth = isCurrentYear && bulan.nilai == currentMonthValue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun SlipGajiGridItem(
    bulan: Bulan,
    slips: List<SlipGaji>,
    pekerjaanList: List<Pekerjaan>,
    onPressSlip: (String) -> Unit,
    modifier: Modifier = Modifier,
    isCurrentMonth: Boolean = false,
) {
    val hasSlips = slips.isNotEmpty()

    Card(
        modifier = modifier.aspectRatio(1.25f),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = when {
                isCurrentMonth && hasSlips -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                hasSlips -> MaterialTheme.colorScheme.surface
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
            }
        ),
        border = BorderStroke(
            width = if (isCurrentMonth) 2.5.dp else if (hasSlips) 1.5.dp else 1.dp,
            color = when {
                isCurrentMonth -> MaterialTheme.colorScheme.primary
                hasSlips -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // --- Header Section ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = bulan.label.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = if (hasSlips || isCurrentMonth)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                        letterSpacing = 0.5.sp
                    )

                    if (isCurrentMonth) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }

                if (hasSlips && slips.size > 1) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiaryContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${slips.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            // --- Content Section ---
            if (!hasSlips) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "TIADA DATA",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f),
                        letterSpacing = 1.sp
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center
                ) {
                    slips.forEachIndexed { index, slip ->
                        val pekerjaan = pekerjaanList.find { it.id == slip.pekerjaanId }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clickable { onPressSlip(slip.id) }
                                .padding(horizontal = 12.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = pekerjaan?.namaMajikan ?: "Majikan",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                lineHeight = 10.sp
                            )
                            Text(
                                text = slip.gajiKasar.formatRM(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }

                        if (index < slips.size - 1) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                thickness = 0.5.dp
                            )
                        }
                    }
                }
            }
        }
    }
}
