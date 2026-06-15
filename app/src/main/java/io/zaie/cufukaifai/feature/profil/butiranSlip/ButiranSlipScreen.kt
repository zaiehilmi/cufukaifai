package io.zaie.cufukaifai.feature.profil.butiranSlip

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import io.zaie.cufukaifai.feature.muatnaikSlip.BulanEnum
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.FeatherEdit2
import io.zaie.cufukaifai.ui.icons.FeatherTrash2
import io.zaie.cufukaifai.ui.icons.HeroiconsCalendar
import io.zaie.cufukaifai.util.formatRM
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ButiranSlipScreen(
    slipId: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onPreview: (String, String) -> Unit,
    viewModel: ButiranSlipViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(slipId) {
        viewModel.loadSlip(slipId)
    }

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            onBack()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                titleText = "Butiran Slip Gaji",
                onPressNavIcon = onBack,
                actions = {
                    IconButton(onClick = { onEdit(slipId) }) {
                        Icon(FeatherEdit2, contentDescription = "Edit")
                    }
                    IconButton(onClick = viewModel::padamSlip) {
                        Icon(
                            FeatherTrash2,
                            contentDescription = "Padam",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading && uiState.slip == null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding), contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            uiState.slip?.let { slip ->
                val namaBulan = BulanEnum.entries.find { it.nilai == slip.bulan }?.label
                    ?: "Bulan ${slip.bulan}"

                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Gambar Preview Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clickable {
                                slip.dokumenUrl?.let { onPreview(it, "Slip Gaji $namaBulan") }
                            },
                        shape = MaterialTheme.shapes.extraLarge,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            if (!slip.dokumenUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = slip.dokumenUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant.copy(
                                                alpha = 0.7f
                                            )
                                        )
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Tekan untuk besarkan",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            } else {
                                Text("Tiada Gambar", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    // Maklumat
                    Text(
                        text = "Slip Gaji $namaBulan",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            HeroiconsCalendar,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(text = namaBulan, style = MaterialTheme.typography.bodyLarge)
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Gaji Kasar", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = slip.gajiKasar.formatRM(),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    HorizontalDivider()

                    DetailRow("KWSP (Pekerja)", slip.kwsp.formatRM())
                    DetailRow("SOCSO (Pekerja)", slip.socso.formatRM())
                    DetailRow("PCB / CP38", slip.pcb.formatRM())

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Gaji Bersih (Anggaran)", style = MaterialTheme.typography.titleMedium)
                        val gajiBersih = slip.gajiKasar - slip.kwsp - slip.socso - slip.pcb
                        Text(
                            text = gajiBersih.formatRM(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
