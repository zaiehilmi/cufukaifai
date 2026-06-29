package io.zaie.cufukaifai.feature.profil.slipGaji


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.core.model.enum.Bulan
import io.zaie.cufukaifai.feature.profil.slipGaji.components.SlipDashboardCard
import io.zaie.cufukaifai.feature.profil.slipGaji.components.SlipGajiCard
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.components.TextHeaderSection
import io.zaie.cufukaifai.ui.icons.FeatherPlus
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsBookCoinsOutlined
import io.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

// Model ringkas untuk display
data class SlipGajiDisplay(
    val id: String,
    val namaMajikan: String,
    val bulan: String,
    val tahun: Int,
    val gajiKasar: Double,
    val adaDokumen: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SenaraiSlipScreen(
    onBack: () -> Unit,
    onTambahSlip: () -> Unit,
    onNavigateToButiran: (String) -> Unit,
    viewModel: SenaraiSlipViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = viewModel.scrollIndex,
        initialFirstVisibleItemScrollOffset = viewModel.scrollOffset
    )

    DisposableEffect(Unit) {
        onDispose {
            viewModel.scrollIndex = listState.firstVisibleItemIndex
            viewModel.scrollOffset = listState.firstVisibleItemScrollOffset
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    val slipDisplayList = uiState.senaraiSlip.map { slip ->
        val pekerjaan = uiState.senaraiPekerjaan.find { it.id == slip.pekerjaanId }
        val namaBulan = Bulan.entries.find { it.nilai == slip.bulan }?.label ?: "Bulan"

        SlipGajiDisplay(
            id = slip.id,
            namaMajikan = pekerjaan?.namaMajikan ?: "Majikan Tidak Diketahui",
            bulan = namaBulan,
            tahun = uiState.tahunDipilih?.tahun ?: 0,
            gajiKasar = slip.gajiKasar,
            adaDokumen = !slip.dokumenUrl.isNullOrBlank()
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = "Slip Gaji",
                onPressNavIcon = onBack,
                isLoading = uiState.isLoading,
                scrollBehavior = topAppBarScrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onTambahSlip,
                icon = {
                    Icon(
                        imageVector = FeatherPlus,
                        contentDescription = null,
                    )
                },
                text = { Text("Tambah Slip") },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = innerPadding.calculateTopPadding() + 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // ── Tahun filter ──
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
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
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (uiState.senaraiSlip.isNotEmpty()) {
                item {
                    SlipDashboardCard(
                        summary = uiState.summary,
                        tahun = uiState.tahunDipilih?.tahun ?: 0
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    TextHeaderSection(title = "SENARAI SLIP")
                }
            }

            // ── Empty state ──
            if (!uiState.isLoading && slipDisplayList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = FluentuiSystemIconsBookCoinsOutlined,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                            )
                            Text(
                                text = "Tiada slip gaji untuk tahun ini",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                    alpha = 0.5f
                                ),
                            )
                        }
                    }
                }
            }

            // ── Slip list ──
            items(
                items = slipDisplayList,
                key = { it.id },
            ) { slip ->
                SlipGajiCard(
                    slip = slip,
                    onPress = { onNavigateToButiran(slip.id) }
                )
            }
        }
    }
}
