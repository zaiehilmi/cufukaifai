package io.zaie.cufukaifai.feature.pelepasan

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.feature.dashboard.ReliefItem
import io.zaie.cufukaifai.feature.pelepasan.components.PelepasanTopBar
import io.zaie.cufukaifai.util.formatRM

// ── Sort options ──

enum class PelepasanSortOption(val label: String) {
    BAKI_TERBANYAK("Baki Terbanyak"),
    PERATUSAN_TINGGI("% Tertinggi"),
    PERATUSAN_RENDAH("% Terendah"),
    NAMA_AZ("Nama A–Z"),
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PelepasanScreen(
    onTapKategori: (String) -> Unit,
    viewModel: PelepasanViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            PelepasanTopBar(
                sortOption = uiState.sortOption,
                setSortOption = viewModel::setSortOption,
                searchQuery = uiState.query,
                onQueryChange = viewModel::setQuery,
                scrollBehavior = scrollBehavior,
                kategoriSize = uiState.flatItems.size
            )
        }, contentColor = MaterialTheme.colorScheme.surface
    ) { innerPadding ->
        if (uiState.isLoading) {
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
                PelepasanCard(
                    item = flatItem.item,
                    groupNama = flatItem.groupNama,
                    onClick = { onTapKategori(flatItem.item.id) },
                )
            }
        }
    }
}

// ── PelepasanCard ──

@Composable
private fun PelepasanCard(
    item: ReliefItem,
    groupNama: String,
    onClick: () -> Unit,
) {
    val motionScheme = MaterialTheme.motionScheme
    val isEmpty = item.jumlahDiguna == 0.0
    val isFull = item.peratusan >= 1f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = motionScheme.defaultSpatialSpec()
            ),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = when {
                isFull -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surfaceContainer
            },
        ),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isFull -> Color.Transparent
                isEmpty -> MaterialTheme.colorScheme.outlineVariant
                else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // ── Top row: nama + group badge ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.nama,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isFull)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    // Group indicator badge
                    SuggestionChip(
                        onClick = {},
                        label = {
                            Text(
                                text = groupNama,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = if (isFull)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            else
                                MaterialTheme.colorScheme.secondaryContainer,
                            labelColor = if (isFull)
                                MaterialTheme.colorScheme.onPrimaryContainer
                            else
                                MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                        border = null,
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Status indicator
                when {
                    isFull -> StatusBadge(
                        text = "✓ Penuh",
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    )

                    isEmpty -> StatusBadge(
                        text = "Kosong",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    )

                    else -> Text(
                        text = "${(item.peratusan * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // Progress bar — hidden kalau kosong
            if (!isEmpty) {
                LinearProgressIndicator(
                    progress = { item.peratusan },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (isFull)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    strokeCap = StrokeCap.Round,
                )
            }

            // ── Bottom row: RM values ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (isEmpty) {
                    Text(
                        text = "Had: ${item.hadMaksimum.formatRM()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    )
                } else {
                    Text(
                        text = "${item.jumlahDiguna.formatRM()} digunakan",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isFull)
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                    Text(
                        text = "baki ${item.baki.formatRM()}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isFull)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
) {
    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
        )
    }
}
