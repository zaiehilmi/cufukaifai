package io.zaie.cufukaifai.feature.pelepasan.components

import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.core.domain.model.KategoriRebat
import io.zaie.cufukaifai.core.model.enum.PelepasanSortOption
import io.zaie.cufukaifai.core.util.formatKod
import io.zaie.cufukaifai.feature.pelepasan.PelepasanUiState
import io.zaie.cufukaifai.ui.components.AppLinearWavyProgressIndicator
import io.zaie.cufukaifai.ui.icons.FeatherX
import io.zaie.cufukaifai.ui.icons.HeroiconsAdjustmentsHorizontal
import io.zaie.cufukaifai.ui.icons.HeroiconsMagnifyingGlass

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PreviewComponent() {
    PelepasanTopBar(
        sortOption = PelepasanSortOption.BAKI_TERBANYAK,
        onNavigateToUrusKategori = {}
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PelepasanTopBar(
    modifier: Modifier = Modifier,
    sortOption: PelepasanSortOption,
    setSortOption: (PelepasanSortOption) -> Unit = {},
    searchQuery: String = "",
    onQueryChange: (String) -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
    kategoriSize: Int = 0,
    isLoading: Boolean = false,
    tahun: Int? = null,
    flatItems: List<PelepasanUiState.FlatItem> = emptyList(),
    filteredRebat: List<KategoriRebat> = emptyList(),
    onTapKategori: (String) -> Unit = {},
    onTapRebat: (String) -> Unit = {},
    onNavigateToUrusKategori: () -> Unit = {},
) {
    var searchActive by rememberSaveable { mutableStateOf(false) }

    val searchBarHorizontalPadding by animateDpAsState(
        targetValue = if (searchActive) 0.dp else 20.dp,
        label = "SearchBarHorizontalPadding"
    )
    val searchBarBottomPadding by animateDpAsState(
        targetValue = if (searchActive) 0.dp else 8.dp,
        label = "SearchBarBottomPadding"
    )
    val searchBarCornerRadius by animateDpAsState(
        targetValue = if (searchActive) 0.dp else 32.dp,
        label = "SearchBarCornerRadius"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        AnimatedVisibility(
            visible = !searchActive,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            PelepasanHeader(
                tahun = tahun,
                scrollBehavior = scrollBehavior,
                onNavigateToUrusKategori = onNavigateToUrusKategori
            )
        }

        SearchBar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = searchBarHorizontalPadding)
                .padding(bottom = searchBarBottomPadding),
            inputField = {
                PelepasanSearchField(
                    searchQuery = searchQuery,
                    onQueryChange = onQueryChange,
                    searchActive = searchActive,
                    onSearchActiveChange = { searchActive = it }
                )
            },
            expanded = searchActive,
            onExpandedChange = { searchActive = it },
            shape = RoundedCornerShape(searchBarCornerRadius),
            colors = SearchBarDefaults.colors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
        ) {
            PelepasanSearchContent(
                searchQuery = searchQuery,
                flatItems = flatItems,
                filteredRebat = filteredRebat,
                onTapKategori = {
                    onTapKategori(it)
                    searchActive = false
                },
                onTapRebat = {
                    onTapRebat(it)
                    searchActive = false
                }
            )
        }

        AnimatedVisibility(
            visible = !searchActive,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            PelepasanFooter(
                kategoriSize = kategoriSize,
                sortOption = sortOption,
                setSortOption = setSortOption
            )
        }

        AppLinearWavyProgressIndicator(isLoading = isLoading)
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
                text = if (tahun != null) "Pelepasan $tahun" else "Pelepasan",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
        ),
        actions = {
            IconButton(onClick = onNavigateToUrusKategori) {
                Icon(
                    imageVector = HeroiconsAdjustmentsHorizontal,
                    contentDescription = "Urus Kategori",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PelepasanSearchField(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    searchActive: Boolean,
    onSearchActiveChange: (Boolean) -> Unit
) {
    SearchBarDefaults.InputField(
        query = searchQuery,
        onQueryChange = onQueryChange,
        onSearch = { onSearchActiveChange(false) },
        expanded = searchActive,
        onExpandedChange = onSearchActiveChange,
        placeholder = {
            Text(
                "Cari nama atau kod pelepasan...",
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
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = FeatherX,
                        contentDescription = "Padam",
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
                text = "Cari kod atau nama pelepasan",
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
                    headlineContent = { Text("Tiada hasil dijumpai untuk \"$searchQuery\"") },
                    supportingContent = { Text("Cuba gunakan kata kunci berbeza") },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                )
            }
        }

        items(flatItems, key = { it.item.id }) { flatItem ->
            ListItem(
                headlineContent = {
                    Text(
                        text = flatItem.item.nama,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                supportingContent = {
                    Text(
                        text = "${flatItem.item.kod.formatKod()} • ${flatItem.groupNama}",
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                modifier = Modifier.clickable { onTapKategori(flatItem.item.id) }
            )
        }

        if (filteredRebat.isNotEmpty()) {
            item {
                Text(
                    text = "Rebat Cukai",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            items(filteredRebat, key = { "rebat_${it.id}" }) { rebat ->
                ListItem(
                    headlineContent = {
                        Text(
                            text = rebat.nama,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    supportingContent = {
                        Text(
                            text = "Rebat Cukai",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { onTapRebat(rebat.id) }
                )
            }
        }
    }
}

@Composable
private fun PelepasanFooter(
    kategoriSize: Int,
    sortOption: PelepasanSortOption,
    setSortOption: (PelepasanSortOption) -> Unit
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
            text = "$kategoriSize kategori",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
        Box {
            Text(
                text = sortOption.label,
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
                                text = option.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (option == sortOption)
                                    FontWeight.Bold else FontWeight.Normal,
                                color = if (option == sortOption)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurface,
                            )
                        },
                        onClick = {
                            setSortOption(option)
                            showSortMenu = false
                        },
                    )
                }
            }
        }
    }
}
