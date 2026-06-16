package io.zaie.cufukaifai.feature.dashboard.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.core.model.TahunTaksiranModel
import io.zaie.cufukaifai.ui.icons.FeatherChevronRight
import io.zaie.cufukaifai.ui.icons.HeroiconsAdjustmentsHorizontal

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PreviewComponent() {
    PilihTahunBar(
        tahunList = listOf(
            TahunTaksiranModel("1", 2025, "31 Disember 2025", 5),
            TahunTaksiranModel("2", 2026, "31 Disember 2025", 5),
            TahunTaksiranModel("3", 2027, "31 Disember 2025", 5),
            TahunTaksiranModel("4", 2027, "31 Disember 2025", 5),
            TahunTaksiranModel("6", 2027, "31 Disember 2025", 5),
            TahunTaksiranModel("5", 2027, "31 Disember 2025", 5),
        ),
        tahunAktif = TahunTaksiranModel("1", 2025, "31 Disember 2025", 5),
        onTahunSelected = {},
        onUrusTahun = {}
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PilihTahunBar(
    tahunList: List<TahunTaksiranModel>,
    tahunAktif: TahunTaksiranModel?,
    onTahunSelected: (TahunTaksiranModel) -> Unit,
    onUrusTahun: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy((-1).dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (tahunList.isEmpty()) {
            TextButton(
                onClick = onUrusTahun,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "Tambah Tahun Taksiran Baharu",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = FeatherChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            tahunList.forEachIndexed { index, tahun ->
                val isSelected = tahun.id == tahunAktif?.id
                val buttonShapes = when {
                    tahunList.size == 1 -> ToggleButtonDefaults.shapes()
                    index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    index == (tahunList.size - 1) -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                }

                OutlinedToggleButton(
                    checked = isSelected,
                    onCheckedChange = { if (it) onTahunSelected(tahun) },
                    shapes = buttonShapes,
                ) {
                    Text(
                        text = tahun.tahun.toString(),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            IconButton(
                onClick = onUrusTahun,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    contentColor = MaterialTheme.colorScheme.primary
                ), modifier = Modifier.padding(start = 8.dp)
            ) {
                Icon(
                    imageVector = HeroiconsAdjustmentsHorizontal,
                    contentDescription = "Urus Tahun",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
