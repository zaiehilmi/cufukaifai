package com.zaie.cufukaifai.feature.acara.tambah.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R.string.*
import com.zaie.cufukaifai.ui.components.AppDateRangeCard
import com.zaie.cufukaifai.ui.components.TetapanSwitch
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.AppTextFieldShape
import com.zaie.cufukaifai.ui.theme.autoScrollOnImeFocus
import com.zaie.cufukaifai.util.RequestNotificationPermission
import kotlinx.datetime.LocalDate

@Composable
fun AcaraForm(
    tajuk: String,
    onTajukChange: (String) -> Unit,
    subTajuk: String,
    onSubTajukChange: (String) -> Unit,
    kandungan: String,
    onKandunganChange: (String) -> Unit,
    tarikhMula: LocalDate?,
    tarikhAkhir: LocalDate?,
    onDatesSelected: (LocalDate?, LocalDate?) -> Unit,
    hantarNotifikasi: Boolean,
    onHantarNotifikasiChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = tajuk,
            onValueChange = onTajukChange,
            label = { Text(acara_label_tajuk()) },
            placeholder = { Text(acara_hint_tajuk()) },
            modifier = Modifier
                .fillMaxWidth()
                .autoScrollOnImeFocus(),
            singleLine = true,
            shape = AppTextFieldShape,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        )

        OutlinedTextField(
            value = subTajuk,
            onValueChange = onSubTajukChange,
            label = { Text(acara_label_subtajuk()) },
            placeholder = { Text(acara_hint_subtajuk()) },
            modifier = Modifier
                .fillMaxWidth()
                .autoScrollOnImeFocus(),
            singleLine = true,
            shape = AppTextFieldShape,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        )

        OutlinedTextField(
            value = kandungan,
            onValueChange = onKandunganChange,
            label = { Text(acara_label_kandungan()) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp)
                .autoScrollOnImeFocus(),
            shape = AppTextFieldShape,
        )

        Text(
            text = acara_label_tempoh(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )

        AppDateRangeCard(
            tarikhMula = tarikhMula,
            tarikhAkhir = tarikhAkhir,
            onDatesSelected = onDatesSelected
        )

        TetapanSwitch(
            tajuk = acara_label_notifikasi(),
            subTajuk = acara_desc_notifikasi(),
            checkedState = hantarNotifikasi,
            onCheckedChange = onHantarNotifikasiChange
        )

        if (hantarNotifikasi) {
            RequestNotificationPermission()
        }
    }
}
