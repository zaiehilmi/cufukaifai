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
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.model.enum.Bulan
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.components.AppTopBarActionButton
import com.zaie.cufukaifai.ui.components.PratontonImej
import com.zaie.cufukaifai.ui.icons.FeatherEdit2
import com.zaie.cufukaifai.ui.icons.FeatherTrash2
import com.zaie.cufukaifai.ui.icons.HeroiconsCalendar
import com.zaie.cufukaifai.ui.invoke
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
                titleText = null,
                onPressNavIcon = onBack,
                scrollBehavior = topAppBarScrollBehavior,
                transparentOnScroll = true,
                actions = {
                    AppTopBarActionButton(
                        onPress = { onEdit(slipId) },
                        icon = FeatherEdit2,
                        contentDescription = R.string.common_edit(),
                        isPrimary = true,
                    )
                    AppTopBarActionButton(
                        onPress = { showDeleteDialog = true },
                        icon = FeatherTrash2,
                        contentDescription = R.string.common_padam(),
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
                        text = R.string.slip_padam_title(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                },
                text = {
                    Text(
                        text = R.string.slip_padam_desc(),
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
                    ) { Text(R.string.common_padam()) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) { Text(R.string.common_batal()) }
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
                    ?: R.string.eksport_doc_month_label(slip.bulan)
                val tajukSlip = R.string.slip_nama_bulan(namaBulan)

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
                        keteranganTiadaGambar = R.string.slip_tiada_gambar(),
                        onPress = {
                            slip.dokumenUrl?.let { onPreview(it, tajukSlip) }
                        }
                    )

                    // Maklumat
                    Text(
                        text = tajukSlip,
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
                        Text(R.string.tambah_slip_label_gaji_kasar(), style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = slip.gajiKasar.formatRM(),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    HorizontalDivider()

                    DetailRow(R.string.slip_label_kwsp_pekerja(), slip.kwsp.formatRM())
                    DetailRow(R.string.slip_label_socso_pekerja(), slip.socso.formatRM())
                    DetailRow(R.string.slip_label_pcb_cp38(), slip.pcb.formatRM())

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(R.string.slip_label_gaji_bersih_anggaran(), style = MaterialTheme.typography.titleMedium)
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
