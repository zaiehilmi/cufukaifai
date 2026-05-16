package io.zaie.cufukaifai.feature.tetapan.admin

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.ui.icons.*

// Extended model untuk admin view
data class TahunTaksiranAdmin(
    val id: String,
    val tahun: Int,
    val tarikhMula: String,
    val tarikhAkhir: String,
    val tarikhExpire: String,
    val status: TahunStatus,
)

enum class TahunStatus(val label: String) {
    DRAFT("Draf"),
    FINALIZED("Dimuktamad"),
    ARCHIVED("Diarkib"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UrusTahunScreen(
    onBack: () -> Unit,
) {
    // TODO: ambil dari Supabase
    val tahunList = listOf(
        TahunTaksiranAdmin(
            "1",
            2024,
            "1 Jan 2024",
            "31 Dis 2024",
            "30 Apr 2025",
            TahunStatus.FINALIZED
        ),
        TahunTaksiranAdmin(
            "2",
            2023,
            "1 Jan 2023",
            "31 Dis 2023",
            "30 Apr 2024",
            TahunStatus.ARCHIVED
        ),
        TahunTaksiranAdmin(
            "3",
            2022,
            "1 Jan 2022",
            "31 Dis 2022",
            "30 Apr 2023",
            TahunStatus.ARCHIVED
        ),
    )

    var showTambahSheet by rememberSaveable { mutableStateOf(false) }
    var tahunBaru by rememberSaveable { mutableStateOf("") }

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
                        text = "Tahun Taksiran",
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
                    items(
                        items = tahunList,
                        key = { it.id },
                    ) { tahun ->
                        TahunCard(
                            tahun = tahun,
                            onFinalize = { /* TODO */ },
                            onArchive = { /* TODO */ },
                        )
                    }
                }
            }

            ExtendedFloatingActionButton(
                onClick = { showTambahSheet = true },
                icon = {
                    Icon(imageVector = FeatherPlus, contentDescription = null)
                },
                text = { Text("Tambah Tahun") },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 20.dp, bottom = 24.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }

    // ── Tambah tahun bottom sheet ──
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "Tambah Tahun Taksiran",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                OutlinedTextField(
                    value = tahunBaru,
                    onValueChange = { tahunBaru = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text("Tahun") },
                    placeholder = { Text("Contoh: 2025") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = { showTambahSheet = false }) {
                        Text("Batal")
                    }
                    TextButton(
                        onClick = {
                            // TODO: insert ke Supabase
                            showTambahSheet = false
                        },
                        enabled = tahunBaru.length == 4,
                    ) {
                        Text("Tambah")
                    }
                }
            }
        }
    }
}

@Composable
private fun TahunCard(
    tahun: TahunTaksiranAdmin,
    onFinalize: () -> Unit,
    onArchive: () -> Unit,
) {
    var showMenu by rememberSaveable { mutableStateOf(false) }

    val statusColor = when (tahun.status) {
        TahunStatus.DRAFT -> MaterialTheme.colorScheme.tertiaryContainer
        TahunStatus.FINALIZED -> MaterialTheme.colorScheme.primaryContainer
        TahunStatus.ARCHIVED -> MaterialTheme.colorScheme.surfaceVariant
    }

    val statusContentColor = when (tahun.status) {
        TahunStatus.DRAFT -> MaterialTheme.colorScheme.onTertiaryContainer
        TahunStatus.FINALIZED -> MaterialTheme.colorScheme.onPrimaryContainer
        TahunStatus.ARCHIVED -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = statusColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Status icon
            Icon(
                imageVector = when (tahun.status) {
                    TahunStatus.DRAFT -> FluentuiSystemIconsDocumentEdit
                    TahunStatus.FINALIZED -> FluentuiSystemIconsDocumentLock
                    TahunStatus.ARCHIVED -> FluentuiSystemIconsDocumentBriefcase
                },
                contentDescription = null,
                tint = statusContentColor,
                modifier = Modifier.size(24.dp),
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tahun.tahun.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = statusContentColor,
                )
                Text(
                    text = "${tahun.tarikhMula} – ${tahun.tarikhAkhir}",
                    style = MaterialTheme.typography.labelSmall,
                    color = statusContentColor.copy(alpha = 0.7f),
                )
                Text(
                    text = "Deadline: ${tahun.tarikhExpire}",
                    style = MaterialTheme.typography.labelSmall,
                    color = statusContentColor.copy(alpha = 0.6f),
                )
            }

            // Status badge + menu
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.extraLarge)
                        .background(statusContentColor.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = tahun.status.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = statusContentColor,
                    )
                }

                if (tahun.status != TahunStatus.ARCHIVED) {
                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = HeroiconsEllipsisVertical,
                                contentDescription = "Pilihan",
                                tint = statusContentColor,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            shape = MaterialTheme.shapes.extraLarge,
                        ) {
                            if (tahun.status == TahunStatus.DRAFT) {
                                DropdownMenuItem(
                                    text = { Text("Muktamadkan") },
                                    onClick = { showMenu = false; onFinalize() },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Arkibkan") },
                                onClick = { showMenu = false; onArchive() },
                            )
                        }
                    }
                }
            }
        }
    }
}