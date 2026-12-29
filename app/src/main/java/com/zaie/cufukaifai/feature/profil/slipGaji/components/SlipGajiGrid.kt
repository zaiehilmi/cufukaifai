package com.zaie.cufukaifai.feature.profil.slipGaji.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.model.Pekerjaan
import com.zaie.cufukaifai.core.domain.model.SlipGaji
import com.zaie.cufukaifai.core.model.enum.Bulan
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.core.util.sekarang
import com.zaie.cufukaifai.ui.invoke
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime

@Composable
fun SlipGajiGrid(
    slips: List<SlipGaji>,
    pekerjaanList: List<Pekerjaan>,
    onPressSlip: (String) -> Unit,
    modifier: Modifier = Modifier,
    tahunDipilih: Int? = null,
) {
    val currentDateTime = remember { sekarang().toLocalDateTime(TimeZoneContext.System.currentTimeZone()) }
    val isCurrentYear = tahunDipilih == null || tahunDipilih == currentDateTime.year
    val currentMonthValue = currentDateTime.month.number

    val slipsByMonth = Bulan.entries.associateWith { bulan ->
        slips.filter { it.bulan == bulan.nilai }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Bulan.entries.chunked(2).forEach { rowMonths ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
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
        modifier = modifier.aspectRatio(2.4f),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = when {
                isCurrentMonth && hasSlips -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                hasSlips -> MaterialTheme.colorScheme.surface
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
            }
        ),
        border = BorderStroke(
            width = if (isCurrentMonth) 2.dp else 0.5.dp,
            color = when {
                isCurrentMonth -> MaterialTheme.colorScheme.primary
                hasSlips -> MaterialTheme.colorScheme.outlineVariant
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Month indicator
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(36.dp)
                    .background(
                        if (hasSlips || isCurrentMonth) MaterialTheme.colorScheme.primaryContainer.copy(
                            alpha = 0.5f
                        )
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = bulan.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp,
                    color = if (hasSlips || isCurrentMonth) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(
                        alpha = 0.4f
                    )
                )
            }

            // Content
            if (!hasSlips) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        "-",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    slips.forEachIndexed { index, slip ->
                        val pekerjaan = pekerjaanList.find { it.id == slip.pekerjaanId }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPressSlip(slip.id) }
                        ) {
                            Text(
                                text = pekerjaan?.namaMajikan ?: R.string.slip_majikan_default(),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                            Text(
                                text = slip.gajiKasar.formatRM(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (index < slips.size - 1) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 1.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }
        }
    }
}
