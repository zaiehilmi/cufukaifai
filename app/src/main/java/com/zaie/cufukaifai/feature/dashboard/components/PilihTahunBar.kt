package com.zaie.cufukaifai.feature.dashboard.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.core.model.TahunTaksiranModel
import com.zaie.cufukaifai.ui.icons.FeatherChevronRight
import com.zaie.cufukaifai.ui.icons.HeroiconsAdjustmentsHorizontal

@Preview(showBackground = true)
@Composable
private fun PreviewComponent() {
    PilihTahunBar(
        tahunList = listOf(
            TahunTaksiranModel("1", 2026, "31 Disember 2026", 5),
            TahunTaksiranModel("2", 2025, "31 Disember 2025", 5),
            TahunTaksiranModel("3", 2024, "31 Disember 2024", 5),
            TahunTaksiranModel("4", 2023, "31 Disember 2023", 5),
        ),
        tahunAktif = TahunTaksiranModel("1", 2026, "31 Disember 2026", 5),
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
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Spacer(modifier = Modifier.width(contentPadding.calculateStartPadding(androidx.compose.ui.unit.LayoutDirection.Ltr)))
        
        if (tahunList.isEmpty()) {
            TextButton(
                onClick = onUrusTahun,
                contentPadding = PaddingValues(horizontal = 0.dp)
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
            // Group butang tahun
            Row(
                horizontalArrangement = Arrangement.spacedBy((-1).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tahunList.forEachIndexed { index, tahun ->
                    val isSelected = tahun.id == tahunAktif?.id
                    val buttonShapes = when {
                        tahunList.size == 1 -> ToggleButtonDefaults.shapesFor(ButtonDefaults.MinHeight)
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
            }

            // Butang Urus (Settings)
            Spacer(modifier = Modifier.width(12.dp))
            IconButton(
                onClick = onUrusTahun,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.size(40.dp) // Saiz yang lebih seimbang
            ) {
                Icon(
                    imageVector = HeroiconsAdjustmentsHorizontal,
                    contentDescription = "Urus Tahun",
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(contentPadding.calculateEndPadding(androidx.compose.ui.unit.LayoutDirection.Ltr)))
    }
}
