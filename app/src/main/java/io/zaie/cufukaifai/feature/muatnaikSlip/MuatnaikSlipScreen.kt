package io.zaie.cufukaifai.feature.muatnaikSlip


import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.feature.muatnaikSlip.components.BulanGrid
import io.zaie.cufukaifai.feature.muatnaikSlip.components.DokumenPickerSheet
import io.zaie.cufukaifai.feature.muatnaikSlip.components.GajiInputField
import io.zaie.cufukaifai.feature.muatnaikSlip.components.SlipSection
import io.zaie.cufukaifai.ui.components.AppButton
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.FeatherFeather
import io.zaie.cufukaifai.ui.icons.FeatherFilePlus
import io.zaie.cufukaifai.ui.icons.FeatherPlus
import io.zaie.cufukaifai.ui.icons.FeatherTrash2
import org.koin.androidx.compose.koinViewModel

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
fun MuatnaikSlipScreen(
    fromOnboarding: Boolean,
    onBack: () -> Unit,
    onNavigateToPreview: () -> Unit,
    viewModel: MuatnaikSlipViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDokumenSheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    // Launcher untuk gambar dari gallery
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.setDokumen(it, "Gambar dari galeri") }
    }

    // Launcher untuk PDF
    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.setDokumen(it, "Dokumen PDF") }
    }

    LaunchedEffect(uiState.isReadyToPreview) {
        if (uiState.isReadyToPreview) {
            viewModel.resetPreview()
            onNavigateToPreview()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                titleText = "Slip Gaji",
                onPressNavIcon = onBack,
                isLoading = uiState.isLoading
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            AppButton(
                onPress = viewModel::terusKePreview,
                enabled = uiState.isFormValid,
                postitionedAtBottom = true
            ) {
                Text(
                    text = "Semak & Simpan",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }
    ) { innerPadding ->
        if (uiState.isLoading && uiState.tahunList.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // ── Section 1: Tahun Taksiran ──
                SlipSection(title = "Tahun Taksiran") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.tahunList.forEach { tahun ->
                            FilterChip(
                                selected = tahun.id == uiState.tahunDipilih?.id,
                                onClick = { viewModel.pilihTahun(tahun) },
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

                // ── Section 2: Maklumat Pekerjaan ──
                SlipSection(title = "Maklumat Pekerjaan") {
                    // Pilihan Majikan Sedia Ada
                    if (uiState.senaraiPekerjaan.isNotEmpty()) {
                        Text(
                            text = "Pilih Majikan",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.senaraiPekerjaan.forEach { pekerjaan ->
                                FilterChip(
                                    selected = uiState.pekerjaanDipilih?.id == pekerjaan.id,
                                    onClick = { viewModel.pilihPekerjaan(pekerjaan) },
                                    label = { Text(pekerjaan.namaMajikan) },
                                    shape = MaterialTheme.shapes.medium
                                )
                            }

                            // Butang Tambah Baru
                            FilterChip(
                                selected = uiState.isTambahPekerjaanBaru,
                                onClick = { viewModel.pilihPekerjaan(null) },
                                label = { Text("Lain-lain") },
                                leadingIcon = {
                                    Icon(
                                        FeatherPlus,
                                        null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                shape = MaterialTheme.shapes.medium
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Input Nama Majikan (Hanya tunjuk jika tambah baru atau tiada senarai)
                    val pekerjaanDipilih = uiState.pekerjaanDipilih
                    if (uiState.isTambahPekerjaanBaru || uiState.senaraiPekerjaan.isEmpty()) {
                        OutlinedTextField(
                            value = uiState.namaMajikan,
                            onValueChange = viewModel::setNamaMajikan,
                            label = { Text("Nama Majikan Baru") },
                            placeholder = { Text("Contoh: Syarikat ABC Sdn Bhd") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next,
                            ),
                            shape = MaterialTheme.shapes.medium,
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = uiState.noPendaftaran,
                            onValueChange = viewModel::setNoPendaftaran,
                            label = { Text("No. Pendaftaran (Optional)") },
                            placeholder = { Text("Contoh: 123456-A") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Done,
                            ),
                            shape = MaterialTheme.shapes.medium,
                        )
                    } else if (pekerjaanDipilih != null) {
                        // Paparan ringkas majikan yang dipilih
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        pekerjaanDipilih.namaMajikan,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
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

                // ── Section 3: Bulan ──
                SlipSection(title = "Bulan") {
                    BulanGrid(
                        bulanDipilih = uiState.bulanDipilih,
                        onPilihBulan = viewModel::pilihBulan,
                    )
                }

                // ── Section 4: Nilai Gaji ──
                SlipSection(title = "Nilai Gaji") {
                    GajiInputField(
                        label = "Gaji Kasar",
                        value = uiState.gajiKasar,
                        onValueChange = viewModel::setGajiKasar,
                        imeAction = ImeAction.Next,
                        isRequired = true,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GajiInputField(
                        label = "KWSP",
                        value = uiState.kwsp,
                        onValueChange = viewModel::setKwsp,
                        imeAction = ImeAction.Next,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GajiInputField(
                        label = "SOCSO & EIS",
                        value = uiState.socsoEis,
                        onValueChange = viewModel::setSocsoEis,
                        imeAction = ImeAction.Next,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GajiInputField(
                        label = "PCB / Cukai Potongan",
                        value = uiState.pcb,
                        onValueChange = viewModel::setPcb,
                        imeAction = ImeAction.Done,
                    )
                }

                // ── Section 5: Dokumen ──
                SlipSection(title = "Dokumen Slip") {
                    if (uiState.dokumenUri != null) {
                        // Dokumen dah dipilih
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = FeatherFeather,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = uiState.dokumenNama ?: "Dokumen dipilih",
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

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }


    // ── Bottom sheet pilih jenis dokumen ──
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
