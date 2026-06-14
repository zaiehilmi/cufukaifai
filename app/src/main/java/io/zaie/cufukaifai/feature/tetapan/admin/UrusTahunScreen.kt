package io.zaie.cufukaifai.feature.tetapan.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.feature.tetapan.admin.components.TahunCard
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.FeatherPlus
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UrusTahunScreen(
    onBack: () -> Unit,
    viewModel: UrusTahunViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showTambahSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissError()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column {
                AppTopBar(
                    titleText = "Tahun Taksiran",
                    onPressNavIcon = onBack
                )
                Box(
                    modifier = Modifier
                        .height(4.dp)
                        .fillMaxWidth()
                ) {
                    if (!uiState.isLoading) return@Box

                    LinearWavyProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.resetForm(); showTambahSheet = true },
                icon = { Icon(imageVector = FeatherPlus, contentDescription = null) },
                text = { Text("Tambah Tahun") },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            when {
                uiState.isLoading && uiState.tahunList.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        LoadingIndicator()
                    }
                }

                uiState.tahunList.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Tiada tahun taksiran lagi",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            )
                            Text(
                                text = "Tekan + untuk tambah tahun pertama",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 16.dp,
                            bottom = 100.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(items = uiState.tahunList, key = { it.id }) { tahun ->
                            TahunCard(
                                tahun = tahun,
                                onFinalize = { viewModel.finalizeTahun(tahun.id) },
                                onArchive = { viewModel.archiveTahun(tahun.id) },
                                onRevertDraft = { viewModel.revertToDraft(tahun.id) },
                                onDelete = { viewModel.deleteTahun(tahun.id) },
                            )
                        }
                    }
                }
            }
        }
    }


    // ── Tambah tahun bottom sheet ──
    if (showTambahSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showTambahSheet = false },
            sheetState = sheetState,
            shape = MaterialTheme.shapes.extraLarge,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    "Tambah Tahun Taksiran",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Pilih tahun yang ingin ditambah. Tarikh mula, akhir dan tempoh simpanan rekod (expire) akan dikira secara automatik.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.availableYears.forEach { year ->
                        val isSelected = uiState.selectedYear == year
                        val alreadyExists = uiState.tahunList.any { it.tahun == year }

                        FilterChip(
                            selected = isSelected,
                            onClick = { if (!alreadyExists) viewModel.setFormTahun(year) },
                            label = { Text(year.toString()) },
                            enabled = !alreadyExists,
                            shape = MaterialTheme.shapes.medium
                        )
                    }
                }

                if (uiState.selectedYear != null) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InfoRow("Tarikh Mula", uiState.formTarikhMula)
                            InfoRow("Tarikh Akhir", uiState.formTarikhAkhir)
                            InfoRow("Tarikh Expire", uiState.formTarikhExpire)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { showTambahSheet = false }) { Text("Batal") }

                    Spacer(modifier = Modifier.width(8.dp))

                    TextButton(
                        onClick = {
                            viewModel.tambahTahun(onSuccess = {
                                showTambahSheet = false
                            })
                        },
                        enabled = uiState.isFormValid && !uiState.isSubmitting,
                    ) {
                        if (uiState.isSubmitting) LoadingIndicator(modifier = Modifier.size(24.dp))
                        else Text("Tambah")
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}
