package com.zaie.cufukaifai.feature.profil.senaraiPekerjaan.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R.string.*
import com.zaie.cufukaifai.ui.components.AppDateRangeCard
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.AppTextFieldShape
import com.zaie.cufukaifai.ui.theme.autoScrollOnImeFocus
import kotlinx.datetime.LocalDate

@Composable
fun PekerjaanForm(
    namaMajikan: String,
    onNamaMajikanChange: (String) -> Unit,
    noPendaftaran: String,
    onNoPendaftaranChange: (String) -> Unit,
    tarikhMula: LocalDate?,
    tarikhTamat: LocalDate?,
    onDatesSelected: (LocalDate?, LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = namaMajikan,
            onValueChange = onNamaMajikanChange,
            label = { Text(pekerjaan_label_nama()) },
            modifier = Modifier
                .fillMaxWidth()
                .autoScrollOnImeFocus(),
            placeholder = { Text(pekerjaan_hint_nama()) },
            shape = AppTextFieldShape
        )

        OutlinedTextField(
            value = noPendaftaran,
            onValueChange = onNoPendaftaranChange,
            label = { Text(pekerjaan_label_ssm()) },
            modifier = Modifier
                .fillMaxWidth()
                .autoScrollOnImeFocus(),
            placeholder = { Text(pekerjaan_hint_ssm()) },
            shape = AppTextFieldShape
        )

        AppDateRangeCard(
            tarikhMula = tarikhMula,
            tarikhAkhir = tarikhTamat,
            onDatesSelected = onDatesSelected,
            label = pekerjaan_label_tempoh(),
            hint = pekerjaan_hint_tempoh()
        )

        Text(
            text = pekerjaan_info_tarikh_tamat(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
