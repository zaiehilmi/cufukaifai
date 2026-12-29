package com.zaie.cufukaifai.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.ui.invoke

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDateRangePicker(
    onDismiss: () -> Unit,
    onDatesSelected: (Long?, Long?) -> Unit,
    initialSelectedStartDateMillis: Long? = null,
    initialSelectedEndDateMillis: Long? = null,
    title: String? = null
) {
    val titleText = title ?: R.string.date_range_pilih()
    val dateRangePickerState = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialSelectedStartDateMillis,
        initialSelectedEndDateMillis = initialSelectedEndDateMillis,
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onDatesSelected(
                        dateRangePickerState.selectedStartDateMillis,
                        dateRangePickerState.selectedEndDateMillis
                    )
                    onDismiss()
                }
            ) { Text(R.string.common_simpan()) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(R.string.common_batal()) }
        },
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        DateRangePicker(
            state = dateRangePickerState,
            title = {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )
            },
            headline = {
                DateRangePickerDefaults.DateRangePickerHeadline(
                    selectedStartDateMillis = dateRangePickerState.selectedStartDateMillis,
                    selectedEndDateMillis = dateRangePickerState.selectedEndDateMillis,
                    displayMode = dateRangePickerState.displayMode,
                    dateFormatter = DatePickerDefaults.dateFormatter(),
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            },
            showModeToggle = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
