package io.zaie.cufukaifai.feature.tetapan


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.feature.tetapan.components.EksportFormatCard
import io.zaie.cufukaifai.ui.components.AppButton
import io.zaie.cufukaifai.ui.components.AppSection
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentCsv
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentPdf
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsFolderZip

enum class EksportFormat(val label: String, val icon: ImageVector) {
    PDF("PDF", FluentuiSystemIconsDocumentPdf),
    CSV("CSV", FluentuiSystemIconsDocumentCsv),
    ZIP("ZIP + Resit", FluentuiSystemIconsFolderZip),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EksportScreen(
    onBack: () -> Unit,
) {
    // TODO: ambil dari Supabase
    val tahunList = listOf(2024, 2023, 2022)
    var tahunDipilih by rememberSaveable { mutableStateOf(tahunList.first()) }
    var formatDipilih by rememberSaveable { mutableStateOf(EksportFormat.PDF) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                titleText = "Eksport Rekod",
                onPressNavIcon = onBack
            )
        },
        bottomBar = {
            AppButton(
                onPress = {
                    // TODO: generate dan share file
                },
                postitionedAtBottom = true
            ) {
                Icon(
                    imageVector = formatDipilih.icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "  Eksport ${formatDipilih.label} — $tahunDipilih",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Muat turun rekod pelepasan dan resit kamu dalam format pilihan.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // ── Pilih Tahun ──
            AppSection(title = "Tahun Taksiran") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    tahunList.forEach { tahun ->
                        FilterChip(
                            selected = tahun == tahunDipilih,
                            onClick = { tahunDipilih = tahun },
                            label = { Text(tahun.toString()) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            shape = MaterialTheme.shapes.extraLarge,
                        )
                    }
                }
            }

            // ── Pilih Format ──
            AppSection(title = "Format") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EksportFormat.entries.forEach { format ->
                        EksportFormatCard(
                            format = format,
                            isSelected = format == formatDipilih,
                            onClick = { formatDipilih = format },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
