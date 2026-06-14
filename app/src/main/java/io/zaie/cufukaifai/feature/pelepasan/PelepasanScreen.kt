package io.zaie.cufukaifai.feature.pelepasan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.feature.pelepasan.components.FabItem
import io.zaie.cufukaifai.feature.pelepasan.components.KesimpulanUtamaPelepasanCard
import io.zaie.cufukaifai.feature.pelepasan.components.PelepasanTopBar
import io.zaie.cufukaifai.feature.pelepasan.components.PelepasanUtamaFab
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsReceiptFilled
import io.zaie.cufukaifai.ui.icons.HeroiconsPuzzlePieceFilled
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PelepasanScreen(
    onTapKategori: (String) -> Unit,
    onNavigateToUrusKategori: () -> Unit,
    viewModel: PelepasanViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val listState = rememberLazyListState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column {
                PelepasanTopBar(
                    sortOption = uiState.sortOption,
                    setSortOption = viewModel::setSortOption,
                    searchQuery = uiState.query,
                    onQueryChange = viewModel::setQuery,
                    scrollBehavior = scrollBehavior,
                    kategoriSize = uiState.flatItems.size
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
            PelepasanUtamaFab(
                items = listOf(
                    FabItem(
                        icon = HeroiconsPuzzlePieceFilled,
                        text = "Urus Kategori",
                        onPress = onNavigateToUrusKategori
                    ),
                    FabItem(
                        icon = FluentuiSystemIconsReceiptFilled,
                        text = "Tambah Resit",
                        onPress = {})
                ),
                listState = listState
            )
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
            return@Scaffold
        }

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
            if (uiState.flatItems.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 60.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Tiada kategori dijumpai",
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
        }
    }
}
