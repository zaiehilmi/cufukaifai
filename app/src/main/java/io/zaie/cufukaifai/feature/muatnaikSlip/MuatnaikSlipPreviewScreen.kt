package io.zaie.cufukaifai.feature.muatnaikSlip


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.ui.icons.FeatherChevronLeft
import java.text.NumberFormat
import java.util.Locale

private fun formatRM(value: String): String {
    val amount = value.toDoubleOrNull() ?: return "RM 0.00"
    val format = NumberFormat.getNumberInstance(Locale("ms", "MY"))
    format.minimumFractionDigits = 2
    format.maximumFractionDigits = 2
    return "RM ${format.format(amount)}"
}

@Composable
fun MuatnaikSlipPreviewScreen(
    onBack: () -> Unit,
    onSaveSuccess: () -> Unit,
    viewModel: MuatnaikSlipViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // ── App bar ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = FeatherChevronLeft,
                        contentDescription = "Kembali",
                    )
                }
                Text(
                    text = "Semak Maklumat",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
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
                        value = formatRM(uiState.gajiKasar),
                        isHighlight = true,
                    )
                    PreviewRow(
                        label = "KWSP",
                        value = formatRM(uiState.kwsp),
                    )
                    PreviewRow(
                        label = "SOCSO & EIS",
                        value = formatRM(uiState.socsoEis),
                    )
                    PreviewRow(
                        label = "PCB",
                        value = formatRM(uiState.pcb),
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
                        value = formatRM(gajiBersih.toString()),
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

                Spacer(modifier = Modifier.height(8.dp))
            }

            // ── Buttons ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { viewModel.submit(onSuccess = onSaveSuccess) },
                    enabled = !uiState.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .height(16.dp),
                            strokeWidth = 2.dp,
                        )
                    }
                    Text(
                        text = if (uiState.isSubmitting) "Menyimpan..." else "Simpan Slip",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }

                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(),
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
    }
}

@Composable
private fun PreviewRow(
    label: String,
    value: String,
    isHighlight: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = if (isHighlight) MaterialTheme.typography.bodyMedium
            else MaterialTheme.typography.bodySmall,
            fontWeight = if (isHighlight) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isHighlight) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}