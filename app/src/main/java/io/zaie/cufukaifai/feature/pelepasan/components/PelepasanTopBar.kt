package io.zaie.cufukaifai.feature.pelepasan.components

import androidx.compose.foundation.layout.*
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
import io.zaie.cufukaifai.core.model.enum.PelepasanSortOption
import io.zaie.cufukaifai.ui.components.AppLinearWavyProgressIndicator
import io.zaie.cufukaifai.ui.icons.HeroiconsAdjustmentsHorizontal
import io.zaie.cufukaifai.ui.icons.HeroiconsMagnifyingGlass

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PreviewComponent() {
    PelepasanTopBar(
        sortOption = PelepasanSortOption.BAKI_TERBANYAK,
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
) {
    var showSortMenu by rememberSaveable { mutableStateOf(false) }
    var searchActive by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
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
                Box {
                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(
                            imageVector = HeroiconsAdjustmentsHorizontal,
                            contentDescription = "Susun",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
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
        )

        SearchBar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 8.dp),
            inputField = {
                SearchBarDefaults.InputField(
                    query = searchQuery,
                    onQueryChange = onQueryChange,
                    onSearch = { searchActive = false },
                    expanded = searchActive,
                    onExpandedChange = { searchActive = it },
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
                )
            },
            expanded = searchActive,
            onExpandedChange = { searchActive = it },
            shape = MaterialTheme.shapes.extraLarge,
            colors = SearchBarDefaults.colors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
        ) {}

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
            Text(
                text = sortOption.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        AppLinearWavyProgressIndicator(isLoading = isLoading)
    }
}
