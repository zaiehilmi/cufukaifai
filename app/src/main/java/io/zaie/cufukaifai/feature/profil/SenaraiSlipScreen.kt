package io.zaie.cufukaifai.feature.profil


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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.ui.icons.FeatherChevronLeft
import io.zaie.cufukaifai.ui.icons.FeatherFeather
import io.zaie.cufukaifai.ui.icons.FeatherPlus

// Model ringkas untuk display — migrate ke core:model kemudian
data class SlipGajiRingkas(
    val id: String,
    val namaMajikan: String,
    val bulan: String,
    val tahun: Int,
    val gajiKasar: Double,
    val adaDokumen: Boolean,
)

@Composable
fun SenaraiSlipScreen(
    onBack: () -> Unit,
    onTambahSlip: () -> Unit,
) {
    // TODO: ambil dari ViewModel / Supabase kemudian
    val dummySlips = listOf(
        SlipGajiRingkas("1", "Syarikat ABC Sdn Bhd", "Jan", 2024, 5500.0, true),
        SlipGajiRingkas("2", "Syarikat ABC Sdn Bhd", "Feb", 2024, 5500.0, true),
        SlipGajiRingkas("3", "Syarikat ABC Sdn Bhd", "Mac", 2024, 5500.0, false),
        SlipGajiRingkas("4", "Syarikat XYZ Sdn Bhd", "Jan", 2023, 4800.0, true),
        SlipGajiRingkas("5", "Syarikat XYZ Sdn Bhd", "Feb", 2023, 4800.0, true),
    )

    val tahunList = dummySlips.map { it.tahun }.distinct().sortedDescending()
    var tahunDipilih by rememberSaveable { mutableStateOf(tahunList.firstOrNull()) }

    val slipDitapis = dummySlips.filter { it.tahun == tahunDipilih }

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
                        text = "Slip Gaji",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }

                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        bottom = 100.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // ── Tahun filter ──
                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            tahunList.forEach { tahun ->
                                FilterChip(
                                    selected = tahun == tahunDipilih,
                                    onClick = { tahunDipilih = tahun },
                                    label = { Text(tahun.toString()) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    ),
                                    shape = MaterialTheme.shapes.extraLarge,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // ── Empty state ──
                    if (slipDitapis.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = FeatherFeather,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                    )
                                    Text(
                                        text = "Tiada slip gaji untuk tahun ini",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                            alpha = 0.5f
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    // ── Slip list ──
                    items(
                        items = slipDitapis,
                        key = { it.id },
                    ) { slip ->
                        SlipGajiCard(slip = slip)
                    }
                }
            }

            // ── FAB tambah slip ──
            ExtendedFloatingActionButton(
                onClick = onTambahSlip,
                icon = {
                    Icon(
                        imageVector = FeatherPlus,
                        contentDescription = null,
                    )
                },
                text = { Text("Tambah Slip") },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 20.dp, bottom = 24.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun SlipGajiCard(
    slip: SlipGajiRingkas,
) {
    val format = java.text.NumberFormat.getNumberInstance(java.util.Locale("ms", "MY"))
    format.minimumFractionDigits = 2

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                imageVector = FeatherFeather,
                contentDescription = null,
                tint = if (slip.adaDokumen)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(24.dp),
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${slip.bulan} ${slip.tahun}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = slip.namaMajikan,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "RM ${format.format(slip.gajiKasar)}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!slip.adaDokumen) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Tiada dokumen",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    )
                }
            }
        }
    }
}