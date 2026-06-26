package io.zaie.cufukaifai.feature.tetapan.eksport


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.feature.tetapan.eksport.components.EksportFormatCard
import io.zaie.cufukaifai.ui.components.AppButton
import io.zaie.cufukaifai.ui.components.AppSection
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentCsv
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentPdf
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsFolderZip
import io.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

enum class EksportFormat(val label: String, val icon: ImageVector) {
    PDF("PDF", FluentuiSystemIconsDocumentPdf),
    CSV("CSV", FluentuiSystemIconsDocumentCsv),
    ZIP("ZIP + Resit", FluentuiSystemIconsFolderZip),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EksportScreen(
    onBack: () -> Unit,
    viewModel: EksportViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = "Eksport Rekod",
                onPressNavIcon = onBack
            )
        },
        bottomBar = {
            AppButton(
                onPress = {
                    viewModel.mulakanEksport()
                },
                enabled = !uiState.isLoading && uiState.tahunDipilih != null
            ) {
                Icon(
                    imageVector = uiState.formatDipilih.icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "  Eksport ${uiState.formatDipilih.label} — ${uiState.tahunDipilih?.tahun ?: ""}",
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
                text = "Muat turun rekod pelepasan dan resit anda dalam format pilihan.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // ── Pilih Tahun ──
            AppSection(title = "Tahun Taksiran") {
                if (uiState.isLoading && uiState.tahunList.isEmpty()) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.tahunList.forEach { tahun ->
                            FilterChip(
                                selected = tahun == uiState.tahunDipilih,
                                onClick = { viewModel.setTahun(tahun) },
                                label = { Text(tahun.tahun.toString()) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                shape = MaterialTheme.shapes.extraLarge,
                            )
                        }
                    }
                }
            }

            // ── Pilih Format ──
            AppSection(title = "Format") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EksportFormat.entries.forEach { format ->
                        EksportFormatCard(
                            format = format,
                            isSelected = format == uiState.formatDipilih,
                            onClick = { viewModel.setFormat(format) },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
