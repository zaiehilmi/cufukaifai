package com.zaie.cufukaifai.feature.cukai

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.core.domain.model.ModPengiraanCukai
import com.zaie.cufukaifai.feature.cukai.components.HeroAnggaranCukaiCard
import com.zaie.cufukaifai.feature.cukai.components.ImpakProfilCard
import com.zaie.cufukaifai.feature.cukai.components.PecahanCukaiCard
import com.zaie.cufukaifai.ui.components.AppTopBar
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AnggaranCukaiScreen(
    tahunId: String,
    tahun: Int,
    onBack: () -> Unit,
    onNavigateToKemaskiniProfil: () -> Unit,
    onNavigateToMuatNaikSlip: () -> Unit,
    viewModel: AnggaranCukaiViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(tahunId, tahun) {
        viewModel.muatData(tahunId = tahunId, tahun = tahun)
    }

    Scaffold(
        topBar = {
            AppTopBar(
                titleText = "Anggaran Cukai $tahun",
                onPressNavIcon = onBack,
                isLoading = uiState.isLoading,
            )
        },
    ) { innerPadding ->
        val anggaran = uiState.anggaran

        if (uiState.isLoading && anggaran == null) {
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

        if (anggaran == null) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = uiState.error ?: "Tiada slip gaji direkodkan untuk tahun $tahun.",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Muat naik sekurang-kurangnya satu slip gaji untuk menjana anggaran cukai dan pulangan PCB.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FilledTonalButton(
                        onClick = onNavigateToMuatNaikSlip,
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Text("Muat Naik Slip Gaji")
                    }
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                HeroAnggaranCukaiCard(anggaran = anggaran)
            }

            if (anggaran.bolehTukarMod) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = anggaran.modAktif == ModPengiraanCukai.UNJURAN,
                                onClick = { viewModel.pilihMod(ModPengiraanCukai.UNJURAN) },
                                label = { Text("Unjuran 12 Bulan") },
                                shape = MaterialTheme.shapes.extraLarge,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            )
                            FilterChip(
                                selected = anggaran.modAktif == ModPengiraanCukai.SEBENAR,
                                onClick = { viewModel.pilihMod(ModPengiraanCukai.SEBENAR) },
                                label = { Text("Sebenar (${anggaran.bilBulanSlipUnik}/12 bln)") },
                                shape = MaterialTheme.shapes.extraLarge,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            )
                        }
                        Text(
                            text = if (anggaran.modAktif == ModPengiraanCukai.UNJURAN) {
                                "Gaji kasar, PCB, dan KWSP Auto diunjurkan kepada 12 bulan berdasarkan purata ${anggaran.bilBulanSlipUnik} bulan slip. Resit, SOCSO, dan pelepasan profil kekal pada nilai direkodkan."
                            } else {
                                "Menggunakan jumlah sebenar daripada ${anggaran.bilBulanSlipUnik} bulan slip gaji yang direkodkan (YTD)."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                PecahanCukaiCard(
                    anggaran = anggaran,
                    isBanjaranExpanded = uiState.isBanjaranExpanded,
                    onPressToggleBanjaran = viewModel::toggleBanjaran,
                )
            }

            item {
                ImpakProfilCard(
                    anggaran = anggaran,
                    onPressUbahProfil = onNavigateToKemaskiniProfil,
                )
            }

            item {
                Text(
                    text = "Penafian: Angka ini ialah anggaran rujukan berdasarkan jadual kadar cukai pendapatan individu bermastautin LHDN Malaysia (YA 2023–2026) dan bukan nasihat cukai rasmi. Sila semak MyTax / e-Filing untuk pengiraan rasmi.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
