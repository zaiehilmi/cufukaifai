package io.zaie.cufukaifai.feature.profil.slipGaji.muatnaikSlip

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.feature.profil.slipGaji.muatnaikSlip.components.BulanGrid
import io.zaie.cufukaifai.feature.profil.slipGaji.muatnaikSlip.components.DokumenPickerSheet
import io.zaie.cufukaifai.feature.profil.slipGaji.muatnaikSlip.components.PekerjaanSelector
import io.zaie.cufukaifai.ui.components.AppAmountField
import io.zaie.cufukaifai.ui.components.AppButton
import io.zaie.cufukaifai.ui.components.AppSnackbarHost
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.FeatherFilePlus
import io.zaie.cufukaifai.ui.icons.FeatherTrash2
import io.zaie.cufukaifai.ui.icons.HeroiconsPhoto
import io.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuatnaikSlipScreen(
    fromOnboarding: Boolean,
    slipId: String? = null,
    onBack: () -> Unit,
    onNavigateToPreview: () -> Unit,
    viewModel: MuatnaikSlipViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    LaunchedEffect(slipId) {
        if (slipId != null) {
            viewModel.muatSlip(slipId)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.setDokumen(it, "Slip Gaji.jpg") }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.setDokumen(it, "Slip Gaji.pdf") }
    }

    var showDokumenSheet by remember { mutableStateOf(false) }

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
                titleText = if (uiState.editSlipId != null) "Kemaskini Slip Gaji" else "Muatnaik Slip Gaji",
                onPressNavIcon = onBack,
                isLoading = uiState.isLoading,
                scrollBehavior = topAppBarScrollBehavior
            )
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        bottomBar = {
            AppButton(
                onPress = viewModel::terusKePreview,
                enabled = uiState.isFormValid,
                isLoading = uiState.isLoading,
                positionedAtBottom = true
            ) {
                Text(
                    text = if (uiState.editSlipId != null) "Sahkan Kemaskini" else "Sahkan & Pratonton",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { innerPadding ->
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
                SlipSection(title = "Tahun Taksiran") {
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
                SlipSection(title = "Majikan / Pekerjaan") {
                    PekerjaanSelector(
                        senaraiPekerjaan = uiState.senaraiPekerjaan,
                        pekerjaanDipilih = uiState.pekerjaanDipilih,
                        onPilihPekerjaan = viewModel::pilihPekerjaan,
                        namaMajikan = uiState.namaMajikan,
                        onNamaMajikanChange = viewModel::setNamaMajikan,
                        noPendaftaran = uiState.noPendaftaran,
                        onNoPendaftaranChange = viewModel::setNoPendaftaran,
                        isTambahBaru = uiState.isTambahPekerjaanBaru
                    )

                    if (uiState.pekerjaanDipilih != null && !uiState.isTambahPekerjaanBaru) {
                        val pekerjaanDipilih = uiState.pekerjaanDipilih!!
                        Surface(
                            tonalElevation = 2.dp,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        pekerjaanDipilih.namaMajikan,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    pekerjaanDipilih.noPendaftaran?.let {
                                        Text(it, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                TextButton(onClick = { viewModel.pilihPekerjaan(null) }) {
                                    Text("Tukar")
                                }
                            }
                        }
                    }
                }
            }

            // ── Section 3: Bulan ──
            item {
                SlipSection(title = "Bulan") {
                    BulanGrid(
                        bulanDipilih = uiState.bulanDipilih,
                        onPilihBulan = viewModel::pilihBulan,
                    )
                }
            }

            // ── Section 4: Nilai Gaji ──
            item {
                SlipSection(title = "Nilai Gaji") {
                    AppAmountField(
                        label = "Gaji Kasar",
                        value = uiState.gajiKasar,
                        onValueChange = viewModel::setGajiKasar,
                        imeAction = ImeAction.Next,
                        isRequired = true,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AppAmountField(
                        label = "KWSP",
                        value = uiState.kwsp,
                        onValueChange = viewModel::setKwsp,
                        imeAction = ImeAction.Next,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AppAmountField(
                        label = "SOCSO & EIS",
                        value = uiState.socsoEis,
                        onValueChange = viewModel::setSocsoEis,
                        imeAction = ImeAction.Next,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AppAmountField(
                        label = "PCB / Cukai Potongan",
                        value = uiState.pcb,
                        onValueChange = viewModel::setPcb,
                        imeAction = ImeAction.Done,
                    )
                }
            }

            // ── Section 5: Dokumen ──
            item {
                SlipSection(title = "Dokumen Slip") {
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
                                    ?: "Dokumen dipilih") else "Slip sedia ada",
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
                                    contentDescription = "Buang dokumen",
                                    modifier = Modifier.size(16.dp),
                                )
                            }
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
                                    text = "Lampirkan slip gaji",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "Gambar atau PDF • Optional",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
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

    if (showDokumenSheet) {
        DokumenPickerSheet(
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
