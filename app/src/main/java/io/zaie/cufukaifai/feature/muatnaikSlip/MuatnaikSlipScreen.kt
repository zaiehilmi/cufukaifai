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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.zaie.cufukaifai.ui.icons.FeatherChevronLeft
import io.zaie.cufukaifai.ui.icons.FeatherFeather
import io.zaie.cufukaifai.ui.icons.FeatherFilePlus
import io.zaie.cufukaifai.ui.icons.FeatherTrash2

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MuatnaikSlipScreen(
    fromOnboarding: Boolean,
    onBack: () -> Unit,
    onNavigateToPreview: () -> Unit,
    viewModel: MuatnaikSlipViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDokumenSheet by remember { mutableStateOf(false) }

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

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState()),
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
                    text = "Slip Gaji",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {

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
                    OutlinedTextField(
                        value = uiState.namaMajikan,
                        onValueChange = viewModel::setNamaMajikan,
                        label = { Text("Nama Majikan") },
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

                // ── Submit button ──
                Button(
                    onClick = viewModel::terusKePreview,
                    enabled = uiState.isFormValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                ) {
                    Text(
                        text = "Semak & Simpan",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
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

// ── Reusable components ──

@Composable
private fun SlipSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BulanGrid(
    bulanDipilih: BulanEnum?,
    onPilihBulan: (BulanEnum) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BulanEnum.entries.forEach { bulan ->
            val isSelected = bulan == bulanDipilih
            Box(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .clickable { onPilihBulan(bulan) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = bulan.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun GajiInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    imeAction: ImeAction = ImeAction.Next,
    isRequired: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(if (isRequired) "$label *" else label)
        },
        prefix = { Text("RM ") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = imeAction,
        ),
        shape = MaterialTheme.shapes.medium,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DokumenPickerSheet(
    onPickGambar: () -> Unit,
    onPickPdf: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = "Lampirkan Dokumen",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Pilih jenis dokumen yang nak dilampirkan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onPickGambar,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
            ) {
                Text("📷  Gambar dari Galeri")
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onPickPdf,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
            ) {
                Text("📄  Dokumen PDF")
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Batal")
            }
        }
    }
}