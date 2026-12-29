package com.zaie.cufukaifai.feature.acara.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.util.sekarang
import com.zaie.cufukaifai.ui.icons.FeatherChevronLeft
import com.zaie.cufukaifai.ui.icons.FeatherChevronRight
import com.zaie.cufukaifai.ui.invoke
import kotlinx.datetime.*
import java.time.format.TextStyle
import java.util.Locale

@Preview(showBackground = true)
@Composable
private fun PreviewComponent() {
    KalendarBulanan(
        selectedDate = sekarang().toLocalDateTime(TimeZoneContext.System.currentTimeZone()).date,
        onDateSelected = {},
        events = mapOf()
    )
}

@Composable
fun KalendarBulanan(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    events: Map<LocalDate, Int>,
    modifier: Modifier = Modifier
) {
    var currentMonth by remember { mutableStateOf(selectedDate.month) }
    var currentYear by remember { mutableIntStateOf(selectedDate.year) }
    val locale = LocalConfiguration.current.locales[0]

    val daysInMonth = getDaysInMonth(currentMonth, currentYear)
    val firstDayOfMonth = LocalDate(currentYear, currentMonth, 1)
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.isoDayNumber

    Column(modifier = modifier.fillMaxWidth()) {
        // Month Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalIconButton(
                shape = CircleShape,
                modifier = Modifier.size(40.dp),
                onClick = {
                    val prev = firstDayOfMonth.minus(1, DateTimeUnit.MONTH)
                    currentMonth = prev.month
                    currentYear = prev.year
                }
            ) {
                Icon(
                    imageVector = FeatherChevronLeft,
                    contentDescription = R.string.kalendar_bulan_lepas(),
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = "${getMonthName(currentMonth, locale)} $currentYear".uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            FilledTonalIconButton(
                shape = CircleShape,
                modifier = Modifier.size(40.dp),
                onClick = {
                    val next = firstDayOfMonth.plus(1, DateTimeUnit.MONTH)
                    currentMonth = next.month
                    currentYear = next.year
                }
            ) {
                Icon(
                    imageVector = FeatherChevronRight,
                    contentDescription = R.string.kalendar_bulan_depan(),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Days Header
        Row(modifier = Modifier.fillMaxWidth()) {
            DayOfWeek.entries.forEach { dayOfWeek ->
                val dayName = java.time.DayOfWeek.of(dayOfWeek.isoDayNumber)
                    .getDisplayName(TextStyle.SHORT, locale)
                    .uppercase()

                Text(
                    text = dayName,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (dayOfWeek == DayOfWeek.SUNDAY) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Days Grid
        val totalCells = 42 // 6 baris * 7 hari
        val offset = firstDayOfWeek - 1 // Bilangan sel kosong di awal

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.height(300.dp),
            userScrollEnabled = false
        ) {
            items(totalCells) { index ->
                val dayNumber = index - offset + 1
                if (dayNumber in 1..daysInMonth) {
                    val date = LocalDate(currentYear, currentMonth, dayNumber)
                    val isSelected = date == selectedDate
                    val today =
                        sekarang().toLocalDateTime(TimeZoneContext.System.currentTimeZone()).date
                    val isToday = date == today
                    val eventCount = events[date] ?: 0

                    DayCell(
                        dayNumber = dayNumber,
                        isSelected = isSelected,
                        isToday = isToday,
                        eventCount = eventCount,
                        onClick = { onDateSelected(date) }
                    )
                } else {
                    Box(modifier = Modifier.aspectRatio(1f))
                }
            }
        }
    }
}

@Composable
fun DayCell(
    dayNumber: Int,
    isSelected: Boolean,
    isToday: Boolean,
    eventCount: Int,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(MaterialTheme.shapes.medium)
            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = if (isToday) MaterialTheme.colorScheme.primary else Color.Transparent,
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = dayNumber.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (isToday) MaterialTheme.colorScheme.onPrimary
                    else if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Dots
        if (eventCount > 0) {
            Row(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                repeat(eventCount.coerceAtMost(3)) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(
                                    alpha = 0.6f
                                )
                                else MaterialTheme.colorScheme.secondary
                            )
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

private fun getMonthName(month: Month, locale: Locale): String {
    return java.time.Month.of(month.number)
        .getDisplayName(TextStyle.FULL, locale)
}

private fun getDaysInMonth(month: Month, year: Int): Int {
    return when (month) {
        Month.FEBRUARY -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
        Month.APRIL, Month.JUNE, Month.SEPTEMBER, Month.NOVEMBER -> 30
        else -> 31
    }
}
