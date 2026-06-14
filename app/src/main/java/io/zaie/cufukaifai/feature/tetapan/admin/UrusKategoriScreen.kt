package io.zaie.cufukaifai.feature.tetapan.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.core.model.TahunTaksiranModel
import io.zaie.cufukaifai.feature.dashboard.components.PilihTahunBar
import io.zaie.cufukaifai.feature.tetapan.admin.components.KategoriCard
import io.zaie.cufukaifai.feature.tetapan.admin.components.TambahKategoriSheet
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.FeatherPlus
import io.zaie.cufukaifai.ui.icons.HeroiconsAdjustmentsHorizontal
import io.zaie.cufukaifai.ui.icons.HeroiconsBars2
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UrusKategoriScreen(
    onBack: () -> Unit,
    onUrusTahun: () -> Unit,
    viewModel: UrusKategoriViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showTambahSheet by rememberSaveable { mutableStateOf(false) }
    var showCopyDialog by rememberSaveable { mutableStateOf(false) }

    val filteredList = when (uiState.filterAktif) {
        true -> uiState.kategoriList.filter { it.aktif }
        false -> uiState.kategoriList.filter { !it.aktif }
        null -> uiState.kategoriList
    }.sortedBy { it.susunan }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column {
                AppTopBar(
                    titleText = "Kategori Pelepasan",
                    onPressNavIcon = onBack
                )
                Box(
                    modifier = Modifier
                        .height(4.dp)
                        .fillMaxWidth()
                ) {
                    if (uiState.isLoading) return@Box

                    LinearWavyProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showTambahSheet = true },
                icon = { Icon(imageVector = FeatherPlus, contentDescription = null) },
                text = { Text("Tambah Kategori") },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        },
        contentColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        if (!uiState.isLoading && !uiState.kategoriList.isEmpty()) {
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
                .fillMaxSize()
                .padding(innerPadding),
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filteredList.size} kategori untuk tahun ${uiState.tahunList.find { it.id == uiState.selectedTahunId }?.tahun ?: ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )

                    if (uiState.kategoriList.isEmpty() && uiState.tahunList.size > 1) {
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

            // ── Kategori list ──
            items(
                items = filteredList,
                key = { it.id },
            ) { kategori ->
                val sejarah = uiState.sejarahKategori[kategori.kod] ?: emptyList()
                val senaraiTahunSejarah = uiState.tahunList
                    .filter { sejarah.contains(it.id) }
                    .map { it.tahun.toString() }
                    .sortedDescending()

                KategoriCard(
                    kategori = kategori,
                    sejarahTahun = senaraiTahunSejarah,
                    onToggleAktif = { viewModel.toggleAktif(kategori) },
                    onDelete = { viewModel.padamKategori(kategori.id) },
                )
            }
        }

    }

    if (showTambahSheet) {
        TambahKategoriSheet(
            onDismiss = { showTambahSheet = false },
            onTambah = { nama, kod, had, deskripsi ->
                viewModel.tambahKategori(nama, kod, had, deskripsi)
            }
        )
    }

    if (showCopyDialog) {
        val tahunLain = uiState.tahunList.filter { it.id != uiState.selectedTahunId }
        AlertDialog(
            onDismissRequest = { showCopyDialog = false },
            title = { Text("Salin Kategori") },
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
