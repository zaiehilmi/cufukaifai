package io.zaie.cufukaifai.feature.tetapan.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import io.zaie.cufukaifai.core.domain.model.TahunTaksiran
import io.zaie.cufukaifai.ui.icons.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UrusTahunScreen(
    onBack: () -> Unit,
    viewModel: UrusTahunViewModel = hiltViewModel(),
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

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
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
                        text = "Tahun Taksiran",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }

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
                                bottom = 100.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
//                            items(uiState.tahunList, key = { it.id }) { tahun ->
//                                TahunCard(
//                                    tahun = tahun,
//                                    onFinalize = {
////                                        viewModel.finalizeTahun(tahun.id)
//                                        print("finalize")
//                                                 },
//                                    onArchive = { viewModel.archiveTahun(tahun.id) },
//                                    onRevertDraft = { viewModel.revertToDraft(tahun.id) },
//                                    onDelete = { viewModel.deleteTahun(tahun.id) },
//                                )
//                            }
                        }
                    }
                }
            }

            ExtendedFloatingActionButton(
                onClick = { viewModel.resetForm(); showTambahSheet = true },
                icon = { Icon(imageVector = FeatherPlus, contentDescription = null) },
                text = { Text("Tambah Tahun") },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 20.dp, bottom = 24.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 80.dp),
            )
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

@Composable
private fun TahunCard(
    tahun: TahunTaksiran,
    onFinalize: () -> Unit,
    onArchive: () -> Unit,
    onRevertDraft: () -> Unit,
    onDelete: () -> Unit,
) {
    var showMenu by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var showFinalizeDialog by rememberSaveable { mutableStateOf(false) }

    val statusColor = when (tahun.status) {
        TahunStatus.DRAFT -> MaterialTheme.colorScheme.tertiary
        TahunStatus.FINALIZED -> MaterialTheme.colorScheme.primary
        TahunStatus.ARCHIVED -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    }

    val statusContentColor = when (tahun.status) {
        TahunStatus.DRAFT -> MaterialTheme.colorScheme.onTertiaryContainer
        TahunStatus.FINALIZED -> MaterialTheme.colorScheme.onPrimaryContainer
        TahunStatus.ARCHIVED -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
//            containerColor = if (tahun.isFinalized) MaterialTheme.colorScheme.primaryContainer
//            else MaterialTheme.colorScheme.surfaceVariant,
        ),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Status icon
            Icon(
                imageVector = when (tahun.status) {
                    TahunStatus.DRAFT -> FluentuiSystemIconsDocumentEdit
                    TahunStatus.FINALIZED -> FluentuiSystemIconsDocumentLock
                    TahunStatus.ARCHIVED -> FluentuiSystemIconsDocumentBriefcase
                },
                contentDescription = null,
                tint = statusContentColor,
                modifier = Modifier.size(24.dp),
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = tahun.tahun.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
//                        color = if (tahun.isFinalized) MaterialTheme.colorScheme.onPrimaryContainer
//                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Box(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.extraLarge)
                            .background(statusColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            tahun.status.name,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
//                    "${tahun.tarikhMula} – ${tahun.tarikhAkhir}",
                    "20 Jun 2021 - 19 Jun 2022",
                    style = MaterialTheme.typography.bodySmall,
//                    color = if (tahun.isFinalized) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
//                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                )
                Text(
//                    "Expire: ${tahun.tarikhExpire}",
                    "15 April 2026",
                    style = MaterialTheme.typography.labelSmall,
//                    color = if (tahun.isFinalized) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f)
//                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                )
            }

            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        HeroiconsEllipsisVertical, contentDescription = "Pilihan",
//                        tint = if (tahun.isFinalized) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f)
//                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    when (tahun.status) {
                        TahunStatus.DRAFT -> {
                            DropdownMenuItem(
                                text = { Text("Finalisasikan") },
                                onClick = { showMenu = false; showFinalizeDialog = true })
                            DropdownMenuItem(text = {
                                Text(
                                    "Padam",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }, onClick = { showMenu = false; showDeleteDialog = true })
                        }

                        TahunStatus.FINALIZED -> {
                            DropdownMenuItem(
                                text = { Text("Arkibkan") },
                                onClick = { showMenu = false; onArchive() })
                            DropdownMenuItem(
                                text = { Text("Kembali ke Draf") },
                                onClick = { showMenu = false; onRevertDraft() })
                        }

                        TahunStatus.ARCHIVED -> {
                            DropdownMenuItem(
                                text = { Text("Kembali ke Draf") },
                                onClick = { showMenu = false; onRevertDraft() })
                        }
                    }
                }
            }
        }
    }

    if (showFinalizeDialog) {
        AlertDialog(
            onDismissRequest = { showFinalizeDialog = false },
            shape = MaterialTheme.shapes.extraLarge,
            title = { Text("Finalisasikan Tahun ${tahun.tahun}?", fontWeight = FontWeight.Bold) },
            text = { Text("Tahun ${tahun.tahun} akan ditandakan sebagai finalisasi. Kategori pelepasan tidak boleh diubah selepas ini.") },
            confirmButton = {
                TextButton(onClick = {
                    showFinalizeDialog = false; onFinalize()
                }) { Text("Finalisasi") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showFinalizeDialog = false
                }) { Text("Batal") }
            },
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            shape = MaterialTheme.shapes.extraLarge,
            title = { Text("Padam Tahun ${tahun.tahun}?", fontWeight = FontWeight.Bold) },
            text = { Text("Semua data berkaitan tahun ${tahun.tahun} termasuk kategori dan resit akan turut dipadam.") },
            confirmButton = {
                TextButton(
                    onClick = { showDeleteDialog = false; onDelete() },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text("Padam") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                }) { Text("Batal") }
            },
        )
    }
}
