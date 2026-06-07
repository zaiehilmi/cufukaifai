package io.zaie.cufukaifai.feature.pelepasan.tambahResit.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.ui.icons.HeroiconsCalendarDateRangeOutlined

@Composable
fun TambahResitForm(
    vendor: String,
    onVendorChange: (String) -> Unit,
    amaun: String,
    onAmaunChange: (String) -> Unit,
    tarikh: String,
    onTarikhClick: () -> Unit,
    nota: String,
    onNotaChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // ── Vendor ──
        OutlinedTextField(
            value = vendor,
            onValueChange = onVendorChange,
            label = { Text("Nama Kedai / Vendor *") },
            placeholder = { Text("Contoh: Popular Bookstore") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
            ),
            shape = MaterialTheme.shapes.medium,
        )

        // ── Amaun ──
        OutlinedTextField(
            value = amaun,
            onValueChange = onAmaunChange,
            label = { Text("Amaun *") },
            prefix = { Text("RM ") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next,
            ),
            shape = MaterialTheme.shapes.medium,
        )

        // ── Tarikh — guna DatePicker ──
        OutlinedTextField(
            value = tarikh,
            onValueChange = {},
            label = { Text("Tarikh *") },
            placeholder = { Text("Pilih tarikh") },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onTarikhClick() },
            enabled = false,
            readOnly = true,
            trailingIcon = {
                Icon(
                    imageVector = HeroiconsCalendarDateRangeOutlined,
                    contentDescription = "Pilih tarikh",
                    tint = MaterialTheme.colorScheme.primary,
                )
            },
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = MaterialTheme.colorScheme.outline,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledTrailingIconColor = MaterialTheme.colorScheme.primary,
            ),
        )

        // ── Nota ──
        OutlinedTextField(
            value = nota,
            onValueChange = onNotaChange,
            label = { Text("Nota (Optional)") },
            placeholder = { Text("Contoh: Kasut lari Nike") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 4,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
            shape = MaterialTheme.shapes.medium,
        )
    }
}
