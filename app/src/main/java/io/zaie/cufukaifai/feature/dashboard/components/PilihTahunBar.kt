package io.zaie.cufukaifai.feature.dashboard.components


import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedToggleButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.core.model.TahunTaksiranModel

@Preview
@Composable
private fun PreviewComponent() {
    PilihTahunBar(
        tahunList = listOf(
            TahunTaksiranModel("1", 2025, "31 Disember 2025", 5),
            TahunTaksiranModel("2", 2026, "31 Disember 2025", 5),
            TahunTaksiranModel("3", 2027, "31 Disember 2025", 5)
        ),
        tahunAktif = TahunTaksiranModel("1", 2025, "31 Disember 2025", 5),
        onTahunSelected = {}
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PilihTahunBar(
    tahunList: List<TahunTaksiranModel>,
    tahunAktif: TahunTaksiranModel?,
    onTahunSelected: (TahunTaksiranModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tahunList.forEach { tahun ->
            val isSelected = tahun.id == tahunAktif?.id
            OutlinedToggleButton(
                checked = isSelected,
                onCheckedChange = { if (it) onTahunSelected(tahun) },
            ) {
                Text(
                    text = tahun.tahun.toString(),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
