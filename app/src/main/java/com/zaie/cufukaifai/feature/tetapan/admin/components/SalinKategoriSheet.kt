package com.zaie.cufukaifai.feature.tetapan.admin.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.core.util.sekarang
import com.zaie.cufukaifai.feature.tetapan.admin.SalinKategoriUiState
import com.zaie.cufukaifai.feature.tetapan.admin.kunciSalin
import com.zaie.cufukaifai.ui.components.AppLinearWavyProgressIndicator
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalinKategoriSheet(
    tahunSasaran: Int?,
    senaraiTahunSumber: List<TahunTaksiran>,
    salinState: SalinKategoriUiState,
    sediaAdaKatKeys: Set<String>,
    sediaAdaRebatKeys: Set<String>,
    onDismiss: () -> Unit,
    onPilihTahunSumber: (String) -> Unit,
    onTogolKategori: (String) -> Unit,
    onTogolRebat: (String) -> Unit,
    onPressPilihSemua: () -> Unit,
    onPressSahkan: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        SalinKategoriSheetContent(
            tahunSasaran = tahunSasaran,
            senaraiTahunSumber = senaraiTahunSumber,
            salinState = salinState,
            sediaAdaKatKeys = sediaAdaKatKeys,
            sediaAdaRebatKeys = sediaAdaRebatKeys,
            onDismiss = onDismiss,
            onPilihTahunSumber = onPilihTahunSumber,
            onTogolKategori = onTogolKategori,
            onTogolRebat = onTogolRebat,
            onPressPilihSemua = onPressPilihSemua,
            onPressSahkan = onPressSahkan,
        )
    }
}

@Composable
fun SalinKategoriSheetContent(
    tahunSasaran: Int?,
    senaraiTahunSumber: List<TahunTaksiran>,
    salinState: SalinKategoriUiState,
    sediaAdaKatKeys: Set<String>,
    sediaAdaRebatKeys: Set<String>,
    onDismiss: () -> Unit,
    onPilihTahunSumber: (String) -> Unit,
    onTogolKategori: (String) -> Unit,
    onTogolRebat: (String) -> Unit,
    onPressPilihSemua: () -> Unit,
    onPressSahkan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val absorbDownwardFling = remember {
        object : NestedScrollConnection {
            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity =
                if (available.y > 0f) Velocity(0f, available.y) else Velocity.Zero
        }
    }

    val bolehKatCount = salinState.sumberKategori.count { it.kunciSalin() !in sediaAdaKatKeys }
    val bolehRebCount = salinState.sumberRebat.count { it.kunciSalin() !in sediaAdaRebatKeys }
    val jumlahBolehPilih = bolehKatCount + bolehRebCount
    val jumlahDipilih = salinState.selectedKategoriIds.size + salinState.selectedRebatIds.size
    val semuaDipilih = jumlahBolehPilih > 0 && jumlahDipilih == jumlahBolehPilih

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = if (tahunSasaran != null) "Salin ke Tahun $tahunSasaran" else "Salin Kategori",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Pilih tahun asal dan tanda item yang ingin disalin.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(
                items = senaraiTahunSumber,
                key = { it.id },
            ) { tahun ->
                FilterChip(
                    selected = salinState.dariTahunId == tahun.id,
                    onClick = { onPilihTahunSumber(tahun.id) },
                    label = { Text("Tahun ${tahun.tahun}") },
                    enabled = !salinState.isSubmitting,
                    shape = MaterialTheme.shapes.large,
                )
            }
        }

        AppLinearWavyProgressIndicator(
            isLoading = salinState.isLoadingSumber || salinState.isSubmitting,
        )

        val adaSumber = salinState.sumberKategori.isNotEmpty() || salinState.sumberRebat.isNotEmpty()
        if (!salinState.isLoadingSumber && adaSumber) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$jumlahDipilih daripada $jumlahBolehPilih dipilih",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(
                    onClick = onPressPilihSemua,
                    enabled = jumlahBolehPilih > 0 && !salinState.isSubmitting,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(if (semuaDipilih) "Nyahpilih Semua" else "Pilih Semua")
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .nestedScroll(absorbDownwardFling),
        ) {
            if (!salinState.isLoadingSumber && !adaSumber) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Tiada kategori atau rebat dalam tahun ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                }
            } else if (adaSumber) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (salinState.sumberKategori.isNotEmpty()) {
                        item(key = "header_pelepasan") {
                            Text(
                                text = "PELEPASAN CUKAI (${salinState.sumberKategori.size})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                            )
                        }
                        items(
                            items = salinState.sumberKategori,
                            key = { "kat_${it.id}" },
                        ) { kat ->
                            val sudahAda = kat.kunciSalin() in sediaAdaKatKeys
                            val isSelected = kat.id in salinState.selectedKategoriIds
                            val subtitle = buildString {
                                append("${kat.kod} · Had ${kat.hadMaksimum.formatRM()}")
                                if (sudahAda) append(" · Sudah ada")
                                else if (!kat.aktif) append(" · Tidak aktif")
                            }
                            SalinPilihanRow(
                                tajuk = kat.nama,
                                subTajuk = subtitle,
                                checked = isSelected || sudahAda,
                                enabled = !sudahAda && !salinState.isSubmitting,
                                onPress = { onTogolKategori(kat.id) },
                            )
                        }
                    }

                    if (salinState.sumberRebat.isNotEmpty()) {
                        item(key = "header_rebat") {
                            Text(
                                text = "REBAT CUKAI (${salinState.sumberRebat.size})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                            )
                        }
                        items(
                            items = salinState.sumberRebat,
                            key = { "reb_${it.id}" },
                        ) { rebat ->
                            val sudahAda = rebat.kunciSalin() in sediaAdaRebatKeys
                            val isSelected = rebat.id in salinState.selectedRebatIds
                            val subtitle = if (sudahAda) {
                                "Sudah ada"
                            } else {
                                rebat.deskripsiRingkas?.takeIf { it.isNotBlank() } ?: "Rebat cukai"
                            }
                            SalinPilihanRow(
                                tajuk = rebat.nama,
                                subTajuk = subtitle,
                                checked = isSelected || sudahAda,
                                enabled = !sudahAda && !salinState.isSubmitting,
                                onPress = { onTogolRebat(rebat.id) },
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = onDismiss,
                enabled = !salinState.isSubmitting,
                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
            ) {
                Text("Batal")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onPressSahkan,
                enabled = jumlahDipilih > 0 && !salinState.isSubmitting,
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
            ) {
                Text(if (jumlahDipilih > 0) "Salin ($jumlahDipilih)" else "Salin")
            }
        }
    }
}

@Composable
private fun SalinPilihanRow(
    tajuk: String,
    subTajuk: String,
    checked: Boolean,
    enabled: Boolean,
    onPress: () -> Unit,
) {
    Surface(
        onClick = { if (enabled) onPress() },
        enabled = enabled,
        shape = MaterialTheme.shapes.large,
        color = if (checked && enabled) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tajuk,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                    },
                )
                Text(
                    text = subTajuk,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (enabled) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                    },
                )
            }
        }
    }
}

private fun contohTahunList() = listOf(
    TahunTaksiran("t-2026", 2026, LocalDate(2026, 1, 1), LocalDate(2026, 12, 31), LocalDate(2033, 12, 31), status = TahunStatus.DRAFT, createdAt = sekarang()),
    TahunTaksiran("t-2025", 2025, LocalDate(2025, 1, 1), LocalDate(2025, 12, 31), LocalDate(2032, 12, 31), status = TahunStatus.FINALIZED, createdAt = sekarang()),
)

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SalinKategoriSheetLoadedPreview() {
    val now = sekarang()
    val kat = listOf(
        KategoriPelepasan("k1", "t-2026", "GAYA_HIDUP", "Gaya Hidup", 2500.0, true, false, 1, createdAt = now),
        KategoriPelepasan("k2", "t-2026", "PERUBATAN", "Perubatan Diri", 10000.0, true, false, 2, createdAt = now),
        KategoriPelepasan("k3", "t-2026", "SOCSO", "PERKESO", 350.0, true, true, 3, createdAt = now),
    )
    val rebat = listOf(
        KategoriRebat("r1", "t-2026", "Zakat & Fitrah", true, 1, "Rebat langsung cukai"),
    )
    CufukaifaiTheme {
        Surface {
            SalinKategoriSheetContent(
                tahunSasaran = 2027,
                senaraiTahunSumber = contohTahunList(),
                salinState = SalinKategoriUiState(
                    showSheet = true,
                    dariTahunId = "t-2026",
                    sumberKategori = kat,
                    sumberRebat = rebat,
                    selectedKategoriIds = setOf("k2"),
                    selectedRebatIds = setOf("r1"),
                ),
                sediaAdaKatKeys = setOf(kat[0].kunciSalin()),
                sediaAdaRebatKeys = emptySet(),
                onDismiss = {},
                onPilihTahunSumber = {},
                onTogolKategori = {},
                onTogolRebat = {},
                onPressPilihSemua = {},
                onPressSahkan = {},
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SalinKategoriSheetLoadingPreview() {
    CufukaifaiTheme {
        Surface {
            SalinKategoriSheetContent(
                tahunSasaran = 2027,
                senaraiTahunSumber = contohTahunList(),
                salinState = SalinKategoriUiState(
                    showSheet = true,
                    dariTahunId = "t-2026",
                    isLoadingSumber = true,
                ),
                sediaAdaKatKeys = emptySet(),
                sediaAdaRebatKeys = emptySet(),
                onDismiss = {},
                onPilihTahunSumber = {},
                onTogolKategori = {},
                onTogolRebat = {},
                onPressPilihSemua = {},
                onPressSahkan = {},
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SalinKategoriSheetEmptyPreview() {
    CufukaifaiTheme {
        Surface {
            SalinKategoriSheetContent(
                tahunSasaran = 2027,
                senaraiTahunSumber = contohTahunList(),
                salinState = SalinKategoriUiState(
                    showSheet = true,
                    dariTahunId = "t-2025",
                ),
                sediaAdaKatKeys = emptySet(),
                sediaAdaRebatKeys = emptySet(),
                onDismiss = {},
                onPilihTahunSumber = {},
                onTogolKategori = {},
                onTogolRebat = {},
                onPressPilihSemua = {},
                onPressSahkan = {},
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}
