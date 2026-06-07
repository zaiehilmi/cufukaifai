package io.zaie.cufukaifai.feature.tetapan.admin

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.ui.icons.*

// ── Model ──

data class KategoriAdmin(
    val id: String,
    val kod: String,
    val nama: String,
    val hadMaksimum: Double,
    val aktif: Boolean,
    val isCustom: Boolean,
    val susunan: Int,
    val deskripsi: String = "",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UrusKategoriScreen(
    onBack: () -> Unit,
) {
    // TODO: ambil dari Supabase ikut tahun aktif
    var kategoriList by rememberSaveable {
        mutableStateOf(
            listOf(
                KategoriAdmin("b1a2c3d4-e5f6-7890-abcd-ef1234567890", "MEDICAL", "Perubatan & Rawatan", 10000.0, true, false, 1),
                KategoriAdmin("c2b3d4e5-f6a7-8901-bcde-f23456789012", "DENTAL", "Pergigian", 1000.0, true, false, 2),
                KategoriAdmin("d3c4e5f6-a7b8-9012-cdef-345678901234", "GLASSES", "Cermin Mata & Lensa", 1000.0, true, false, 3),
                KategoriAdmin("e4d5f6a7-b8c9-0123-def0-456789012345", "EDU_SELF", "Pendidikan Diri", 7000.0, true, false, 4),
                KategoriAdmin("f5e6a7b8-c9d0-1234-ef01-567890123456", "SKILLS", "Kemahiran & Latihan", 2000.0, true, false, 5),
                KategoriAdmin("a6f7b8c9-d0e1-2345-f012-678901234567", "LIFESTYLE", "Gaya Hidup", 2500.0, true, false, 6),
                KategoriAdmin("b7a8c9d0-e1f2-3456-0123-789012345678", "SPORTS", "Sukan & Rekreasi", 500.0, false, false, 7),
                KategoriAdmin("c8b9d0e1-f2a3-4567-1234-890123456789", "TECH", "Peralatan Teknologi", 2500.0, true, false, 8),
                KategoriAdmin("d9c0e1f2-a3b4-5678-2345-901234567890", "CUSTOM_1", "Kategori Khas Saya", 1000.0, true, true, 9),
            )
        )
    }

    var showTambahSheet by rememberSaveable { mutableStateOf(false) }
    var filterAktif by rememberSaveable { mutableStateOf<Boolean?>(null) } // null = semua

    // Form state untuk tambah/edit
    var formNama by rememberSaveable { mutableStateOf("") }
    var formKod by rememberSaveable { mutableStateOf("") }
    var formHad by rememberSaveable { mutableStateOf("") }
    var formDeskripsi by rememberSaveable { mutableStateOf("") }

    val filteredList = when (filterAktif) {
        true -> kategoriList.filter { it.aktif }
        false -> kategoriList.filter { !it.aktif }
        null -> kategoriList
    }.sortedBy { it.susunan }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                // ── App bar ──
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = FeatherChevronLeft,
                            contentDescription = "Kembali",
                        )
                    }
                    Text(
                        text = "Kategori Pelepasan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }

                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        bottom = 100.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // ── Filter chips ──
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = filterAktif == null,
                                onClick = { filterAktif = null },
                                label = { Text("Semua") },
                                shape = MaterialTheme.shapes.extraLarge,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            )
                            FilterChip(
                                selected = filterAktif == true,
                                onClick = { filterAktif = true },
                                label = { Text("Aktif") },
                                shape = MaterialTheme.shapes.extraLarge,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            )
                            FilterChip(
                                selected = filterAktif == false,
                                onClick = { filterAktif = false },
                                label = { Text("Tidak Aktif") },
                                shape = MaterialTheme.shapes.extraLarge,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // ── Info ──
                    item {
                        Text(
                            text = "${filteredList.size} kategori • Aktifkan/nyahaktifkan untuk tunjuk atau sembunyikan dari pengguna",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        )
                    }

                    // ── Kategori list ──
                    items(
                        items = filteredList,
                        key = { it.id },
                    ) { kategori ->
                        KategoriCard(
                            kategori = kategori,
                            onToggleAktif = { id ->
                                kategoriList = kategoriList.map {
                                    if (it.id == id) it.copy(aktif = !it.aktif) else it
                                }
                                // TODO: update Supabase
                            },
                            onDelete = { id ->
                                kategoriList = kategoriList.filter { it.id != id }
                                // TODO: delete dari Supabase
                            },
                        )
                    }
                }
            }

            // ── FAB ──
            ExtendedFloatingActionButton(
                onClick = {
                    formNama = ""
                    formKod = ""
                    formHad = ""
                    formDeskripsi = ""
                    showTambahSheet = true
                },
                icon = { Icon(imageVector = FeatherPlus, contentDescription = null) },
                text = { Text("Tambah Kategori") },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 20.dp, bottom = 24.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }

    // ── Bottom sheet tambah kategori ──
    if (showTambahSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showTambahSheet = false },
            sheetState = sheetState,
            shape = MaterialTheme.shapes.extraLarge,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Tambah Kategori Khas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )

                OutlinedTextField(
                    value = formNama,
                    onValueChange = { formNama = it },
                    label = { Text("Nama Kategori *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                    shape = MaterialTheme.shapes.medium,
                )

                OutlinedTextField(
                    value = formKod,
                    onValueChange = { formKod = it.uppercase() },
                    label = { Text("Kod *") },
                    placeholder = { Text("Contoh: CUSTOM_EDU") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Next,
                    ),
                    shape = MaterialTheme.shapes.medium,
                )

                OutlinedTextField(
                    value = formHad,
                    onValueChange = { formHad = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Had Maksimum (RM) *") },
                    prefix = { Text("RM ") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next,
                    ),
                    shape = MaterialTheme.shapes.medium,
                )

                OutlinedTextField(
                    value = formDeskripsi,
                    onValueChange = { formDeskripsi = it },
                    label = { Text("Deskripsi (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    shape = MaterialTheme.shapes.medium,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = { showTambahSheet = false }) {
                        Text("Batal")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(
                        onClick = {
                            if (formNama.isNotBlank() && formKod.isNotBlank() && formHad.isNotBlank()) {
                                val newId = java.util.UUID.randomUUID().toString()
                                kategoriList = kategoriList + KategoriAdmin(
                                    id = newId,
                                    kod = formKod,
                                    nama = formNama,
                                    hadMaksimum = formHad.toDoubleOrNull() ?: 0.0,
                                    aktif = true,
                                    isCustom = true,
                                    susunan = kategoriList.size + 1,
                                    deskripsi = formDeskripsi,
                                )
                                // TODO: insert ke Supabase
                                showTambahSheet = false
                            }
                        },
                        enabled = formNama.isNotBlank() && formKod.isNotBlank() && formHad.isNotBlank(),
                    ) {
                        Text("Tambah")
                    }
                }
            }
        }
    }
}

// ── KategoriCard ──

@Composable
private fun KategoriCard(
    kategori: KategoriAdmin,
    onToggleAktif: (String) -> Unit,
    onDelete: (String) -> Unit,
) {
    var showMenu by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    val elevation by animateDpAsState(
        targetValue = 0.dp,
        label = "cardElevation",
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = elevation, shape = MaterialTheme.shapes.extraLarge),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = if (kategori.aktif)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Drag handle — visual hint untuk reorder (static buat masa ni)
            Icon(
                imageVector = HeroiconsBars2,
                contentDescription = "Susun semula",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.size(20.dp),
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = kategori.nama,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (kategori.aktif)
                            MaterialTheme.colorScheme.onSurfaceVariant
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    )
                    if (kategori.isCustom) {
                        Box(
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.extraLarge)
                                .background(MaterialTheme.colorScheme.tertiaryContainer)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "Khas",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                    }
                    if (!kategori.aktif) {
                        Icon(
                            imageVector = HeroiconsEyeSlash,
                            contentDescription = "Tidak aktif",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                        )
                    }
                }

                val format = java.text.NumberFormat.getNumberInstance(java.util.Locale("ms", "MY"))
                format.minimumFractionDigits = 0
                Text(
                    text = "${kategori.kod} · Had RM ${format.format(kategori.hadMaksimum)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                        alpha = if (kategori.aktif) 0.6f else 0.3f
                    ),
                )
            }

            // Toggle aktif
            Switch(
                checked = kategori.aktif,
                onCheckedChange = { onToggleAktif(kategori.id) },
                modifier = Modifier.size(width = 48.dp, height = 28.dp),
            )

            // Menu (delete untuk kategori khas)
            if (kategori.isCustom) {
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = HeroiconsEllipsisVertical,
                            contentDescription = "Pilihan",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        shape = MaterialTheme.shapes.extraLarge,
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Padam",
                                    color = MaterialTheme.colorScheme.error,
                                )
                            },
                            onClick = {
                                showMenu = false
                                showDeleteDialog = true
                            },
                        )
                    }
                }
            }
        }
    }

    // ── Delete confirmation ──
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            shape = MaterialTheme.shapes.extraLarge,
            title = {
                Text(
                    text = "Padam Kategori?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = "\"${kategori.nama}\" akan dipadam. Semua resit yang berkaitan kategori ini turut terpadam.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete(kategori.id)
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) { Text("Padam") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
            },
        )
    }
}
