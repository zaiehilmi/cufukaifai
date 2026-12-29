package com.zaie.cufukaifai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.util.keStringTarikh
import com.zaie.cufukaifai.core.util.tarikhHariIni
import com.zaie.cufukaifai.ui.icons.HeroiconsCalendar
import com.zaie.cufukaifai.ui.invoke
import kotlinx.datetime.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDateCard(
    tarikh: LocalDate?,
    onDateSelected: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    hint: String? = null,
    icon: ImageVector = HeroiconsCalendar,
    tarikhMula: LocalDate? = null,
    tarikhAkhir: LocalDate? = null,
    mesejRalat: String? = null,
) {
    val labelText = label ?: R.string.date_pilih_tarikh()
    val hintText = hint ?: R.string.date_hint_tukar()
    var showDatePicker by remember { mutableStateOf(false) }
    val localeSistem = remember { Locale.getDefault() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            onClick = { showDatePicker = true },
            shape = MaterialTheme.shapes.extraLarge,
            color = if (mesejRalat != null) {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
            modifier = Modifier.fillMaxWidth()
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
                            if (mesejRalat != null) MaterialTheme.colorScheme.errorContainer
                            else MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.shapes.large
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (mesejRalat != null) MaterialTheme.colorScheme.onErrorContainer
                        else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tarikh?.keStringTarikh(localeSistem) ?: labelText,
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

        if (mesejRalat != null) {
            Text(
                text = mesejRalat,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }

    if (showDatePicker) {
        val selectableDates = remember(tarikhMula, tarikhAkhir) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val date = utcTimeMillis.keLocalDateUtc()
                    if (tarikhMula != null && date < tarikhMula) return false
                    if (tarikhAkhir != null && date > tarikhAkhir) return false
                    return true
                }

                override fun isSelectableYear(year: Int): Boolean {
                    if (tarikhMula != null && year < tarikhMula.year) return false
                    if (tarikhAkhir != null && year > tarikhAkhir.year) return false
                    return true
                }
            }
        }

        val initialMonthDate = remember(tarikh, tarikhMula, tarikhAkhir) {
            val base = tarikh ?: tarikhHariIni()
            when {
                tarikhMula != null && base < tarikhMula -> tarikhMula
                tarikhAkhir != null && base > tarikhAkhir -> tarikhAkhir
                else -> base
            }
        }

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = tarikh
                ?.takeIf { d ->
                    (tarikhMula == null || d >= tarikhMula) &&
                        (tarikhAkhir == null || d <= tarikhAkhir)
                }
                ?.keEpochMillisUtc(),
            initialDisplayedMonthMillis = initialMonthDate.keEpochMillisUtc(),
            selectableDates = selectableDates,
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        onDateSelected(millis.keLocalDateUtc())
                    }
                    showDatePicker = false
                }) { Text(R.string.common_ok()) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(R.string.common_batal()) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun LocalDate.keEpochMillisUtc(): Long =
    LocalDateTime(this, LocalTime(0, 0))
        .toInstant(TimeZone.UTC)
        .toEpochMilliseconds()

private fun Long.keLocalDateUtc(): LocalDate =
    java.time.Instant.ofEpochMilli(this)
        .atZone(java.time.ZoneId.of("UTC"))
        .toLocalDate()
        .let { d -> LocalDate(d.year, d.monthValue, d.dayOfMonth) }
