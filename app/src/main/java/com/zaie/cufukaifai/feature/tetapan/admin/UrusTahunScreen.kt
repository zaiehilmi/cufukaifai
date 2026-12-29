package com.zaie.cufukaifai.feature.tetapan.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.util.tarikhHariIni
import com.zaie.cufukaifai.feature.tetapan.admin.components.TahunCard
import com.zaie.cufukaifai.ui.asString
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.icons.FeatherPlus
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.bottomFade
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UrusTahunScreen(
    onBack: () -> Unit,
    onNavigateToUrusKategori: (String) -> Unit,
    viewModel: UrusTahunViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showTambahSheet by rememberSaveable { mutableStateOf(false) }
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val errorText = uiState.error?.asString()
    LaunchedEffect(errorText) {
        errorText?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissError()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = R.string.tambah_slip_section_tahun(),
                onPressNavIcon = onBack,
                isLoading = uiState.isLoading,
                scrollBehavior = topAppBarScrollBehavior,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.resetForm(); showTambahSheet = true },
                icon = { Icon(imageVector = FeatherPlus, contentDescription = null) },
                text = { Text(R.string.admin_btn_tambah_tahun()) },
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        when {
            uiState.isLoading && uiState.tahunList.isEmpty() -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    LoadingIndicator()
                }
            }

            uiState.tahunList.isEmpty() -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = R.string.admin_tahun_empty_title(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        )
                        Text(
                            text = R.string.admin_tahun_empty_hint(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = innerPadding.calculateTopPadding() + 16.dp,
                        bottom = innerPadding.calculateBottomPadding() + 100.dp,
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
                            onPress = { onNavigateToUrusKategori(tahun.id) },
                        )
                    }
                }
            }
        }
    }


    // ── Tambah tahun bottom sheet ──
    if (showTambahSheet) {
        val sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        )
        ModalBottomSheet(
            onDismissRequest = { showTambahSheet = false },
            sheetState = sheetState,
            shape = MaterialTheme.shapes.extraLarge,
        ) {
            val motionScheme = MaterialTheme.motionScheme
            val tahunSemasa = remember { tarikhHariIni().year }
            val adalahTahunDepan = (uiState.selectedYear ?: 0) > tahunSemasa
            var lastFutureYear by remember {
                mutableStateOf(uiState.selectedYear?.takeIf { it > tahunSemasa })
            }
            LaunchedEffect(uiState.selectedYear) {
                val dipilih = uiState.selectedYear
                if (dipilih != null && dipilih > tahunSemasa) {
                    lastFutureYear = dipilih
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        R.string.dashboard_btn_tambah_tahun(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        R.string.admin_tahun_sheet_desc(),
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
                                shape = MaterialTheme.shapes.large
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = uiState.selectedYear != null,
                    enter = fadeIn(animationSpec = motionScheme.defaultEffectsSpec()) +
                        expandVertically(
                            animationSpec = motionScheme.defaultSpatialSpec(),
                            expandFrom = Alignment.Top,
                        ),
                    exit = fadeOut(animationSpec = motionScheme.fastEffectsSpec()) +
                        shrinkVertically(
                            animationSpec = motionScheme.defaultSpatialSpec(),
                            shrinkTowards = Alignment.Top,
                        ),
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                InfoRow(R.string.admin_tarikh_mula(), uiState.formTarikhMula)
                                InfoRow(R.string.admin_tarikh_akhir(), uiState.formTarikhAkhir)
                                InfoRow(R.string.admin_tarikh_expire(), uiState.formTarikhExpire)
                            }
                            val tahunCatatan = if (adalahTahunDepan) uiState.selectedYear else lastFutureYear
                            AnimatedVisibility(
                                visible = adalahTahunDepan,
                                enter = fadeIn(animationSpec = motionScheme.defaultEffectsSpec()) +
                                    expandVertically(
                                        animationSpec = motionScheme.defaultSpatialSpec(),
                                        expandFrom = Alignment.Top,
                                    ),
                                exit = fadeOut(animationSpec = motionScheme.fastEffectsSpec()) +
                                    shrinkVertically(
                                        animationSpec = motionScheme.defaultSpatialSpec(),
                                        shrinkTowards = Alignment.Top,
                                    ),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    )
                                    Text(
                                        text = R.string.admin_tahun_depan_nota(tahunCatatan?.toString().orEmpty()),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    val addedMsg = androidx.compose.ui.platform.LocalContext.current.let { ctx ->
                        { tahun: Int -> ctx.getString(R.string.admin_tahun_added, tahun) }
                    }
                    val urusLabel = R.string.dashboard_btn_urus_kategori()
                    TextButton(onClick = { showTambahSheet = false }) { Text(R.string.common_batal()) }

                    Spacer(modifier = Modifier.width(8.dp))

                    TextButton(
                        onClick = {
                            viewModel.tambahTahun(onSuccess = { tahunBaru ->
                                showTambahSheet = false
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = addedMsg(tahunBaru.tahun),
                                        actionLabel = urusLabel,
                                        duration = SnackbarDuration.Long,
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        onNavigateToUrusKategori(tahunBaru.id)
                                    }
                                }
                            })
                        },
                        enabled = uiState.isFormValid && !uiState.isSubmitting,
                    ) {
                        if (uiState.isSubmitting) LoadingIndicator(modifier = Modifier.size(24.dp))
                        else Text(R.string.common_tambah())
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
