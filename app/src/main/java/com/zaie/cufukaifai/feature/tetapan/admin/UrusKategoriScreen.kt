package com.zaie.cufukaifai.feature.tetapan.admin

import android.content.res.Configuration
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.model.TahunTaksiranModel
import com.zaie.cufukaifai.feature.dashboard.components.PilihTahunBar
import com.zaie.cufukaifai.feature.tetapan.admin.components.KategoriCard
import com.zaie.cufukaifai.feature.tetapan.admin.components.RebatCard
import com.zaie.cufukaifai.feature.tetapan.admin.components.SalinKategoriSheet
import com.zaie.cufukaifai.feature.tetapan.admin.components.TambahKategoriSheet
import com.zaie.cufukaifai.feature.tetapan.admin.components.TambahRebatSheet
import com.zaie.cufukaifai.ui.asString
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.icons.FeatherPlus
import com.zaie.cufukaifai.ui.icons.HeroiconsAdjustmentsHorizontal
import com.zaie.cufukaifai.ui.icons.HeroiconsPuzzlePieceOutlined
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import com.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UrusKategoriScreen(
    onBack: () -> Unit,
    onUrusTahun: () -> Unit,
    initialTahunId: String? = null,
    viewModel: UrusKategoriViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(R.string.admin_tab_pelepasan(), R.string.admin_tab_rebat())

    LaunchedEffect(initialTahunId) {
        if (initialTahunId != null) {
            viewModel.setTahunAwal(initialTahunId)
        }
    }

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
    val snackbarHostState = remember { SnackbarHostState() }
    val tahunDipilih = uiState.tahunList.find { it.id == uiState.selectedTahunId }

    val errorText = uiState.error?.asString()
    LaunchedEffect(errorText) {
        errorText?.let {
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
                    titleText = R.string.dashboard_btn_urus_kategori(),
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
                text = { Text(if (selectedTab == 0) R.string.admin_btn_tambah_kategori() else R.string.admin_btn_tambah_rebat()) },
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
                    text = R.string.tambah_slip_section_tahun(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(8.dp))

                val modelList = uiState.tahunList.map { TahunTaksiranModel.fromDomain(it) }
                val selectedModel =
                    uiState.tahunList.find { it.id == uiState.selectedTahunId }?.let {
                        TahunTaksiranModel.fromDomain(it)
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
                        label = { Text(R.string.admin_filter_semua()) },
                        shape = MaterialTheme.shapes.extraLarge,
                    )
                    FilterChip(
                        selected = uiState.filterAktif == true,
                        onClick = { viewModel.setFilterAktif(true) },
                        label = { Text(R.string.admin_filter_aktif()) },
                        shape = MaterialTheme.shapes.extraLarge,
                    )
                    FilterChip(
                        selected = uiState.filterAktif == false,
                        onClick = { viewModel.setFilterAktif(false) },
                        label = { Text(R.string.admin_filter_tidak_aktif()) },
                        shape = MaterialTheme.shapes.extraLarge,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            // ── Info & Salin ──
            item {
                val currentListSize =
                    if (selectedTab == 0) filteredKategori.size else filteredRebat.size

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = R.string.admin_item_count(currentListSize, tahunDipilih?.tahun?.toString().orEmpty()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )

                    if (uiState.tahunList.size > 1 && tahunDipilih?.status == TahunStatus.DRAFT) {
                        TextButton(
                            onClick = { viewModel.bukaSheetSalin() },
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
                                R.string.admin_btn_salin_dari(),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            // ── List / Guided Empty State ──
            if (selectedTab == 0) {
                if (!uiState.isLoading && uiState.kategoriList.isEmpty() && uiState.filterAktif == null && tahunDipilih != null) {
                    item(key = "empty_pelepasan") {
                        KadKategoriKosong(
                            tahun = tahunDipilih.tahun,
                            adalahRebat = false,
                            adalahDraft = tahunDipilih.status == TahunStatus.DRAFT,
                            adaTahunLain = uiState.tahunList.size > 1,
                            onPressSalin = viewModel::bukaSheetSalin,
                            onPressTambah = {
                                editingKategori = null
                                editingRebat = null
                                showTambahSheet = true
                            },
                        )
                    }
                } else {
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
                }
            } else {
                if (!uiState.isLoading && uiState.rebatList.isEmpty() && uiState.filterAktif == null && tahunDipilih != null) {
                    item(key = "empty_rebat") {
                        KadKategoriKosong(
                            tahun = tahunDipilih.tahun,
                            adalahRebat = true,
                            adalahDraft = tahunDipilih.status == TahunStatus.DRAFT,
                            adaTahunLain = uiState.tahunList.size > 1,
                            onPressSalin = viewModel::bukaSheetSalin,
                            onPressTambah = {
                                editingKategori = null
                                editingRebat = null
                                showTambahSheet = true
                            },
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

    if (uiState.salinState.showSheet) {
        val tahunLain = uiState.tahunList.filter { it.id != uiState.selectedTahunId }
        val sediaAdaKatKeys = remember(uiState.kategoriList) {
            uiState.kategoriList.map { it.kunciSalin() }.toSet()
        }
        val sediaAdaRebatKeys = remember(uiState.rebatList) {
            uiState.rebatList.map { it.kunciSalin() }.toSet()
        }
        SalinKategoriSheet(
            tahunSasaran = tahunDipilih?.tahun,
            senaraiTahunSumber = tahunLain,
            salinState = uiState.salinState,
            sediaAdaKatKeys = sediaAdaKatKeys,
            sediaAdaRebatKeys = sediaAdaRebatKeys,
            onDismiss = viewModel::tutupSheetSalin,
            onPilihTahunSumber = viewModel::pilihTahunSumberSalin,
            onTogolKategori = viewModel::togolPilihanSalinKategori,
            onTogolRebat = viewModel::togolPilihanSalinRebat,
            onPressPilihSemua = viewModel::togolPilihSemuaSalin,
            onPressSahkan = viewModel::sahkanSalinPilihan,
        )
    }
}

@Composable
private fun KadKategoriKosong(
    tahun: Int,
    adalahRebat: Boolean,
    adalahDraft: Boolean,
    adaTahunLain: Boolean,
    onPressSalin: () -> Unit,
    onPressTambah: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val labelJenis = if (adalahRebat) R.string.admin_jenis_rebat() else R.string.admin_jenis_kategori()
    val labelTambah = if (adalahRebat) R.string.admin_btn_tambah_rebat() else R.string.admin_btn_tambah_kategori()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = HeroiconsPuzzlePieceOutlined,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
            )
            Text(
                text = R.string.admin_empty_title(labelJenis, tahun),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (adaTahunLain) {
                    R.string.admin_empty_desc_copy()
                } else {
                    R.string.admin_empty_desc_first(labelJenis)
                },
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (adalahDraft) {
                Spacer(modifier = Modifier.height(4.dp))
                if (adaTahunLain) {
                    Button(
                        onClick = onPressSalin,
                        shape = MaterialTheme.shapes.extraLarge,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(R.string.admin_btn_salin_tahun_lain())
                    }
                    OutlinedButton(
                        onClick = onPressTambah,
                        shape = MaterialTheme.shapes.extraLarge,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(R.string.admin_btn_tambah_manual())
                    }
                } else {
                    Button(
                        onClick = onPressTambah,
                        shape = MaterialTheme.shapes.extraLarge,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(labelTambah)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun KadKategoriKosongPreview() {
    CufukaifaiTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                KadKategoriKosong(
                    tahun = 2027,
                    adalahRebat = false,
                    adalahDraft = true,
                    adaTahunLain = true,
                    onPressSalin = {},
                    onPressTambah = {},
                )
                KadKategoriKosong(
                    tahun = 2026,
                    adalahRebat = false,
                    adalahDraft = true,
                    adaTahunLain = false,
                    onPressSalin = {},
                    onPressTambah = {},
                )
            }
        }
    }
}
