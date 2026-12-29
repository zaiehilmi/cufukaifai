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
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.util.bersihkanKeDouble
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.feature.profil.slipGaji.tambah.components.PreviewRow
import com.zaie.cufukaifai.ui.asString
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.components.ImageCompressionDialog
import com.zaie.cufukaifai.ui.invoke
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

    val errorText = uiState.error?.asString()
    LaunchedEffect(errorText) {
        errorText?.let {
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
                titleText = R.string.slip_preview_title(),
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
                        text = if (uiState.isSubmitting) R.string.resit_btn_menyimpan() else R.string.slip_preview_btn_simpan(),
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
                        text = R.string.slip_preview_btn_edit(),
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
                text = R.string.slip_preview_hint(),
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
                    label = R.string.tambah_slip_section_tahun(),
                    value = uiState.tahunDipilih?.tahun?.toString() ?: "-",
                )
                PreviewRow(
                    label = R.string.tambah_slip_section_bulan(),
                    value = uiState.bulanDipilih?.label ?: "-",
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                )

                // Maklumat pekerjaan
                PreviewRow(
                    label = R.string.slip_majikan_default(),
                    value = uiState.namaMajikan.ifBlank { "-" },
                )
                if (uiState.noPendaftaran.isNotBlank()) {
                    PreviewRow(
                        label = R.string.pekerjaan_label_ssm(),
                        value = uiState.noPendaftaran,
                    )
                }

                // Status Majikan
                PreviewRow(
                    label = R.string.slip_preview_status(),
                    value = if (uiState.pekerjaanDipilih != null) {
                        R.string.slip_preview_status_sedia_ada()
                    } else {
                        R.string.slip_preview_status_baru()
                    },
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                )

                // Nilai gaji
                PreviewRow(
                    label = R.string.tambah_slip_label_gaji_kasar(),
                    value = uiState.gajiKasar.formatRM(),
                    isHighlight = true,
                )
                PreviewRow(
                    label = R.string.slip_label_kwsp(),
                    value = uiState.kwsp.formatRM(),
                )
                PreviewRow(
                    label = R.string.tambah_slip_label_socso_eis(),
                    value = uiState.socsoEis.formatRM(),
                )
                PreviewRow(
                    label = R.string.slip_label_pcb(),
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
                    label = R.string.slip_preview_anggaran_bersih(),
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
                        label = R.string.slip_preview_dokumen(),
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
