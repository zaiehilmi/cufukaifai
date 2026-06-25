package io.zaie.cufukaifai.feature.acara.tambah.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.core.util.keStringTarikh
import io.zaie.cufukaifai.ui.icons.HeroiconsCalendarDateRangeOutlined
import kotlinx.datetime.*
import java.util.Locale
import kotlin.time.Instant

@Composable
fun PilihTarikhCard(
    modifier: Modifier = Modifier,
    tarikhMula: LocalDate,
    tarikhAkhir: LocalDate,
    onTarikhMulaChange: (LocalDate) -> Unit,
    onTarikhAkhirChange: (LocalDate) -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(value = false) }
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
                    imageVector = HeroiconsCalendarDateRangeOutlined,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (tarikhMula == tarikhAkhir) {
                        tarikhMula.keStringTarikh(localeSistem)
                    } else {
                        "${tarikhMula.keStringTarikh(localeSistem)} - ${
                            tarikhAkhir.keStringTarikh(localeSistem)
                        }"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tekan untuk tukar julat tarikh",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showDatePicker) {
        TambahAcaraDatePicker(
            onDismiss = { showDatePicker = false },
            onDatesSelected = { start, end ->
                start?.let {
                    val date = Instant
                        .fromEpochMilliseconds(it)
                        .toLocalDateTime(TimeZone.UTC).date
                    onTarikhMulaChange(date)
                }
                end?.let {
                    val date = Instant
                        .fromEpochMilliseconds(it)
                        .toLocalDateTime(TimeZone.UTC).date
                    onTarikhAkhirChange(date)
                }
            },
            initialSelectedStartDateMillis = LocalDateTime(
                tarikhMula,
                LocalTime(0, 0)
            )
                .toInstant(TimeZone.UTC)
                .toEpochMilliseconds(),
            initialSelectedEndDateMillis = LocalDateTime(
                tarikhAkhir,
                LocalTime(0, 0)
            )
                .toInstant(TimeZone.UTC)
                .toEpochMilliseconds()
        )
    }
}
