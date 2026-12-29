package com.zaie.cufukaifai.feature.cukai.components

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.model.PeluangKategori
import com.zaie.cufukaifai.core.domain.model.PeluangPenjimatan
import com.zaie.cufukaifai.core.domain.model.PeluangRebatStatutori
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.ui.icons.FeatherChevronRight
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsBookCoinsOutlined
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PeluangPenjimatanCard(
    peluang: PeluangPenjimatan,
    onPressKategori: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var tunjukSemua by rememberSaveable { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = FluentuiSystemIconsBookCoinsOutlined,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = R.string.cukai_peluang_title(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }

            if (!peluang.sudahSifarCukai && peluang.potensiPenjimatanMaksimum > 0.0) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ) {
                    Text(
                        text = R.string.dashboard_anggaran_jimat(peluang.potensiPenjimatanMaksimum.formatRM()),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        softWrap = false,
                    )
                }
            }

            if (peluang.sudahSifarCukai) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = R.string.cukai_peluang_sifar_title(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = R.string.cukai_peluang_sifar_desc(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                        )
                    }
                }
                return@Column
            }

            if (peluang.senaraiPeluang.isEmpty()) {
                Text(
                    text = R.string.cukai_peluang_semua_penuh(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                return@Column
            }

            Text(
                text = R.string.cukai_peluang_baki_relevan(peluang.jumlahBakiBolehTuntut.formatRM()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            peluang.peluangRebatStatutori?.let { rebat ->
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = R.string.cukai_peluang_rebat_statutori(
                            rebat.perluTambahPelepasan.formatRM(),
                            rebat.amaunRebat.formatRM(),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            val itemDipapar = if (tunjukSemua) {
                peluang.senaraiPeluang
            } else {
                peluang.senaraiPeluang.take(4)
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                itemDipapar.forEachIndexed { index, item ->
                    BarisPeluangKategori(
                        item = item,
                        onPress = { onPressKategori(item.kategoriId) },
                    )
                    if (index < itemDipapar.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        )
                    }
                }
            }

            if (peluang.senaraiPeluang.size > 4) {
                TextButton(
                    onClick = { tunjukSemua = !tunjukSemua },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(
                        if (tunjukSemua) {
                            R.string.cukai_peluang_ringkaskan()
                        } else {
                            R.string.cukai_peluang_lihat_semua(peluang.senaraiPeluang.size)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BarisPeluangKategori(
    item: PeluangKategori,
    onPress: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onPress)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = item.nama,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = R.string.cukai_peluang_baki_item(item.baki.formatRM()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ) {
                    Text(
                        text = R.string.cukai_peluang_jimat_item(item.anggaranPenjimatan.formatRM()),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
        }

        Icon(
            imageVector = FeatherChevronRight,
            contentDescription = R.string.cukai_peluang_cd_lihat(),
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        )
    }
}

internal fun samplePeluangPenjimatanPreview() = PeluangPenjimatan(
    sudahSifarCukai = false,
    jumlahBakiBolehTuntut = 44_805.70,
    potensiPenjimatanMaksimum = 5_263.02,
    peluangRebatStatutori = PeluangRebatStatutori(
        perluTambahPelepasan = 1_500.0,
        amaunRebat = 400.0,
    ),
    senaraiPeluang = listOf(
        PeluangKategori("k1", "Perubatan & Pemeriksaan", "Perubatan", 6_000.0, 10_000.0, 4_000.0, 660.0),
        PeluangKategori("k2", "Gaya Hidup", "Gaya Hidup", 1_500.0, 2_500.0, 1_000.0, 165.0),
        PeluangKategori("k3", "Gaya Hidup Tambahan (Sukan)", "Sukan", 1_000.0, 1_000.0, 0.0, 110.0),
        PeluangKategori("k4", "Pelepasan EV", "Hijau", 2_000.0, 2_500.0, 500.0, 120.0),
        PeluangKategori("k5", "Buku & Jurnal", "Gaya Hidup", 500.0, 2_500.0, 2_000.0, 55.0),
    ),
)

@Preview(name = "Ada Peluang - Light", showBackground = true)
@Preview(name = "Ada Peluang - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Skrin Kecil", showBackground = true, widthDp = 320)
@Composable
private fun PeluangPenjimatanCardPreview() {
    CufukaifaiTheme {
        Surface {
            PeluangPenjimatanCard(
                peluang = samplePeluangPenjimatanPreview(),
                onPressKategori = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "Sifar & Penuh - Light", showBackground = true)
@Preview(name = "Sifar & Penuh - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PeluangPenjimatanStatesPreview() {
    CufukaifaiTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PeluangPenjimatanCard(
                    peluang = PeluangPenjimatan(
                        sudahSifarCukai = true,
                        jumlahBakiBolehTuntut = 5_000.0,
                        potensiPenjimatanMaksimum = 0.0,
                    ),
                    onPressKategori = {},
                )
                PeluangPenjimatanCard(
                    peluang = PeluangPenjimatan(
                        sudahSifarCukai = false,
                        jumlahBakiBolehTuntut = 0.0,
                        potensiPenjimatanMaksimum = 0.0,
                    ),
                    onPressKategori = {},
                )
            }
        }
    }
}
