package com.zaie.cufukaifai.feature.pelepasan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.zaie.cufukaifai.feature.pelepasan.components.KesimpulanUtamaPelepasanCard
import com.zaie.cufukaifai.feature.pelepasan.components.KesimpulanUtamaRebatCard
import com.zaie.cufukaifai.feature.pelepasan.components.PelepasanTopBar
import com.zaie.cufukaifai.feature.pelepasan.tambahResit.components.TambahResitBottomSheet
import com.zaie.cufukaifai.ui.components.KategoriTidakBerkaitanSection
import com.zaie.cufukaifai.ui.components.NotisTahunBelumBermulaCard
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsReceiptFilled
import com.zaie.cufukaifai.ui.invoke
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PelepasanScreen(
    onTapKategori: (String) -> Unit,
    onTapRebat: (String) -> Unit,
    onNavigateToUrusKategori: () -> Unit,
    viewModel: PelepasanViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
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

    var showAddResitSheet by rememberSaveable { mutableStateOf(false) }

    var lastSortOption by rememberSaveable { mutableStateOf(uiState.sortOption) }
    var lastQuery by rememberSaveable { mutableStateOf(uiState.query) }

    // Bawa user ke atas HANYA bila tukar sorting atau buat carian secara manual
    LaunchedEffect(uiState.sortOption, uiState.query) {
        if (uiState.sortOption != lastSortOption || uiState.query != lastQuery) {
            if (uiState.flatItems.isNotEmpty()) {
                listState.animateScrollToItem(0)
            }
            lastSortOption = uiState.sortOption
            lastQuery = uiState.query
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            PelepasanTopBar(
                uiState = uiState,
                onQueryChange = viewModel::setQuery,
                onSortOptionChange = viewModel::setSortOption,
                onTapKategori = onTapKategori,
                onTapRebat = onTapRebat,
                onNavigateToUrusKategori = onNavigateToUrusKategori,
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = {
            if (!uiState.tahunBelumBermula) {
                val isFabExtended by remember {
                    derivedStateOf { listState.firstVisibleItemIndex == 0 || !listState.canScrollForward }
                }

                ExtendedFloatingActionButton(
                    onClick = { showAddResitSheet = true },
                    expanded = isFabExtended,
                    icon = { Icon(FluentuiSystemIconsReceiptFilled, contentDescription = null) },
                    text = { Text(R.string.pelepasan_btn_tambah_resit()) },
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
        }
    ) { innerPadding ->
        if (uiState.isLoading && uiState.flatItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                LoadingIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    bottom = 100.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                state = listState
            ) {
                if (uiState.tahunBelumBermula && uiState.tahun != null) {
                    item {
                        NotisTahunBelumBermulaCard(tahun = uiState.tahun!!)
                    }
                }

                if (uiState.flatItems.isEmpty() && uiState.filteredTidakBerkaitan.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 60.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = R.string.pelepasan_empty_kategori(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            )
                        }
                    }
                }

                items(
                    items = uiState.flatItems,
                    key = { it.item.id },
                ) { flatItem ->
                    KesimpulanUtamaPelepasanCard(
                        item = flatItem.item,
                        namaKumpulan = flatItem.groupNama,
                        onPress = { onTapKategori(flatItem.item.id) },
                    )
                }

                if (uiState.filteredRebat.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                        HorizontalDivider(
                            modifier = Modifier.padding(bottom = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        Text(
                            text = R.string.dashboard_rebat_cukai(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    items(
                        items = uiState.filteredRebat,
                        key = { "rebat_${it.id}" }
                    ) { item ->
                        KesimpulanUtamaRebatCard(
                            item = item,
                            onPress = { onTapRebat(item.id) }
                        )
                    }
                }

                if (uiState.filteredTidakBerkaitan.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        KategoriTidakBerkaitanSection(
                            items = uiState.filteredTidakBerkaitan,
                            isExpanded = uiState.isTidakBerkaitanExpanded,
                            onPressToggle = viewModel::toggleTidakBerkaitan,
                            onPressItem = { onTapKategori(it.id) },
                        )
                    }
                }
            }
        }
    }

    if (showAddResitSheet) {
        TambahResitBottomSheet(
            kategoriId = null,
            onDismiss = { showAddResitSheet = false },
            onNavigateToTambahKategori = onNavigateToUrusKategori,
            onSuccess = {
                // Refresh automatik
            }
        )
    }
}
