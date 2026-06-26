package io.zaie.cufukaifai.feature.profil.senaraiPekerjaan.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.ui.components.AppDateRangeCard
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
            label = { Text("Nama Majikan") },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("cth: Syarikat ABC Sdn Bhd") },
            shape = MaterialTheme.shapes.large
        )

        OutlinedTextField(
            value = noPendaftaran,
            onValueChange = onNoPendaftaranChange,
            label = { Text("No. Pendaftaran (SSM)") },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("cth: 123456-X") },
            shape = MaterialTheme.shapes.large
        )

        AppDateRangeCard(
            tarikhMula = tarikhMula,
            tarikhAkhir = tarikhTamat,
            onDatesSelected = onDatesSelected,
            label = "Tempoh Perkhidmatan",
            hint = "Pilih tarikh mula dan tamat (jika ada)"
        )

        Text(
            text = "Biarkan 'Tarikh Tamat' kosong jika anda masih bekerja di sini.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
