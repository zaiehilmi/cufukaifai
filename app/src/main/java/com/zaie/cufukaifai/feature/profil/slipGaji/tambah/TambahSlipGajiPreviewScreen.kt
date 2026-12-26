package com.zaie.cufukaifai.feature.profil.slipGaji.tambah

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.core.util.bersihkanKeDouble
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.feature.profil.slipGaji.tambah.components.PreviewRow
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.components.ImageCompressionDialog
import com.zaie.cufukaifai.ui.theme.bottomFade

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahSlipGajiPreviewScreen(
    onBack: () -> Unit,
    onSaveSuccess: () -> Unit,
    viewModel: TambahSlipGajiViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = "Semak Maklumat",
                onPressNavIcon = onBack,
                scrollBehavior = topAppBarScrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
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
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding(),
                ),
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
                    label = "Majikan",
                    value = uiState.namaMajikan.ifBlank { "-" },
                )
                if (uiState.noPendaftaran.isNotBlank()) {
                    PreviewRow(
                        label = "No. Pendaftaran",
                        value = uiState.noPendaftaran,
                    )
                }

                // Status Majikan
                PreviewRow(
                    label = "Status",
                    value = if (uiState.pekerjaanDipilih != null) "Sedia ada" else "Pekerjaan Baru",
                )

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
                val gajiKasar = uiState.gajiKasar.bersihkanKeDouble()
                val kwsp = uiState.kwsp.bersihkanKeDouble()
                val socso = uiState.socsoEis.bersihkanKeDouble()
                val pcb = uiState.pcb.bersihkanKeDouble()
                val gajiBersih = gajiKasar - kwsp - socso - pcb

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                )

                PreviewRow(
                    label = "Anggaran Gaji Bersih",
                    value = gajiBersih.formatRM(),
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

    if (uiState.showCompressionDialog && uiState.pendingOriginalBytes != null && uiState.pendingCompressedBytes != null) {
        ImageCompressionDialog(
            originalBytes = uiState.pendingOriginalBytes!!,
            compressedBytes = uiState.pendingCompressedBytes!!,
            onConfirm = { useCompressed ->
                viewModel.onConfirmCompression(useCompressed, onSuccess = onSaveSuccess)
            },
            onDismiss = { viewModel.onCancelCompression() }
        )
    }
}
