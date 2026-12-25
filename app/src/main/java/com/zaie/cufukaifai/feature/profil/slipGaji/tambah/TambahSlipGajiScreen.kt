package com.zaie.cufukaifai.feature.profil.slipGaji.tambah

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R.string.*
import com.zaie.cufukaifai.feature.profil.senaraiPekerjaan.components.PekerjaanBottomSheet
import com.zaie.cufukaifai.feature.profil.slipGaji.tambah.components.BulanGrid
import com.zaie.cufukaifai.feature.profil.slipGaji.tambah.components.DokumenPickerSheet
import com.zaie.cufukaifai.feature.profil.slipGaji.tambah.components.PekerjaanSelector
import com.zaie.cufukaifai.ui.components.AppAmountField
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppLinearWavyProgressIndicator
import com.zaie.cufukaifai.ui.components.AppSnackbarHost
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.components.DiambilDariGambarBadge
import com.zaie.cufukaifai.ui.components.ciptaUriKamera
import com.zaie.cufukaifai.ui.icons.FeatherFilePlus
import com.zaie.cufukaifai.ui.icons.FeatherTrash2
import com.zaie.cufukaifai.ui.icons.HeroiconsPhoto
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TambahSlipGajiScreen(
    fromOnboarding: Boolean,
    slipId: String? = null,
    tahunId: String? = null,
    onBack: () -> Unit,
    onNavigateToPreview: () -> Unit,
    viewModel: TambahSlipGajiViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var pendingCameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    LaunchedEffect(slipId, tahunId) {
        viewModel.mulakan(slipId, tahunId)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            pendingCameraUri?.let { viewModel.setDokumen(it) }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.setDokumen(it) }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.setDokumen(it) }
    }

    var showDokumenSheet by remember { mutableStateOf(false) }
    var showTambahPekerjaanSheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    LaunchedEffect(uiState.isReadyToPreview) {
        if (uiState.isReadyToPreview) {
            onNavigateToPreview()
            viewModel.resetPreview()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = if (uiState.editSlipId != null) tambah_slip_title_edit() else "",
                onPressNavIcon = onBack,
                isLoading = uiState.isLoading,
                scrollBehavior = topAppBarScrollBehavior
            )
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        bottomBar = {
            AppButton(
                onPress = viewModel::terusKePreview,
                enabled = uiState.isFormValid && !uiState.isLoading,
                isLoading = false,
                positionedAtBottom = true
            ) {
                Text(
                    text = if (uiState.editSlipId != null) tambah_slip_btn_confirm_edit() else tambah_slip_btn_confirm_preview(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { innerPadding ->
        if (uiState.isLoading && uiState.tahunList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + 20.dp,
                    bottom = innerPadding.calculateBottomPadding() + 100.dp,
                    start = 20.dp,
                    end = 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // ── Section 1: Tahun Taksiran ──
                item {
                    SlipSection(title = tambah_slip_section_tahun()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.tahunList.forEach { tahun ->
                                FilterChip(
                                    selected = uiState.tahunDipilih?.id == tahun.id,
                                    onClick = { viewModel.pilihTahun(tahun) },
                                    label = { Text(tahun.tahun.toString()) }
                                )
                            }
                        }
                    }
                }

                // ── Section 2: Pekerjaan ──
                item {
                    SlipSection(title = tambah_slip_section_majikan()) {
                        PekerjaanSelector(
                            senaraiPekerjaan = uiState.senaraiPekerjaan,
                            pekerjaanDipilih = uiState.pekerjaanDipilih,
                            onPilihPekerjaan = viewModel::pilihPekerjaan,
                            onTambahBaru = { showTambahPekerjaanSheet = true }
                        )
                    }
                }

                // ── Section 3: Bulan ──
                item {
                    SlipSection(title = tambah_slip_section_bulan()) {
                        BulanGrid(
                            bulanDipilih = uiState.bulanDipilih,
                            onPilihBulan = viewModel::pilihBulan,
                        )
                    }
                }

                // ── Section 4: Nilai Gaji ──
                item {
                    SlipSection(title = tambah_slip_section_nilai_gaji()) {
                        if ("gajiKasar" in uiState.medanDariGambar) {
                            DiambilDariGambarBadge(modifier = Modifier.padding(bottom = 4.dp))
                        }
                        AppAmountField(
                            label = tambah_slip_label_gaji_kasar(),
                            value = uiState.gajiKasar,
                            onValueChange = viewModel::setGajiKasar,
                            imeAction = ImeAction.Next,
                            isRequired = true,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if ("kwsp" in uiState.medanDariGambar) {
                            DiambilDariGambarBadge(modifier = Modifier.padding(bottom = 4.dp))
                        }
                        AppAmountField(
                            label = tambah_slip_label_kwsp(),
                            value = uiState.kwsp,
                            onValueChange = viewModel::setKwsp,
                            imeAction = ImeAction.Next,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if ("socso" in uiState.medanDariGambar) {
                            DiambilDariGambarBadge(modifier = Modifier.padding(bottom = 4.dp))
                        }
                        AppAmountField(
                            label = tambah_slip_label_socso_eis(),
                            value = uiState.socsoEis,
                            onValueChange = viewModel::setSocsoEis,
                            imeAction = ImeAction.Next,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if ("pcb" in uiState.medanDariGambar) {
                            DiambilDariGambarBadge(modifier = Modifier.padding(bottom = 4.dp))
                        }
                        AppAmountField(
                            label = tambah_slip_label_pcb(),
                            value = uiState.pcb,
                            onValueChange = viewModel::setPcb,
                            imeAction = ImeAction.Done,
                        )
                    }
                }

                // ── Section 5: Dokumen ──
                item {
                    SlipSection(title = tambah_slip_section_dokumen()) {
                        if (uiState.dokumenUri != null || uiState.existingDokumenUrl != null) {
                            // Dokumen dah dipilih atau sedia ada
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = HeroiconsPhoto,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (uiState.dokumenUri != null) (uiState.dokumenNama
                                        ?: tambah_slip_text_dokumen_dipilih()) else tambah_slip_text_slip_sedia_ada(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                IconButton(
                                    onClick = viewModel::clearDokumen,
                                    modifier = Modifier.size(24.dp),
                                ) {
                                    Icon(
                                        imageVector = FeatherTrash2,
                                        contentDescription = tambah_slip_cd_buang_dokumen(),
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            if (uiState.isScanning) {
                                Spacer(modifier = Modifier.height(8.dp))
                                AppLinearWavyProgressIndicator(
                                    isLoading = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "Membaca maklumat slip dari dokumen...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            } else if (uiState.mesejImbas != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = uiState.mesejImbas!!,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            // Pilih dokumen
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.large)
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                        shape = MaterialTheme.shapes.large,
                                    )
                                    .clickable { showDokumenSheet = true }
                                    .padding(vertical = 20.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = FeatherFilePlus,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = tambah_slip_text_lampirkan_slip(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = tambah_slip_text_hint_dokumen(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                            alpha = 0.5f
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    if (showDokumenSheet) {
        DokumenPickerSheet(
            onAmbilGambar = {
                showDokumenSheet = false
                val uri = ciptaUriKamera(context, prefix = "slip")
                pendingCameraUri = uri
                cameraLauncher.launch(uri)
            },
            onPickGambar = {
                showDokumenSheet = false
                galleryLauncher.launch("image/*")
            },
            onPickPdf = {
                showDokumenSheet = false
                pdfLauncher.launch("application/pdf")
            },
            onDismiss = { showDokumenSheet = false },
        )
    }

    if (showTambahPekerjaanSheet && uiState.tahunDipilih != null) {
        PekerjaanBottomSheet(
            tahunId = uiState.tahunDipilih!!.id,
            onDismiss = { showTambahPekerjaanSheet = false },
            onSuccess = {
                showTambahPekerjaanSheet = false
                // observePekerjaan akan trigger dan first item akan terpilih secara automatik
            }
        )
    }
}

@Composable
fun SlipSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        content()
    }
}
