package com.zaie.cufukaifai.feature.tetapan.eksport

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.util.sekarang
import kotlinx.datetime.LocalDate
import com.zaie.cufukaifai.feature.tetapan.eksport.components.EksportFormatCard
import com.zaie.cufukaifai.ui.asString
import com.zaie.cufukaifai.ui.binaLabelEksport
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppLinearWavyProgressIndicator
import com.zaie.cufukaifai.ui.components.AppSection
import com.zaie.cufukaifai.ui.components.AppSnackbarHost
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentCsv
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentPdf
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsFolderZip
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import com.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

enum class EksportFormat(val label: String, val icon: ImageVector) {
    PDF("PDF", FluentuiSystemIconsDocumentPdf),
    CSV("CSV", FluentuiSystemIconsDocumentCsv),
    ZIP("ZIP", FluentuiSystemIconsFolderZip),
}

@Composable
fun EksportFormat.labelText(): String = when (this) {
    EksportFormat.PDF -> "PDF"
    EksportFormat.CSV -> "CSV"
    EksportFormat.ZIP -> R.string.eksport_format_zip()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EksportScreen(
    onBack: () -> Unit,
    viewModel: EksportViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val ralatText = uiState.ralat?.asString()
    LaunchedEffect(ralatText) {
        ralatText?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearRalat()
        }
    }

    LaunchedEffect(uiState.hasilEksport) {
        val hasil = uiState.hasilEksport ?: return@LaunchedEffect
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            hasil.fail,
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = hasil.mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, hasil.fail.nameWithoutExtension)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(
                shareIntent,
                context.getString(R.string.eksport_chooser_title, hasil.fail.name),
            )
        )
        val mesej = if (hasil.bilFailLampiran > 0) {
            context.getString(R.string.eksport_success_zip, hasil.bilFailLampiran)
        } else {
            context.getString(R.string.eksport_success_file, hasil.fail.name)
        }
        snackbarHostState.showSnackbar(mesej)
        viewModel.selesaiKongsi()
    }

    EksportContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onPressBack = onBack,
        onSelectTahun = viewModel::setTahun,
        onSelectFormat = viewModel::setFormat,
        onPressEksport = {
            viewModel.mulakanEksport(label = binaLabelEksport(context))
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EksportContent(
    uiState: EksportUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onPressBack: () -> Unit,
    onSelectTahun: (TahunTaksiran) -> Unit,
    onSelectFormat: (EksportFormat) -> Unit,
    onPressEksport: () -> Unit,
) {
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val formatLabel = uiState.formatDipilih.labelText()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = R.string.tetapan_menu_eksport(),
                onPressNavIcon = onPressBack,
                isLoading = uiState.isExporting,
                scrollBehavior = topAppBarScrollBehavior,
            )
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        bottomBar = {
            AppButton(
                onPress = onPressEksport,
                enabled = !uiState.isLoading && !uiState.isExporting && uiState.tahunDipilih != null,
                isLoading = uiState.isExporting,
                positionedAtBottom = true,
            ) {
                Icon(
                    imageVector = uiState.formatDipilih.icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (uiState.isExporting) {
                        R.string.eksport_btn_generating(formatLabel)
                    } else {
                        R.string.eksport_btn_export(formatLabel, uiState.tahunDipilih?.tahun?.toString().orEmpty())
                    },
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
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
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EksportArkibLottie(
                    modifier = Modifier.size(140.dp),
                    speed = 0.85f,
                )
                Text(
                    text = R.string.eksport_desc(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }

            // ── Pilih Tahun ──
            AppSection(title = R.string.tambah_slip_section_tahun()) {
                if (uiState.isLoading && uiState.tahunList.isEmpty()) {
                    AppLinearWavyProgressIndicator(
                        isLoading = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.tahunList.forEach { tahun ->
                            FilterChip(
                                selected = tahun == uiState.tahunDipilih,
                                onClick = { onSelectTahun(tahun) },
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
            AppSection(title = R.string.eksport_section_format()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EksportFormat.entries.forEach { format ->
                        EksportFormatCard(
                            format = format,
                            isSelected = format == uiState.formatDipilih,
                            onClick = { onSelectFormat(format) },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }

    if (uiState.isExporting) {
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
            ),
        ) {
            EksportProgressDialogContent(formatLabel = formatLabel)
        }
    }
}

@Composable
private fun EksportArkibLottie(
    modifier: Modifier = Modifier,
    speed: Float = 1f,
    iterations: Int = 1,
) {
    val isInspectionMode = LocalInspectionMode.current
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.lottie_eksport_arkib)
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = !isInspectionMode,
        iterations = iterations,
        speed = speed,
    )

    LottieAnimation(
        composition = composition,
        progress = { if (isInspectionMode) 1f else progress },
        contentScale = ContentScale.Fit,
        modifier = modifier,
    )
}

@Composable
private fun EksportProgressDialogContent(
    formatLabel: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            EksportArkibLottie(
                modifier = Modifier.size(156.dp),
                speed = 1.35f,
                iterations = LottieConstants.IterateForever,
            )
            Text(
                text = R.string.eksport_btn_generating(formatLabel),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            AppLinearWavyProgressIndicator(
                isLoading = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )
        }
    }
}

@Preview(name = "Eksport - Light", showBackground = true)
@Preview(name = "Eksport - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EksportScreenPreview() {
    val kini = sekarang()
    val tahun2027 = TahunTaksiran(
        id = "1",
        tahun = 2027,
        tarikhMula = LocalDate(2027, 1, 1),
        tarikhAkhir = LocalDate(2027, 12, 31),
        tarikhExpire = LocalDate(2034, 12, 31),
        status = TahunStatus.DRAFT,
        createdAt = kini,
    )
    val tahun2026 = TahunTaksiran(
        id = "2",
        tahun = 2026,
        tarikhMula = LocalDate(2026, 1, 1),
        tarikhAkhir = LocalDate(2026, 12, 31),
        tarikhExpire = LocalDate(2033, 12, 31),
        status = TahunStatus.FINALIZED,
        createdAt = kini,
    )
    CufukaifaiTheme {
        EksportContent(
            uiState = EksportUiState(
                isLoading = false,
                tahunList = listOf(tahun2027, tahun2026),
                tahunDipilih = tahun2027,
                formatDipilih = EksportFormat.ZIP,
            ),
            onPressBack = {},
            onSelectTahun = {},
            onSelectFormat = {},
            onPressEksport = {},
        )
    }
}

@Preview(name = "Eksport Dialog - Light", showBackground = true)
@Preview(name = "Eksport Dialog - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EksportProgressDialogPreview() {
    CufukaifaiTheme {
        Surface {
            EksportProgressDialogContent(
                formatLabel = EksportFormat.ZIP.labelText(),
                modifier = Modifier.padding(24.dp),
            )
        }
    }
}
