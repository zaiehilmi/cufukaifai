package com.zaie.cufukaifai.feature.pelepasan.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.model.enum.PelepasanSortOption
import com.zaie.cufukaifai.core.util.formatKod
import com.zaie.cufukaifai.feature.pelepasan.PelepasanUiState
import com.zaie.cufukaifai.ui.components.AppLinearWavyProgressIndicator
import com.zaie.cufukaifai.ui.icons.FeatherX
import com.zaie.cufukaifai.ui.icons.HeroiconsAdjustmentsHorizontal
import com.zaie.cufukaifai.ui.icons.HeroiconsMagnifyingGlass
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.labelRes
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PreviewComponent() {
    PelepasanTopBar(
        uiState = PelepasanUiState(
            sortOption = PelepasanSortOption.BAKI_TERBANYAK,
        ),
        onQueryChange = {},
        onSortOptionChange = {},
        onTapKategori = {},
        onTapRebat = {},
        onNavigateToUrusKategori = {}
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PelepasanTopBar(
    uiState: PelepasanUiState,
    onQueryChange: (String) -> Unit,
    onSortOptionChange: (PelepasanSortOption) -> Unit,
    onTapKategori: (String) -> Unit,
    onTapRebat: (String) -> Unit,
    onNavigateToUrusKategori: () -> Unit,
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    val searchBarState = rememberSearchBarState()
    val textFieldState = rememberTextFieldState(initialText = uiState.query)
    val currentQuery by rememberUpdatedState(uiState.query)
    val coroutineScope = rememberCoroutineScope()
    val searchBarColors = SearchBarDefaults.colors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
    )
    val searchBarShape = RoundedCornerShape(32.dp)

    LaunchedEffect(uiState.query) {
        if (textFieldState.text.toString() != uiState.query) {
            textFieldState.setTextAndPlaceCursorAtEnd(uiState.query)
        }
    }

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }
            .drop(1)
            .collect { text ->
                if (text != currentQuery) {
                    onQueryChange(text)
                }
            }
    }

    val inputField = @Composable {
        PelepasanSearchField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            onSearch = {
                coroutineScope.launch { searchBarState.animateToCollapsed() }
            },
            onClear = {
                textFieldState.clearText()
                onQueryChange("")
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        PelepasanHeader(
            tahun = uiState.tahun,
            scrollBehavior = scrollBehavior,
            onNavigateToUrusKategori = onNavigateToUrusKategori
        )

        SearchBar(
            state = searchBarState,
            inputField = inputField,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 8.dp),
            shape = searchBarShape,
            colors = searchBarColors,
        )

        PelepasanFooter(
            kategoriSize = uiState.flatItems.size,
            tidakBerkaitanSize = uiState.kategoriTidakBerkaitan.size,
            sortOption = uiState.sortOption,
            onSortOptionChange = onSortOptionChange
        )

        AppLinearWavyProgressIndicator(isLoading = uiState.isLoading)
    }

    ExpandedFullScreenSearchBar(
        state = searchBarState,
        inputField = inputField,
        collapsedShape = searchBarShape,
        colors = searchBarColors,
    ) {
        PelepasanSearchContent(
            searchQuery = textFieldState.text.toString(),
            flatItems = uiState.semuaHasilCarian,
            filteredRebat = uiState.filteredRebat,
            onTapKategori = {
                onTapKategori(it)
                coroutineScope.launch { searchBarState.animateToCollapsed() }
            },
            onTapRebat = {
                onTapRebat(it)
                coroutineScope.launch { searchBarState.animateToCollapsed() }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PelepasanHeader(
    tahun: Int?,
    scrollBehavior: TopAppBarScrollBehavior?,
    onNavigateToUrusKategori: () -> Unit
) {
    TopAppBar(
        scrollBehavior = scrollBehavior,
        title = {
            Text(
                text = if (tahun != null) R.string.pelepasan_title_tahun(tahun) else R.string.pelepasan_title_short(),
                style = MaterialTheme.typography.headlineSmallEmphasized,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
        ),
        actions = {
            IconButton(
                onClick = onNavigateToUrusKategori,
                shapes = IconButtonDefaults.shapes(),
            ) {
                Icon(
                    imageVector = HeroiconsAdjustmentsHorizontal,
                    contentDescription = R.string.dashboard_btn_urus_kategori(),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PelepasanSearchField(
    textFieldState: TextFieldState,
    searchBarState: SearchBarState,
    onSearch: (String) -> Unit,
    onClear: () -> Unit,
) {
    SearchBarDefaults.InputField(
        textFieldState = textFieldState,
        searchBarState = searchBarState,
        onSearch = onSearch,
        placeholder = {
            Text(
                R.string.pelepasan_search_placeholder(),
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        },
        leadingIcon = {
            Icon(
                imageVector = HeroiconsMagnifyingGlass,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        },
        trailingIcon = {
            if (textFieldState.text.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = FeatherX,
                        contentDescription = R.string.pelepasan_cd_padam(),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }
    )
}

@Composable
private fun PelepasanSearchContent(
    searchQuery: String,
    flatItems: List<PelepasanUiState.FlatItem>,
    filteredRebat: List<KategoriRebat>,
    onTapKategori: (String) -> Unit,
    onTapRebat: (String) -> Unit
) {
    if (searchQuery.isBlank()) {
        PelepasanSearchEmptyState()
    } else {
        PelepasanSearchResultsList(
            searchQuery = searchQuery,
            flatItems = flatItems,
            filteredRebat = filteredRebat,
            onTapKategori = onTapKategori,
            onTapRebat = onTapRebat
        )
    }
}

@Composable
private fun PelepasanSearchEmptyState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 100.dp)
        ) {
            Icon(
                imageVector = HeroiconsMagnifyingGlass,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = R.string.pelepasan_search_empty(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun PelepasanSearchResultsList(
    searchQuery: String,
    flatItems: List<PelepasanUiState.FlatItem>,
    filteredRebat: List<KategoriRebat>,
    onTapKategori: (String) -> Unit,
    onTapRebat: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
    ) {
        if (flatItems.isEmpty() && filteredRebat.isEmpty()) {
            item {
                ListItem(
                    supportingContent = { Text(R.string.pelepasan_search_no_result_hint()) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                ) {
                    Text(R.string.pelepasan_search_no_result(searchQuery))
                }
            }
        }

        items(flatItems, key = { it.item.id }) { flatItem ->
            ListItem(
                supportingContent = {
                    val labelKod = flatItem.item.kod.formatKod()
                    val teksSokongan = flatItem.item.sebabTidakBerkaitan?.let { sebab ->
                        "$labelKod · $sebab"
                    } ?: labelKod
                    Text(
                        text = teksSokongan,
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                modifier = Modifier.clickable { onTapKategori(flatItem.item.id) }
            ) {
                Text(
                    text = flatItem.item.nama,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (filteredRebat.isNotEmpty()) {
            item {
                Text(
                    text = R.string.dashboard_rebat_cukai(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            items(filteredRebat, key = { "rebat_${it.id}" }) { rebat ->
                ListItem(
                    supportingContent = {
                        Text(
                            text = R.string.dashboard_rebat_cukai(),
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { onTapRebat(rebat.id) }
                ) {
                    Text(
                        text = rebat.nama,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PelepasanFooter(
    kategoriSize: Int,
    tidakBerkaitanSize: Int,
    sortOption: PelepasanSortOption,
    onSortOptionChange: (PelepasanSortOption) -> Unit
) {
    var showSortMenu by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (tidakBerkaitanSize > 0) {
                R.string.pelepasan_footer_count_excluded(kategoriSize, tidakBerkaitanSize)
            } else {
                R.string.pelepasan_footer_count(kategoriSize)
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
        Box {
            Text(
                text = sortOption.labelRes()(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { showSortMenu = true }
            )
            DropdownMenu(
                expanded = showSortMenu,
                onDismissRequest = { showSortMenu = false },
                shape = MaterialTheme.shapes.extraLarge,
            ) {
                PelepasanSortOption.entries.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option.labelRes()(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (option == sortOption)
                                    FontWeight.SemiBold else FontWeight.Normal,
                                color = if (option == sortOption)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurface,
                            )
                        },
                        onClick = {
                            onSortOptionChange(option)
                            showSortMenu = false
                        },
                    )
                }
            }
        }
    }
}
