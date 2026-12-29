package com.zaie.cufukaifai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.util.keStringTarikh
import com.zaie.cufukaifai.ui.icons.HeroiconsCalendarDateRangeOutlined
import com.zaie.cufukaifai.ui.invoke
import kotlinx.datetime.*
import java.util.Locale

@Composable
fun AppDateRangeCard(
    tarikhMula: LocalDate?,
    tarikhAkhir: LocalDate?,
    onDatesSelected: (LocalDate?, LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    hint: String? = null,
    icon: ImageVector = HeroiconsCalendarDateRangeOutlined,
) {
    val labelText = label ?: R.string.date_range_pilih()
    val hintText = hint ?: R.string.date_range_hint_tukar()
    var showDatePicker by remember { mutableStateOf(false) }
    val localeSistem = remember { Locale.getDefault() }

    Surface(
        onClick = { showDatePicker = true },
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.shapes.large
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                val text = when {
                    tarikhMula == null -> labelText
                    tarikhAkhir == null || tarikhMula == tarikhAkhir -> tarikhMula.keStringTarikh(
                        localeSistem
                    )

                    else -> "${tarikhMula.keStringTarikh(localeSistem)} - ${
                        tarikhAkhir.keStringTarikh(
                            localeSistem
                        )
                    }"
                }

                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = hintText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showDatePicker) {
        AppDateRangePicker(
            onDismiss = { showDatePicker = false },
            onDatesSelected = { start, end ->
                val startLocal = start?.let {
                    java.time.Instant.ofEpochMilli(it)
                        .atZone(java.time.ZoneId.of("UTC"))
                        .toLocalDate()
                        .let { d -> LocalDate(d.year, d.monthValue, d.dayOfMonth) }
                }
                val endLocal = end?.let {
                    java.time.Instant.ofEpochMilli(it)
                        .atZone(java.time.ZoneId.of("UTC"))
                        .toLocalDate()
                        .let { d -> LocalDate(d.year, d.monthValue, d.dayOfMonth) }
                }
                onDatesSelected(startLocal, endLocal)
            },
            initialSelectedStartDateMillis = tarikhMula?.let {
                LocalDateTime(it, LocalTime(0, 0))
                    .toInstant(TimeZone.UTC)
                    .toEpochMilliseconds()
            },
            initialSelectedEndDateMillis = tarikhAkhir?.let {
                LocalDateTime(it, LocalTime(0, 0))
                    .toInstant(TimeZone.UTC)
                    .toEpochMilliseconds()
            }
        )
    }
}
