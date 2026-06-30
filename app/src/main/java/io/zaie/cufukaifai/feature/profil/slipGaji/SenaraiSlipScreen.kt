package io.zaie.cufukaifai.feature.profil.slipGaji

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.feature.profil.slipGaji.components.SlipGajiGrid
import io.zaie.cufukaifai.feature.profil.slipGaji.components.SlipMiniDashboard
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.FeatherPlus
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsBookCoinsOutlined
import org.koin.androidx.compose.koinViewModel

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalFoundationApi::class
)
@Composable
fun SenaraiSlipScreen(
    onBack: () -> Unit,
    onTambahSlip: (String?) -> Unit,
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

    val currentVisibleYearData by remember {
        derivedStateOf {
            val firstVisibleItemIndex = listState.firstVisibleItemIndex
            // Setiap tahun ada 3 item: Header (0), Dashboard (1), Grid (2)
            val yearIndex = firstVisibleItemIndex / 3
            uiState.senaraiTahunData.getOrNull(yearIndex)
        }
    }

    val currentVisibleYear = currentVisibleYearData?.tahun?.tahun?.toString()

    DisposableEffect(Unit) {
        onDispose {
            viewModel.scrollIndex = listState.firstVisibleItemIndex
            viewModel.scrollOffset = listState.firstVisibleItemScrollOffset
        }
    }

    // Scroll to current year on first load
    LaunchedEffect(uiState.isLoading, uiState.senaraiTahunData) {
        if (!uiState.isLoading && uiState.senaraiTahunData.isNotEmpty() && viewModel.scrollIndex == 0) {
            val targetYearId = uiState.tahunAktif?.id
            val yearIndex = uiState.senaraiTahunData.indexOfFirst { it.tahun.id == targetYearId }
            if (yearIndex >= 0) {
                listState.scrollToItem(yearIndex * 3)
            }
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
//            .bottomFade(80.dp),
        topBar = {
            AppTopBar(
                titleText = if (currentVisibleYear != null) "Slip Gaji $currentVisibleYear" else "Slip Gaji",
                onPressNavIcon = onBack,
                isLoading = uiState.isLoading,
                scrollBehavior = topAppBarScrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    onTambahSlip(currentVisibleYearData?.tahun?.id)
                },
                icon = {
                    Icon(
                        imageVector = FeatherPlus,
                        contentDescription = null,
                    )
                },
                text = { Text("Tambah Slip") },
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 88.dp
            ),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            if (!uiState.isLoading && uiState.senaraiTahunData.isEmpty()) {
                item {
                    EmptyState()
                }
            }

            uiState.senaraiTahunData.forEach { yearData ->
                item(key = "header_${yearData.tahun.id}") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = yearData.tahun.tahun.toString(),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            letterSpacing = (-1).sp
                        )
                    }
                }

                item(key = "dashboard_${yearData.tahun.id}") {
                    SlipMiniDashboard(
                        summary = yearData.summary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                item(key = "grid_${yearData.tahun.id}") {
                    SlipGajiGrid(
                        slips = yearData.slips,
                        pekerjaanList = uiState.senaraiPekerjaan,
                        onPressSlip = onNavigateToButiran,
                        tahunDipilih = yearData.tahun.tahun,
                        modifier = Modifier.padding(bottom = 32.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 80.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = FluentuiSystemIconsBookCoinsOutlined,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f),
            )
            Text(
                text = "Tiada rekod slip gaji",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            )
        }
    }
}
