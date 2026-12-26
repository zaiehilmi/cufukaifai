package com.zaie.cufukaifai.feature.profil

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.core.domain.model.AnggaranCukai
import com.zaie.cufukaifai.core.domain.model.StatusBakiCukai
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.feature.cukai.components.sampleAnggaranCukaiPreview
import com.zaie.cufukaifai.feature.profil.components.EditOptionRow
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppCounterButton
import com.zaie.cufukaifai.ui.components.AppSection
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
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
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = "Maklumat Peribadi",
                onPressNavIcon = onBack,
                isLoading = uiState.isLoading,
                scrollBehavior = topAppBarScrollBehavior,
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
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding(),
                ),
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
                            text = "Pelepasan tambahan sehingga ${uiState.hadOkuSemasa.formatRM()}",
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

            // ── Pratonton Impak Langsung ──
            PratontonImpakProfilCard(
                jumlahPelepasanProfil = uiState.jumlahPelepasanProfil,
                pecahanPelepasan = uiState.pecahanPelepasanProfil,
                anggaranCukai = uiState.pratontonAnggaranCukai,
            )

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
private fun PratontonImpakProfilCard(
    jumlahPelepasanProfil: Double,
    pecahanPelepasan: List<Pair<String, Double>>,
    anggaranCukai: AnggaranCukai?,
    modifier: Modifier = Modifier,
) {
    val motionScheme = MaterialTheme.motionScheme
    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = motionScheme.defaultSpatialSpec()),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Pratonton Impak Profil",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Jumlah Pelepasan Profil",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = jumlahPelepasanProfil.formatRM(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            pecahanPelepasan.forEach { [nama, amaun] ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "• $nama",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = amaun.formatRM(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                    )
                }
            }

            if (anggaranCukai != null) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.16f),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Anggaran Cukai Bersih",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = anggaranCukai.cukaiBersih.formatRM(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                val labelBaki = when (anggaranCukai.statusBaki) {
                    StatusBakiCukai.PULANGAN -> "Anggaran Pulangan PCB"
                    StatusBakiCukai.BAKI_BAYAR -> "Anggaran Baki Bayar"
                    StatusBakiCukai.SEIMBANG -> "Anggaran Seimbang"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = labelBaki,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = anggaranCukai.amaunBakiAtauPulangan.formatRM(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (anggaranCukai.penjimatanProfil > 0.0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Penjimatan daripada Profil",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            text = anggaranCukai.penjimatanProfil.formatRM(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PratontonImpakProfilCardPreview() {
    CufukaifaiTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PratontonImpakProfilCard(
                    jumlahPelepasanProfil = 24_000.0,
                    pecahanPelepasan = listOf(
                        "Individu & Saudara Tanggungan" to 9_000.0,
                        "Pasangan Tiada Pendapatan" to 4_000.0,
                        "Tanggungan Anak (2 orang)" to 4_000.0,
                        "Individu Kurang Upaya (OKU)" to 7_000.0,
                    ),
                    anggaranCukai = sampleAnggaranCukaiPreview(),
                )
                PratontonImpakProfilCard(
                    jumlahPelepasanProfil = 9_000.0,
                    pecahanPelepasan = listOf(
                        "Individu & Saudara Tanggungan" to 9_000.0,
                    ),
                    anggaranCukai = null,
                )
            }
        }
    }
}
