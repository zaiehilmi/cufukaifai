package com.zaie.cufukaifai.feature.tetapan.admin

import androidx.compose.foundation.clickable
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
import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.model.TahunTaksiranModel
import com.zaie.cufukaifai.feature.dashboard.components.PilihTahunBar
import com.zaie.cufukaifai.feature.tetapan.admin.components.KategoriCard
import com.zaie.cufukaifai.feature.tetapan.admin.components.RebatCard
import com.zaie.cufukaifai.feature.tetapan.admin.components.TambahKategoriSheet
import com.zaie.cufukaifai.feature.tetapan.admin.components.TambahRebatSheet
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.icons.FeatherPlus
import com.zaie.cufukaifai.ui.icons.HeroiconsAdjustmentsHorizontal
import com.zaie.cufukaifai.ui.icons.HeroiconsBars2
import com.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UrusKategoriScreen(
    onBack: () -> Unit,
    onUrusTahun: () -> Unit,
    viewModel: UrusKategoriViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Pelepasan", "Rebat")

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

    var showTambahSheet by rememberSaveable { mutableStateOf(false) }
    var editingKategori by remember { mutableStateOf<KategoriPelepasan?>(null) }
    var editingRebat by remember { mutableStateOf<KategoriRebat?>(null) }
    var showCopyDialog by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    val filteredKategori = when (uiState.filterAktif) {
        true -> uiState.kategoriList.filter { it.aktif }
        false -> uiState.kategoriList.filter { !it.aktif }
        null -> uiState.kategoriList
    }.sortedBy { it.susunan }

    val filteredRebat = when (uiState.filterAktif) {
        true -> uiState.rebatList.filter { it.aktif }
        false -> uiState.rebatList.filter { !it.aktif }
        null -> uiState.rebatList
    }.sortedBy { it.susunan }

    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            Column {
                AppTopBar(
                    titleText = "Urus Kategori",
                    onPressNavIcon = onBack,
                    isLoading = uiState.isLoading || uiState.updatingIds.isNotEmpty(),
                    scrollBehavior = topAppBarScrollBehavior,
                )
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    divider = {}
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) }
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingKategori = null
                    editingRebat = null
                    showTambahSheet = true
                },
                icon = { Icon(imageVector = FeatherPlus, contentDescription = null) },
                text = { Text(if (selectedTab == 0) "Tambah Kategori" else "Tambah Rebat") },
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
        },
        contentColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            state = listState,
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                bottom = 100.dp,
                top = 8.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // ── Pemilihan Tahun ──
            item {
                Text(
                    text = "Tahun Taksiran",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(8.dp))

                val modelList = uiState.tahunList.map {
                    TahunTaksiranModel(it.id, it.tahun, it.tarikhExpire.toString(), 0)
                }
                val selectedModel =
                    uiState.tahunList.find { it.id == uiState.selectedTahunId }?.let {
                        TahunTaksiranModel(it.id, it.tahun, it.tarikhExpire.toString(), 0)
                    }

                PilihTahunBar(
                    tahunList = modelList,
                    tahunAktif = selectedModel,
                    onTahunSelected = { viewModel.pilihTahun(it.id) },
                    onUrusTahun = onUrusTahun
                )
            }

            // ── Filter chips ──
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = uiState.filterAktif == null,
                        onClick = { viewModel.setFilterAktif(null) },
                        label = { Text("Semua") },
                        shape = MaterialTheme.shapes.extraLarge,
                    )
                    FilterChip(
                        selected = uiState.filterAktif == true,
                        onClick = { viewModel.setFilterAktif(true) },
                        label = { Text("Aktif") },
                        shape = MaterialTheme.shapes.extraLarge,
                    )
                    FilterChip(
                        selected = uiState.filterAktif == false,
                        onClick = { viewModel.setFilterAktif(false) },
                        label = { Text("Tidak Aktif") },
                        shape = MaterialTheme.shapes.extraLarge,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            // ── Info & Salin ──
            item {
                val currentListSize =
                    if (selectedTab == 0) filteredKategori.size else filteredRebat.size
                val currentTotalListSize =
                    if (selectedTab == 0) uiState.kategoriList.size else uiState.rebatList.size

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$currentListSize item untuk tahun ${uiState.tahunList.find { it.id == uiState.selectedTahunId }?.tahun ?: ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )

                    if (currentTotalListSize == 0 && uiState.tahunList.size > 1) {
                        TextButton(
                            onClick = { showCopyDialog = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(
                                imageVector = HeroiconsAdjustmentsHorizontal,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Salin dari tahun lain",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            // ── List ──
            if (selectedTab == 0) {
                items(
                    items = filteredKategori,
                    key = { it.id },
                ) { kategori ->
                    KategoriCard(
                        kategori = kategori,
                        onToggleAktif = { viewModel.toggleAktif(kategori) },
                        onDelete = { viewModel.padamKategori(kategori.id) },
                        onEdit = {
                            editingKategori = kategori
                            showTambahSheet = true
                        },
                        isEnabled = kategori.id !in uiState.updatingIds
                    )
                }
            } else {
                items(
                    items = filteredRebat,
                    key = { it.id },
                ) { rebat ->
                    RebatCard(
                        rebat = rebat,
                        onToggleAktif = { viewModel.toggleAktifRebat(rebat) },
                        onDelete = { viewModel.padamRebat(rebat.id) },
                        onEdit = {
                            editingRebat = rebat
                            showTambahSheet = true
                        },
                        isEnabled = rebat.id !in uiState.updatingIds
                    )
                }
            }
        }
    }

    if (showTambahSheet) {
        if (selectedTab == 0) {
            val kodSediaAda = uiState.sejarahKategori.keys
                .filter { it.uppercase() != "SOCSO" }
                .toList()
                .sorted()
            TambahKategoriSheet(
                onDismiss = {
                    showTambahSheet = false
                    editingKategori = null
                },
                kategoriToEdit = editingKategori,
                kodSediaAda = kodSediaAda,
                sejarahKategori = uiState.sejarahKategori,
                onSimpan = { nama, kod, had, deskripsi, contohItem, isAutoClaim ->
                    if (editingKategori == null) {
                        viewModel.tambahKategori(
                            nama,
                            kod,
                            had,
                            deskripsi,
                            contohItem,
                            isAutoClaim
                        )
                    } else {
                        viewModel.kemaskiniKategori(
                            editingKategori!!.copy(
                                nama = nama,
                                kod = kod,
                                hadMaksimum = had,
                                deskripsiRingkas = deskripsi,
                                contohItem = contohItem,
                                isAutoClaim = isAutoClaim
                            )
                        )
                    }
                }
            )
        } else {
            TambahRebatSheet(
                onDismiss = {
                    showTambahSheet = false
                    editingRebat = null
                },
                rebatToEdit = editingRebat,
                onSimpan = { nama, deskripsi ->
                    if (editingRebat == null) {
                        viewModel.tambahRebat(nama, deskripsi)
                    } else {
                        viewModel.kemaskiniRebat(
                            editingRebat!!.copy(
                                nama = nama,
                                deskripsiRingkas = deskripsi
                            )
                        )
                    }
                }
            )
        }
    }

    if (showCopyDialog) {
        val tahunLain = uiState.tahunList.filter { it.id != uiState.selectedTahunId }
        AlertDialog(
            onDismissRequest = { showCopyDialog = false },
            shape = MaterialTheme.shapes.extraLarge,
            title = {
                Text(
                    text = "Salin Kategori",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text("Pilih tahun asal untuk disalin ke tahun ${uiState.tahunList.find { it.id == uiState.selectedTahunId }?.tahun}:")
                    Spacer(modifier = Modifier.height(16.dp))
                    tahunLain.forEach { tahun ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.salinKategoriDariTahun(tahun.id)
                                    showCopyDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = HeroiconsBars2,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Tahun ${tahun.tahun}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showCopyDialog = false }) { Text("Batal") }
            }
        )
    }
}
