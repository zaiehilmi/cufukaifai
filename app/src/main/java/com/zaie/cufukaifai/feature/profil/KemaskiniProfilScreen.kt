package com.zaie.cufukaifai.feature.profil

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.feature.profil.components.EditOptionRow
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppCounterButton
import com.zaie.cufukaifai.ui.components.AppSection
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KemaskiniProfilScreen(
    onBack: () -> Unit,
    viewModel: KemaskiniProfilViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val profil = uiState.profil

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = "Maklumat Peribadi",
                onPressNavIcon = onBack,
                isLoading = uiState.isLoading,
            )
        },
        bottomBar = {
            AppButton(
                onPress = { viewModel.simpan(onSuccess = onBack) },
                enabled = !uiState.isLoading && !uiState.isSaving,
                isLoading = uiState.isSaving,
                positionedAtBottom = true,
            ) {
                Text(
                    text = if (uiState.isSaving) "Menyimpan..." else "Simpan",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // ── Pilih Tahun Taksiran ──
            if (uiState.tahunList.isNotEmpty()) {
                AppSection(title = "Tahun Taksiran") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        uiState.tahunList.forEach { tahun ->
                            FilterChip(
                                selected = tahun.id == uiState.tahunDipilih?.id,
                                onClick = { viewModel.pilihTahun(tahun) },
                                label = { Text(tahun.tahun.toString()) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                shape = MaterialTheme.shapes.extraLarge,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Profil disimpan berasingan bagi setiap tahun taksiran untuk ketepatan sejarah audit.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                }
            }

            // ── Status Perkahwinan ──
            AppSection(title = "Status Perkahwinan") {
                EditOptionRow(
                    label = "Bujang",
                    isSelected = profil.statusPerkahwinan == StatusPerkahwinan.BUJANG,
                    onClick = { viewModel.setStatusPerkahwinan(StatusPerkahwinan.BUJANG) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                EditOptionRow(
                    label = "Berkahwin",
                    isSelected = profil.statusPerkahwinan == StatusPerkahwinan.BERKAHWIN,
                    onClick = { viewModel.setStatusPerkahwinan(StatusPerkahwinan.BERKAHWIN) },
                )
                if (profil.statusPerkahwinan == StatusPerkahwinan.BERKAHWIN) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pasangan tiada pendapatan",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Pelepasan pasangan sehingga RM4,000",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            )
                        }
                        Switch(
                            checked = profil.pasanganTiadaPendapatan,
                            onCheckedChange = viewModel::setPasanganTiadaPendapatan,
                        )
                    }
                }
            }

            // ── Tanggungan Anak ──
            AppSection(title = "Tanggungan Anak") {
                EditOptionRow(
                    label = "Tiada",
                    isSelected = profil.bilanganAnak == 0,
                    onClick = { viewModel.setBilanganAnak(0) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                EditOptionRow(
                    label = "Ada anak",
                    isSelected = profil.bilanganAnak > 0,
                    onClick = { if (profil.bilanganAnak == 0) viewModel.setBilanganAnak(1) },
                )
                if (profil.bilanganAnak > 0) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Bilangan anak",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "RM2,000 bagi setiap anak",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            AppCounterButton(label = "−") {
                                viewModel.setBilanganAnak(profil.bilanganAnak - 1)
                            }
                            Text(
                                text = "${profil.bilanganAnak}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            AppCounterButton(label = "+") {
                                viewModel.setBilanganAnak(profil.bilanganAnak + 1)
                            }
                        }
                    }
                }
            }

            // ── OKU ──
            AppSection(title = "Status OKU") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Saya seorang OKU",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Pelepasan tambahan sehingga RM6,000",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        )
                    }
                    Switch(
                        checked = profil.isOku,
                        onCheckedChange = viewModel::setOku,
                    )
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}
