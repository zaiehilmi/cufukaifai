package io.zaie.cufukaifai.feature.acara.tambah.components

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
import io.zaie.cufukaifai.ui.components.AppDateRangeCard
import io.zaie.cufukaifai.ui.components.TetapanSwitch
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
            label = { Text("Tajuk") },
            placeholder = { Text("Contoh: Deadline e-BE 2024") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = MaterialTheme.shapes.large,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        )

        OutlinedTextField(
            value = subTajuk,
            onValueChange = onSubTajukChange,
            label = { Text("Sub Tajuk") },
            placeholder = { Text("Ringkasan pendek untuk banner") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = MaterialTheme.shapes.large,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        )

        OutlinedTextField(
            value = kandungan,
            onValueChange = onKandunganChange,
            label = { Text("Kandungan (Markdown)") },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp),
            shape = MaterialTheme.shapes.large,
        )

        Text(
            text = "Tempoh Acara",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )

        AppDateRangeCard(
            tarikhMula = tarikhMula,
            tarikhAkhir = tarikhAkhir,
            onDatesSelected = onDatesSelected
        )

        TetapanSwitch(
            tajuk = "Notifikasi Sistem",
            subTajuk = "Hantar notifikasi ke panel notifikasi peranti",
            checkedState = hantarNotifikasi,
            onCheckedChange = onHantarNotifikasiChange
        )
    }
}
