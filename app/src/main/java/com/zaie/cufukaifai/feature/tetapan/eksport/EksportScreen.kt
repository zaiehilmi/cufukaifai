package com.zaie.cufukaifai.feature.tetapan.eksport

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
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
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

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

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = R.string.tetapan_menu_eksport(),
                onPressNavIcon = onBack,
                isLoading = uiState.isExporting,
                scrollBehavior = topAppBarScrollBehavior,
            )
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        bottomBar = {
            AppButton(
                onPress = {
                    viewModel.mulakanEksport(label = binaLabelEksport(context))
                },
                enabled = !uiState.isLoading && !uiState.isExporting && uiState.tahunDipilih != null,
                isLoading = uiState.isExporting,
                positionedAtBottom = true,
            ) {
                Icon(
                    imageVector = uiState.formatDipilih.icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                val formatLabel = uiState.formatDipilih.labelText()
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
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = R.string.eksport_desc(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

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
                                onClick = { viewModel.setTahun(tahun) },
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
                            onClick = { viewModel.setFormat(format) },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}
