package com.zaie.cufukaifai.feature.acara

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.model.Pemberitahuan
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.core.util.keStringTarikh
import com.zaie.cufukaifai.feature.acara.components.KalendarBulanan
import com.zaie.cufukaifai.feature.acara.tambah.components.TambahAcaraBottomSheet
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.icons.*
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcaraScreen(
    onBack: () -> Unit,
    onNavigateToButiran: (String) -> Unit,
    onNavigateToButiranResit: (String) -> Unit,
    onEditAcara: (String) -> Unit,
    viewModel: AcaraViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var notificationIdToDelete by rememberSaveable { mutableStateOf<String?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }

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

    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = R.string.acara_title(),
                onPressNavIcon = onBack,
                isLoading = uiState.isLoading,
                scrollBehavior = topAppBarScrollBehavior,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text(R.string.acara_btn_tambah()) },
                icon = {
                    Icon(
                        imageVector = FeatherPlus,
                        contentDescription = R.string.acara_btn_tambah()
                    )
                },
                onClick = { showAddSheet = true },
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            KalendarBulanan(
                selectedDate = uiState.selectedDate,
                onDateSelected = viewModel::pilihTarikh,
                events = uiState.eventDots,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = uiState.selectedDate.keStringTarikh(pattern = "d MMMM")
                        .uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = R.string.acara_label_uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    bottom = 100.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.itemsForSelectedDate.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = R.string.acara_kosong(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                } else {
                    items(uiState.itemsForSelectedDate) { item ->
                        when (item) {
                            is Pemberitahuan -> NotificationItem(
                                pemberitahuan = item,
                                onClick = { onNavigateToButiran(item.id) },
                                onDelete = { notificationIdToDelete = item.id },
                                onEdit = { onEditAcara(item.id) },
                                onIngatkanLagi = { viewModel.ingatkanLagi(item.id) }
                            )

                            is Resit -> ReceiptItem(
                                resit = item,
                                onClick = { onNavigateToButiranResit(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        TambahAcaraBottomSheet(
            onDismiss = { showAddSheet = false },
            onSuccess = {
                // Flow should refresh, but if not we might need a refresh call
            }
        )
    }

    if (notificationIdToDelete != null) {
        AlertDialog(
            onDismissRequest = { notificationIdToDelete = null },
            shape = MaterialTheme.shapes.extraLarge,
            title = {
                Text(
                    text = R.string.acara_padam_title(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            },
            text = {
                val tajuk =
                    uiState.data?.notifications?.find { it.id == notificationIdToDelete }?.tajuk
                        ?: R.string.acara_padam_default()
                Text(
                    text = R.string.acara_padam_desc(tajuk),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        notificationIdToDelete?.let { viewModel.padamPemberitahuan(it) }
                        notificationIdToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) { Text(R.string.common_padam()) }
            },
            dismissButton = {
                TextButton(onClick = { notificationIdToDelete = null }) { Text(R.string.common_batal()) }
            },
        )
    }
}

@Composable
fun NotificationItem(
    pemberitahuan: Pemberitahuan,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onIngatkanLagi: () -> Unit,
) {
    var showMenu by remember { mutableStateOf(false) }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        if (pemberitahuan.jenis.name == "DEADLINE") MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary
                    )
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pemberitahuan.tajuk,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = pemberitahuan.subTajuk ?: pemberitahuan.kandungan,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            IconButton(onClick = { showMenu = true }) {
                Icon(
                    imageVector = HeroiconsEllipsisVertical,
                    contentDescription = R.string.common_opsyen(),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(R.string.common_kemaskini()) },
                        onClick = {
                            showMenu = false
                            onEdit()
                        },
                        leadingIcon = { Icon(FeatherEdit2, contentDescription = null) }
                    )
                    DropdownMenuItem(
                        text = { Text(R.string.acara_ingatkan_lagi()) },
                        onClick = {
                            showMenu = false
                            onIngatkanLagi()
                        },
                        leadingIcon = { Icon(HeroiconsBell, contentDescription = null) }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                R.string.common_padam(),
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            showMenu = false
                            onDelete()
                        },
                        leadingIcon = {
                            Icon(
                                FeatherTrash2,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ReceiptItem(
    resit: Resit,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = resit.vendor ?: R.string.resit_label_single(), style = MaterialTheme.typography.titleSmall)
                Text(
                    text = resit.amaun.formatRM(),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
