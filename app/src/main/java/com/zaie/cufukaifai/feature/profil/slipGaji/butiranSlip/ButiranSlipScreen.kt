package com.zaie.cufukaifai.feature.profil.slipGaji.butiranSlip

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.core.model.enum.Bulan
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.components.AppTopBarActionButton
import com.zaie.cufukaifai.ui.components.PratontonImej
import com.zaie.cufukaifai.ui.icons.FeatherEdit2
import com.zaie.cufukaifai.ui.icons.FeatherTrash2
import com.zaie.cufukaifai.ui.icons.HeroiconsCalendar
import com.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ButiranSlipScreen(
    slipId: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onPreview: (String, String) -> Unit,
    viewModel: ButiranSlipViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(slipId) {
        viewModel.loadSlip(slipId)
    }

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            onBack()
        }
    }

    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = "Butiran Slip Gaji",
                onPressNavIcon = onBack,
                scrollBehavior = topAppBarScrollBehavior,
                transparentOnScroll = true,
                actions = {
                    AppTopBarActionButton(
                        onPress = { onEdit(slipId) },
                        icon = FeatherEdit2,
                        contentDescription = "Edit",
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    AppTopBarActionButton(
                        onPress = { showDeleteDialog = true },
                        icon = FeatherTrash2,
                        contentDescription = "Padam",
                        isDestructive = true,
                    )
                }
            )
        }
    ) { innerPadding ->
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                shape = MaterialTheme.shapes.extraLarge,
                title = {
                    Text(
                        text = "Padam Slip Gaji?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                },
                text = {
                    Text(
                        text = "Rekod slip gaji ini akan dipadamkan secara kekal.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            viewModel.padamSlip()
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

        if (uiState.isLoading && uiState.slip == null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding), contentAlignment = Alignment.Center
            ) {
                LoadingIndicator()
            }
        } else {
            uiState.slip?.let { slip ->
                val namaBulan = Bulan.entries.find { it.nilai == slip.bulan }?.label
                    ?: "Bulan ${slip.bulan}"

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            top = innerPadding.calculateTopPadding() + 12.dp,
                            bottom = innerPadding.calculateBottomPadding() + 24.dp,
                            start = 20.dp,
                            end = 20.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Gambar Preview Card
                    PratontonImej(
                        gambar = slip.dokumenUrl,
                        keteranganTiadaGambar = "Tiada gambar slip gaji",
                        onPress = {
                            slip.dokumenUrl?.let { onPreview(it, "Slip Gaji $namaBulan") }
                        }
                    )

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
