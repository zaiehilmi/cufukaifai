package io.zaie.cufukaifai.feature.tetapan.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.feature.tetapan.admin.components.TahunCard
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.FeatherPlus
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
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
            AppTopBar(
                titleText = "Tahun Taksiran",
                onPressNavIcon = onBack
            )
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
                uiState.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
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

                OutlinedTextField(
                    value = uiState.formTahun, onValueChange = viewModel::setFormTahun,
                    label = { Text("Tahun *") }, placeholder = { Text("2025") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    shape = MaterialTheme.shapes.medium,
                )
                OutlinedTextField(
                    value = uiState.formTarikhMula, onValueChange = viewModel::setFormTarikhMula,
                    label = { Text("Tarikh Mula *") }, placeholder = { Text("2025-01-01") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    shape = MaterialTheme.shapes.medium,
                )
                OutlinedTextField(
                    value = uiState.formTarikhAkhir, onValueChange = viewModel::setFormTarikhAkhir,
                    label = { Text("Tarikh Akhir *") }, placeholder = { Text("2025-12-31") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    shape = MaterialTheme.shapes.medium,
                )
                OutlinedTextField(
                    value = uiState.formTarikhExpire,
                    onValueChange = viewModel::setFormTarikhExpire,
                    label = { Text("Tarikh Expire (Deadline e-BE) *") },
                    placeholder = { Text("2026-04-30") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    shape = MaterialTheme.shapes.medium,
                )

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
                        if (uiState.isSubmitting) CircularProgressIndicator(
                            modifier = Modifier.size(
                                16.dp
                            ), strokeWidth = 2.dp
                        )
                        else Text("Tambah")
                    }
                }
            }
        }
    }
}
