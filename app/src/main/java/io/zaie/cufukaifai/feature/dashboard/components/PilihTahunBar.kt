package io.zaie.cufukaifai.feature.dashboard.components


import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.feature.dashboard.TahunTaksiran


@Composable
fun PilihTahunBar(
    tahunList: List<TahunTaksiran>,
    tahunAktif: TahunTaksiran?,
    onTahunSelected: (TahunTaksiran) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tahunList.forEach { tahun ->
            val isSelected = tahun.id == tahunAktif?.id
            FilterChip(
                selected = isSelected,
                onClick = { onTahunSelected(tahun) },
                label = {
                    Text(
                        text = tahun.tahun.toString(),
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                shape = MaterialTheme.shapes.extraLarge,
            )
        }
    }
}
