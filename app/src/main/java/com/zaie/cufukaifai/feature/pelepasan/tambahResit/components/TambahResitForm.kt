package com.zaie.cufukaifai.feature.pelepasan.tambahResit.components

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
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.ui.components.AppAmountField
import com.zaie.cufukaifai.ui.components.AppDateCard
import com.zaie.cufukaifai.ui.components.DiambilDariGambarBadge
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.AppTextFieldShape
import com.zaie.cufukaifai.ui.theme.autoScrollOnImeFocus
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
    medanDariGambar: Set<String> = emptySet(),
    tarikhMula: LocalDate? = null,
    tarikhAkhir: LocalDate? = null,
    mesejRalatTarikh: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // ── Vendor ──
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if ("vendor" in medanDariGambar) {
                DiambilDariGambarBadge()
            }
            OutlinedTextField(
                value = vendor,
                onValueChange = onVendorChange,
                label = { Text(R.string.resit_label_vendor()) },
                placeholder = { Text(R.string.resit_hint_vendor()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .autoScrollOnImeFocus(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next,
                ),
                shape = AppTextFieldShape,
            )
        }

        // ── Amaun ──
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if ("amaun" in medanDariGambar) {
                DiambilDariGambarBadge()
            }
            AppAmountField(
                label = R.string.resit_label_amaun(),
                value = amaun,
                onValueChange = onAmaunChange,
                isRequired = true,
                imeAction = ImeAction.Next
            )
        }

        // ── Nota ──
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if ("nota" in medanDariGambar) {
                DiambilDariGambarBadge()
            }
            OutlinedTextField(
                value = nota,
                onValueChange = onNotaChange,
                label = { Text(R.string.resit_label_nota()) },
                placeholder = { Text(R.string.resit_hint_nota()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .autoScrollOnImeFocus(),
                minLines = 2,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                shape = AppTextFieldShape,
            )
        }

        // ── Tarikh ──
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if ("tarikh" in medanDariGambar) {
                DiambilDariGambarBadge()
            }
            AppDateCard(
                tarikh = tarikh,
                onDateSelected = onTarikhSelected,
                label = R.string.resit_label_tarikh(),
                hint = R.string.resit_hint_tarikh(),
                tarikhMula = tarikhMula,
                tarikhAkhir = tarikhAkhir,
                mesejRalat = mesejRalatTarikh,
            )
        }
    }
}
