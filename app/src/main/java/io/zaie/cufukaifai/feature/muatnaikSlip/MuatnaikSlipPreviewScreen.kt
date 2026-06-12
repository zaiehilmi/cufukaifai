package io.zaie.cufukaifai.feature.muatnaikSlip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.feature.muatnaikSlip.components.PreviewRow
import io.zaie.cufukaifai.ui.components.AppButton
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.util.formatRM

@Composable
fun MuatnaikSlipPreviewScreen(
    onBack: () -> Unit,
    onSaveSuccess: () -> Unit,
    viewModel: MuatnaikSlipViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                titleText = "Semak Maklumat",
                onPressNavIcon = onBack
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppButton(
                    onPress = { viewModel.submit(onSuccess = onSaveSuccess) },
                    enabled = !uiState.isSubmitting,
                    isLoading = uiState.isSubmitting,
                ) {
                    Text(
                        text = if (uiState.isSubmitting) "Menyimpan..." else "Simpan Slip",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }

                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                ) {
                    Text(
                        text = "Edit Semula",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "Pastikan semua maklumat betul sebelum disimpan.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // ── Summary card ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                // Tahun & Bulan
                PreviewRow(
                    label = "Tahun Taksiran",
                    value = uiState.tahunDipilih?.tahun?.toString() ?: "-",
                )
                PreviewRow(
                    label = "Bulan",
                    value = uiState.bulanDipilih?.label ?: "-",
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                )

                // Maklumat pekerjaan
                PreviewRow(
                    label = "Nama Majikan",
                    value = uiState.namaMajikan.ifBlank { "-" },
                )
                if (uiState.noPendaftaran.isNotBlank()) {
                    PreviewRow(
                        label = "No. Pendaftaran",
                        value = uiState.noPendaftaran,
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                )

                // Nilai gaji
                PreviewRow(
                    label = "Gaji Kasar",
                    value = uiState.gajiKasar.formatRM(),
                    isHighlight = true,
                )
                PreviewRow(
                    label = "KWSP",
                    value = uiState.kwsp.formatRM(),
                )
                PreviewRow(
                    label = "SOCSO & EIS",
                    value = uiState.socsoEis.formatRM(),
                )
                PreviewRow(
                    label = "PCB",
                    value = uiState.pcb.formatRM(),
                )

                // Gaji bersih (auto-kira)
                val gajiKasar = uiState.gajiKasar.toDoubleOrNull() ?: 0.0
                val kwsp = uiState.kwsp.toDoubleOrNull() ?: 0.0
                val socso = uiState.socsoEis.toDoubleOrNull() ?: 0.0
                val pcb = uiState.pcb.toDoubleOrNull() ?: 0.0
                val gajiBersih = gajiKasar - kwsp - socso - pcb

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                )

                PreviewRow(
                    label = "Anggaran Gaji Bersih",
                    value = gajiBersih.toString().formatRM(),
                    isHighlight = true,
                )

                // Dokumen
                if (uiState.dokumenNama != null) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    )
                    PreviewRow(
                        label = "Dokumen",
                        value = uiState.dokumenNama ?: "-",
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
