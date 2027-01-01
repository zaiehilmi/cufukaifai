package com.zaie.cufukaifai.feature.profil.slipGaji.tambah

import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.R.string.*
import com.zaie.cufukaifai.ui.asString
import com.zaie.cufukaifai.core.domain.model.Pekerjaan
import com.zaie.cufukaifai.core.model.TahunTaksiranModel
import com.zaie.cufukaifai.core.model.enum.Bulan
import com.zaie.cufukaifai.feature.profil.senaraiPekerjaan.components.PekerjaanBottomSheet
import com.zaie.cufukaifai.feature.profil.slipGaji.tambah.components.BulanGrid
import com.zaie.cufukaifai.feature.profil.slipGaji.tambah.components.ImbasSlipGajiPreviewDialog
import com.zaie.cufukaifai.feature.profil.slipGaji.tambah.components.PekerjaanSelector
import com.zaie.cufukaifai.ui.components.AppAmountField
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppLinearWavyProgressIndicator
import com.zaie.cufukaifai.ui.components.AppSnackbarHost
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.components.DiambilDariGambarBadge
import com.zaie.cufukaifai.ui.components.ciptaUriKamera
import com.zaie.cufukaifai.ui.icons.FeatherTrash2
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsReceiptSparklesOutlined
import com.zaie.cufukaifai.ui.icons.HeroiconsPhoto
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import com.zaie.cufukaifai.ui.theme.bottomFade
import com.zaie.cufukaifai.ui.theme.imeViewportPadding
import org.koin.androidx.compose.koinViewModel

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

    var showTambahPekerjaanSheet by remember { mutableStateOf(false) }

    val errorText = uiState.error?.asString()
    LaunchedEffect(errorText) {
        errorText?.let {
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

    TambahSlipGajiContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onPressTerusKePreview = viewModel::terusKePreview,
        onPressPilihTahun = viewModel::pilihTahun,
        onPressPilihPekerjaan = viewModel::pilihPekerjaan,
        onPressTambahPekerjaan = { showTambahPekerjaanSheet = true },
        onPressPilihBulan = viewModel::pilihBulan,
        onGajiKasarChange = viewModel::setGajiKasar,
        onKwspChange = viewModel::setKwsp,
        onSocsoEisChange = viewModel::setSocsoEis,
        onPcbChange = viewModel::setPcb,
        onPressKamera = {
            val uri = ciptaUriKamera(context, prefix = "slip")
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        },
        onPressGaleri = { galleryLauncher.launch("image/*") },
        onPressPdf = { pdfLauncher.launch("application/pdf") },
        onPressClearDokumen = viewModel::clearDokumen,
        onPressBukaPreviewImbas = viewModel::bukaImbasPreview,
    )

    if (uiState.showImbasPreview && uiState.dokumenUri != null) {
        ImbasSlipGajiPreviewDialog(
            dokumenUri = uiState.dokumenUri!!,
            isScanning = uiState.isScanning,
            hasilImbas = uiState.hasilImbasSlip,
            tagAwal = uiState.tagTerakhir,
            mesejImbas = uiState.mesejImbas?.asString(),
            onPressGunakan = viewModel::terapkanHasilTag,
            onDismiss = viewModel::tutupImbasPreview,
        )
    }

    if (showTambahPekerjaanSheet && uiState.tahunDipilih != null) {
        PekerjaanBottomSheet(
            tahunId = uiState.tahunDipilih!!.id,
            onDismiss = { showTambahPekerjaanSheet = false },
            onSuccess = {
                showTambahPekerjaanSheet = false
            }
        )
    }
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
private fun TambahSlipGajiContent(
    uiState: TambahSlipGajiViewModel.UploadSlipUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onPressTerusKePreview: () -> Unit,
    onPressPilihTahun: (TahunTaksiranModel) -> Unit,
    onPressPilihPekerjaan: (Pekerjaan?) -> Unit,
    onPressTambahPekerjaan: () -> Unit,
    onPressPilihBulan: (Bulan) -> Unit,
    onGajiKasarChange: (String) -> Unit,
    onKwspChange: (String) -> Unit,
    onSocsoEisChange: (String) -> Unit,
    onPcbChange: (String) -> Unit,
    onPressKamera: () -> Unit,
    onPressGaleri: () -> Unit,
    onPressPdf: () -> Unit,
    onPressClearDokumen: () -> Unit,
    onPressBukaPreviewImbas: () -> Unit,
) {
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = if (uiState.editSlipId != null) tambah_slip_title_edit() else R.string.slip_title_tambah(),
                onPressNavIcon = onBack,
                isLoading = uiState.isLoading,
                scrollBehavior = topAppBarScrollBehavior
            )
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        bottomBar = {
            AppButton(
                onPress = onPressTerusKePreview,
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imeViewportPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        top = innerPadding.calculateTopPadding() + 20.dp,
                        bottom = innerPadding.calculateBottomPadding() + 24.dp,
                        start = 20.dp,
                        end = 20.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // ── Section 1: Dokumen & Imbas Slip ──
                SlipSection(title = tambah_slip_section_dokumen()) {
                    DokumenSlipSection(
                        dokumenUri = uiState.dokumenUri,
                        existingDokumenUrl = uiState.existingDokumenUrl,
                        dokumenNama = uiState.dokumenNama,
                        isScanning = uiState.isScanning,
                        mesejImbas = uiState.mesejImbas?.asString(),
                        onPressKamera = onPressKamera,
                        onPressGaleri = onPressGaleri,
                        onPressPdf = onPressPdf,
                        onPressClear = onPressClearDokumen,
                        onPressBukaPreview = onPressBukaPreviewImbas,
                    )
                }

                // ── Section 2: Tahun Taksiran ──
                SlipSection(title = tambah_slip_section_tahun()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        uiState.tahunList.forEach { tahun ->
                            FilterChip(
                                selected = uiState.tahunDipilih?.id == tahun.id,
                                onClick = { onPressPilihTahun(tahun) },
                                label = { Text(tahun.tahun.toString(), maxLines = 1) }
                            )
                        }
                    }
                }

                // ── Section 3: Pekerjaan ──
                SlipSection(title = tambah_slip_section_majikan()) {
                    PekerjaanSelector(
                        senaraiPekerjaan = uiState.senaraiPekerjaan,
                        pekerjaanDipilih = uiState.pekerjaanDipilih,
                        onPilihPekerjaan = onPressPilihPekerjaan,
                        onTambahBaru = onPressTambahPekerjaan
                    )
                }

                // ── Section 4: Bulan ──
                SlipSection(title = tambah_slip_section_bulan()) {
                    if ("bulan" in uiState.medanDariGambar) {
                        DiambilDariGambarBadge()
                    }
                    BulanGrid(
                        bulanDipilih = uiState.bulanDipilih,
                        onPilihBulan = onPressPilihBulan,
                    )
                }

                // ── Section 5: Nilai Gaji ──
                SlipSection(title = tambah_slip_section_nilai_gaji()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if ("gajiKasar" in uiState.medanDariGambar) {
                                DiambilDariGambarBadge()
                            }
                            AppAmountField(
                                label = tambah_slip_label_gaji_kasar(),
                                value = uiState.gajiKasar,
                                onValueChange = onGajiKasarChange,
                                imeAction = ImeAction.Next,
                                isRequired = true,
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if ("kwsp" in uiState.medanDariGambar) {
                                DiambilDariGambarBadge()
                            }
                            AppAmountField(
                                label = tambah_slip_label_kwsp(),
                                value = uiState.kwsp,
                                onValueChange = onKwspChange,
                                imeAction = ImeAction.Next,
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if ("socso" in uiState.medanDariGambar) {
                                DiambilDariGambarBadge()
                            }
                            AppAmountField(
                                label = tambah_slip_label_socso_eis(),
                                value = uiState.socsoEis,
                                onValueChange = onSocsoEisChange,
                                imeAction = ImeAction.Next,
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if ("pcb" in uiState.medanDariGambar) {
                                DiambilDariGambarBadge()
                            }
                            AppAmountField(
                                label = tambah_slip_label_pcb(),
                                value = uiState.pcb,
                                onValueChange = onPcbChange,
                                imeAction = ImeAction.Done,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DokumenSlipSection(
    dokumenUri: Uri?,
    existingDokumenUrl: String?,
    dokumenNama: String?,
    isScanning: Boolean,
    mesejImbas: String?,
    onPressKamera: () -> Unit,
    onPressGaleri: () -> Unit,
    onPressPdf: () -> Unit,
    onPressClear: () -> Unit,
    onPressBukaPreview: () -> Unit,
) {
    if (dokumenUri != null || existingDokumenUrl != null) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = HeroiconsPhoto,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (dokumenUri != null) (dokumenNama
                        ?: tambah_slip_text_dokumen_dipilih()) else tambah_slip_text_slip_sedia_ada(),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                IconButton(
                    onClick = onPressClear,
                    modifier = Modifier.size(24.dp),
                ) {
                    Icon(
                        imageVector = FeatherTrash2,
                        contentDescription = tambah_slip_cd_buang_dokumen(),
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            if (isScanning) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AppLinearWavyProgressIndicator(
                        isLoading = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = R.string.slip_imbas_membaca(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            } else if (mesejImbas != null) {
                Text(
                    text = mesejImbas,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (dokumenUri != null && !isScanning) {
                FilledTonalButton(
                    onClick = onPressBukaPreview,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = FluentuiSystemIconsReceiptSparklesOutlined,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(R.string.slip_imbas_btn_semak())
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLarge)
                .border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = MaterialTheme.shapes.extraLarge,
                )
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = FluentuiSystemIconsReceiptSparklesOutlined,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(24.dp),
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = R.string.slip_imbas_prompt(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = R.string.slip_imbas_prompt_desc(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = onPressKamera,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Text(R.string.resit_imbas_btn_kamera(), maxLines = 1)
                }

                OutlinedButton(
                    onClick = onPressGaleri,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Text(R.string.resit_imbas_btn_galeri(), maxLines = 1)
                }

                OutlinedButton(
                    onClick = onPressPdf,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Text(R.string.slip_imbas_btn_pdf(), maxLines = 1)
                }
            }
        }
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

@Preview(name = "Kosong - Light", showBackground = true)
@Preview(name = "Kosong - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TambahSlipGajiEmptyPreview() {
    val contohTahun = (2027 downTo 2023).map { tahun ->
        TahunTaksiranModel(
            id = "tahun-$tahun",
            tahun = tahun,
            tarikhExpire = "30 Apr ${tahun + 1}",
            hariSebelumDeadline = 120,
        )
    }
    CufukaifaiTheme {
        TambahSlipGajiContent(
            uiState = TambahSlipGajiViewModel.UploadSlipUiState(
                tahunList = contohTahun,
                tahunDipilih = contohTahun.first(),
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onPressTerusKePreview = {},
            onPressPilihTahun = {},
            onPressPilihPekerjaan = {},
            onPressTambahPekerjaan = {},
            onPressPilihBulan = {},
            onGajiKasarChange = {},
            onKwspChange = {},
            onSocsoEisChange = {},
            onPcbChange = {},
            onPressKamera = {},
            onPressGaleri = {},
            onPressPdf = {},
            onPressClearDokumen = {},
            onPressBukaPreviewImbas = {},
        )
    }
}

@Preview(name = "Diimbas - Light", showBackground = true)
@Preview(name = "Diimbas - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TambahSlipGajiScannedPreview() {
    CufukaifaiTheme {
        TambahSlipGajiContent(
            uiState = TambahSlipGajiViewModel.UploadSlipUiState(
                bulanDipilih = Bulan.MAR,
                gajiKasar = "6500.00",
                kwsp = "715.00",
                socsoEis = "41.65",
                pcb = "245.50",
                existingDokumenUrl = "https://example.com/slip_mac.pdf",
                medanDariGambar = setOf("bulan", "gajiKasar", "kwsp", "socso", "pcb"),
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onPressTerusKePreview = {},
            onPressPilihTahun = {},
            onPressPilihPekerjaan = {},
            onPressTambahPekerjaan = {},
            onPressPilihBulan = {},
            onGajiKasarChange = {},
            onKwspChange = {},
            onSocsoEisChange = {},
            onPcbChange = {},
            onPressKamera = {},
            onPressGaleri = {},
            onPressPdf = {},
            onPressClearDokumen = {},
            onPressBukaPreviewImbas = {},
        )
    }
}
