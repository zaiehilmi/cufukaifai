package com.zaie.cufukaifai.feature.tetapan.admin

import android.content.res.Configuration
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.util.sekarang
import com.zaie.cufukaifai.core.util.tarikhHariIni
import com.zaie.cufukaifai.feature.tetapan.admin.components.BaruDipadamSection
import com.zaie.cufukaifai.feature.tetapan.admin.components.TahunCard
import com.zaie.cufukaifai.ui.asString
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.icons.FeatherPlus
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import com.zaie.cufukaifai.ui.theme.bottomFade
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.koin.androidx.compose.koinViewModel
import kotlin.time.Duration.Companion.days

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

    val errorText = uiState.error?.asString()
    LaunchedEffect(errorText) {
        errorText?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissError()
        }
    }

    val maklumanText = uiState.mesejMakluman?.asString()
    LaunchedEffect(maklumanText) {
        maklumanText?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissMakluman()
        }
    }

    UrusTahunContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onPressBack = onBack,
        onPressTambah = {
            viewModel.resetForm()
            showTambahSheet = true
        },
        onPressTahun = onNavigateToUrusKategori,
        onPressFinalize = { viewModel.finalizeTahun(it) },
        onPressArchive = { viewModel.archiveTahun(it) },
        onPressRevertDraft = { viewModel.revertToDraft(it) },
        onPressDelete = { viewModel.softDeleteTahun(it) },
        onPressToggleBaruDipadam = viewModel::toggleBaruDipadam,
        onPressPulihkan = { viewModel.pulihkanTahun(it) },
        onPressPadamKekal = { viewModel.padamKekalTahun(it) },
    )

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
                            val alreadyExists = uiState.tahunList.any { it.tahun == year } ||
                                uiState.tahunDipadamList.any { it.tahun == year }

                            FilterChip(
                                selected = isSelected,
                                onClick = { if (!alreadyExists) viewModel.setFormTahun(year) },
                                label = { Text(year.toString()) },
                                enabled = !alreadyExists,
                                shape = MaterialTheme.shapes.large
                            )
                        }
                    }

                    if (uiState.tahunDipadamList.isNotEmpty()) {
                        val senaraiDipadamText = uiState.tahunDipadamList
                            .map { it.tahun }
                            .sortedDescending()
                            .joinToString(", ")
                        Text(
                            text = R.string.admin_tahun_sheet_nota_dipadam(senaraiDipadamText),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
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
                    val context = LocalContext.current
                    val addedMsg = { tahun: Int ->
                        context.getString(R.string.admin_tahun_added, tahun)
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UrusTahunContent(
    uiState: UrusTahunUiState,
    snackbarHostState: SnackbarHostState,
    onPressBack: () -> Unit,
    onPressTambah: () -> Unit,
    onPressTahun: (String) -> Unit,
    onPressFinalize: (String) -> Unit,
    onPressArchive: (String) -> Unit,
    onPressRevertDraft: (String) -> Unit,
    onPressDelete: (TahunTaksiran) -> Unit,
    onPressToggleBaruDipadam: () -> Unit,
    onPressPulihkan: (TahunTaksiran) -> Unit,
    onPressPadamKekal: (TahunTaksiran) -> Unit,
) {
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = R.string.tambah_slip_section_tahun(),
                onPressNavIcon = onPressBack,
                isLoading = uiState.isLoading,
                scrollBehavior = topAppBarScrollBehavior,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onPressTambah,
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
        val semuaKosong = uiState.tahunList.isEmpty() && uiState.tahunDipadamList.isEmpty()

        when {
            uiState.isLoading && semuaKosong -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    LoadingIndicator()
                }
            }

            semuaKosong -> {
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
                    if (uiState.tahunList.isEmpty()) {
                        item(key = "aktif_kosong") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.extraLarge,
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                ),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = R.string.admin_tahun_aktif_empty_title(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = R.string.admin_tahun_aktif_empty_hint(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    )
                                }
                            }
                        }
                    } else {
                        items(items = uiState.tahunList, key = { it.id }) { tahun ->
                            TahunCard(
                                tahun = tahun,
                                onFinalize = { onPressFinalize(tahun.id) },
                                onArchive = { onPressArchive(tahun.id) },
                                onRevertDraft = { onPressRevertDraft(tahun.id) },
                                onDelete = { onPressDelete(tahun) },
                                onPress = { onPressTahun(tahun.id) },
                            )
                        }
                    }

                    if (uiState.tahunDipadamList.isNotEmpty()) {
                        item(key = "baru_dipadam") {
                            Spacer(modifier = Modifier.height(6.dp))
                            BaruDipadamSection(
                                items = uiState.tahunDipadamList,
                                isExpanded = uiState.isBaruDipadamExpanded,
                                sedangProsesId = uiState.sedangProsesId,
                                onPressToggle = onPressToggleBaruDipadam,
                                onPressPulihkan = onPressPulihkan,
                                onPressPadamKekal = onPressPadamKekal,
                            )
                        }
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

@Preview(name = "Normal + Baru Dipadam - Light", showBackground = true)
@Preview(
    name = "Normal + Baru Dipadam - Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun UrusTahunContentNormalPreview() {
    val now = sekarang()
    val state = UrusTahunUiState(
        tahunList = listOf(
            TahunTaksiran(
                id = "t-2026",
                tahun = 2026,
                tarikhMula = LocalDate(2026, 1, 1),
                tarikhAkhir = LocalDate(2026, 12, 31),
                tarikhExpire = LocalDate(2033, 12, 31),
                status = TahunStatus.DRAFT,
                createdAt = now,
            ),
            TahunTaksiran(
                id = "t-2025",
                tahun = 2025,
                tarikhMula = LocalDate(2025, 1, 1),
                tarikhAkhir = LocalDate(2025, 12, 31),
                tarikhExpire = LocalDate(2032, 12, 31),
                status = TahunStatus.FINALIZED,
                createdAt = now,
            ),
        ),
        tahunDipadamList = listOf(
            TahunTaksiran(
                id = "d-2024",
                tahun = 2024,
                tarikhMula = LocalDate(2024, 1, 1),
                tarikhAkhir = LocalDate(2024, 12, 31),
                tarikhExpire = LocalDate(2031, 12, 31),
                status = TahunStatus.DRAFT,
                createdAt = now,
                deletedAt = now - 5.days,
            ),
        ),
        isBaruDipadamExpanded = true,
    )
    CufukaifaiTheme {
        UrusTahunContent(
            uiState = state,
            snackbarHostState = remember { SnackbarHostState() },
            onPressBack = {},
            onPressTambah = {},
            onPressTahun = {},
            onPressFinalize = {},
            onPressArchive = {},
            onPressRevertDraft = {},
            onPressDelete = {},
            onPressToggleBaruDipadam = {},
            onPressPulihkan = {},
            onPressPadamKekal = {},
        )
    }
}

@Preview(name = "Aktif Kosong + Baru Dipadam - Light", showBackground = true)
@Preview(
    name = "Aktif Kosong + Baru Dipadam - Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun UrusTahunContentOnlyDeletedPreview() {
    val now = sekarang()
    val state = UrusTahunUiState(
        tahunList = emptyList(),
        tahunDipadamList = listOf(
            TahunTaksiran(
                id = "d-2026",
                tahun = 2026,
                tarikhMula = LocalDate(2026, 1, 1),
                tarikhAkhir = LocalDate(2026, 12, 31),
                tarikhExpire = LocalDate(2033, 12, 31),
                status = TahunStatus.DRAFT,
                createdAt = now,
                deletedAt = now - 2.days,
            ),
        ),
        isBaruDipadamExpanded = true,
    )
    CufukaifaiTheme {
        UrusTahunContent(
            uiState = state,
            snackbarHostState = remember { SnackbarHostState() },
            onPressBack = {},
            onPressTambah = {},
            onPressTahun = {},
            onPressFinalize = {},
            onPressArchive = {},
            onPressRevertDraft = {},
            onPressDelete = {},
            onPressToggleBaruDipadam = {},
            onPressPulihkan = {},
            onPressPadamKekal = {},
        )
    }
}

@Preview(name = "Kosong - Light", showBackground = true)
@Preview(name = "Kosong - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun UrusTahunContentEmptyPreview() {
    CufukaifaiTheme {
        UrusTahunContent(
            uiState = UrusTahunUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onPressBack = {},
            onPressTambah = {},
            onPressTahun = {},
            onPressFinalize = {},
            onPressArchive = {},
            onPressRevertDraft = {},
            onPressDelete = {},
            onPressToggleBaruDipadam = {},
            onPressPulihkan = {},
            onPressPadamKekal = {},
        )
    }
}

@Preview(name = "Loading - Light", showBackground = true)
@Preview(name = "Loading - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun UrusTahunContentLoadingPreview() {
    CufukaifaiTheme {
        UrusTahunContent(
            uiState = UrusTahunUiState(isLoading = true),
            snackbarHostState = remember { SnackbarHostState() },
            onPressBack = {},
            onPressTambah = {},
            onPressTahun = {},
            onPressFinalize = {},
            onPressArchive = {},
            onPressRevertDraft = {},
            onPressDelete = {},
            onPressToggleBaruDipadam = {},
            onPressPulihkan = {},
            onPressPadamKekal = {},
        )
    }
}
