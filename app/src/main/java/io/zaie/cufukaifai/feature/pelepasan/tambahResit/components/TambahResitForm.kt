package io.zaie.cufukaifai.feature.pelepasan.tambahResit.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.ui.components.AppAmountField
import io.zaie.cufukaifai.ui.components.AppDateCard
import kotlinx.datetime.LocalDate

@Composable
fun TambahResitForm(
    vendor: String,
    onVendorChange: (String) -> Unit,
    amaun: String,
    onAmaunChange: (String) -> Unit,
    tarikh: LocalDate?,
    onTarikhSelected: (LocalDate?) -> Unit,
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
            shape = MaterialTheme.shapes.large,
        )

        // ── Amaun ──
        AppAmountField(
            label = "Amaun",
            value = amaun,
            onValueChange = onAmaunChange,
            isRequired = true,
            imeAction = ImeAction.Next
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
            shape = MaterialTheme.shapes.large,
        )

        // ── Tarikh ──
        AppDateCard(
            tarikh = tarikh,
            onDateSelected = onTarikhSelected,
            label = "Tarikh Resit",
            hint = "Tekan untuk pilih tarikh"
        )
    }
}
