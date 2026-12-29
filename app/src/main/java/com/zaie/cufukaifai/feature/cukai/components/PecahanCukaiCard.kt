package com.zaie.cufukaifai.feature.cukai.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.model.AnggaranCukai
import com.zaie.cufukaifai.core.domain.model.ModPengiraanCukai
import com.zaie.cufukaifai.core.domain.model.PecahanBanjaranCukai
import com.zaie.cufukaifai.core.domain.model.StatusBakiCukai
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.ui.icons.FeatherChevronDown
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PecahanCukaiCard(
    anggaran: AnggaranCukai,
    isBanjaranExpanded: Boolean,
    onPressToggleBanjaran: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motionScheme = MaterialTheme.motionScheme
    val chevronRotation by animateFloatAsState(
        targetValue = if (isBanjaranExpanded) 180f else 0f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "banjaranChevron",
    )
    val labelUnjuran = if (anggaran.modAktif == ModPengiraanCukai.UNJURAN) {
        R.string.cukai_pecahan_suffix_unjuran()
    } else {
        ""
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = motionScheme.defaultSpatialSpec()),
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
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = R.string.cukai_pecahan_title(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            // 1. Pendapatan Tahunan
            BarisAmaun(
                label = R.string.cukai_pecahan_gaji_kasar(labelUnjuran),
                amaun = anggaran.pendapatanTahunan.formatRM(),
            )

            // 2. Pelepasan
            BarisAmaun(
                label = R.string.cukai_pecahan_jumlah_pelepasan(),
                amaun = "− ${anggaran.jumlahPelepasan.formatRM()}",
            )
            BarisSubAmaun(
                label = R.string.cukai_pecahan_profil_peribadi(),
                amaun = anggaran.pelepasanProfil.formatRM(),
            )
            BarisSubAmaun(
                label = R.string.cukai_pecahan_resit_socso(),
                amaun = anggaran.pelepasanResitDanSocso.formatRM(),
            )
            if (anggaran.pelepasanKwspAuto > 0.0) {
                BarisSubAmaun(
                    label = R.string.cukai_pecahan_kwsp_auto(labelUnjuran),
                    amaun = anggaran.pelepasanKwspAuto.formatRM(),
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // 3. Pendapatan Bercukai
            BarisAmaun(
                label = R.string.cukai_pecahan_pendapatan_bercukai(),
                amaun = anggaran.pendapatanBercukai.formatRM(),
                isBold = true,
            )

            // 4. Cukai Kasar (boleh kembang untuk lihat banjaran)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = anggaran.pecahanBanjaran.isNotEmpty()) {
                        onPressToggleBanjaran()
                    }
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = R.string.cukai_pecahan_cukai_kasar(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (anggaran.pecahanBanjaran.isNotEmpty()) {
                        Icon(
                            imageVector = FeatherChevronDown,
                            contentDescription = R.string.cukai_pecahan_cd_banjaran(),
                            modifier = Modifier
                                .size(16.dp)
                                .rotate(chevronRotation),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Text(
                    text = anggaran.cukaiKasar.formatRM(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
            }

            AnimatedVisibility(visible = isBanjaranExpanded && anggaran.pecahanBanjaran.isNotEmpty()) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        anggaran.pecahanBanjaran.forEach { banjaran ->
                            BarisBanjaran(banjaran = banjaran)
                        }
                    }
                }
            }

            // 5. Rebat Cukai
            BarisAmaun(
                label = R.string.cukai_pecahan_rebat_cukai(),
                amaun = "− ${anggaran.jumlahRebatDipakai.formatRM()}",
            )
            val tiadaRebat = anggaran.rebatIndividu <= 0.0 &&
                anggaran.rebatPasangan <= 0.0 &&
                anggaran.rebatZakatDanLain <= 0.0
            if (tiadaRebat) {
                BarisSubAmaun(label = R.string.cukai_pecahan_tiada_rebat(), amaun = 0.0.formatRM())
            } else {
                if (anggaran.rebatIndividu > 0.0) {
                    BarisSubAmaun(label = R.string.cukai_pecahan_rebat_individu(), amaun = anggaran.rebatIndividu.formatRM())
                }
                if (anggaran.rebatPasangan > 0.0) {
                    BarisSubAmaun(label = R.string.cukai_pecahan_rebat_pasangan(), amaun = anggaran.rebatPasangan.formatRM())
                }
                if (anggaran.rebatZakatDanLain > 0.0) {
                    BarisSubAmaun(
                        label = R.string.cukai_pecahan_rebat_lain(),
                        amaun = anggaran.rebatZakatDanLain.formatRM(),
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // 6. Cukai Bersih
            BarisAmaun(
                label = R.string.cukai_pecahan_cukai_bersih(),
                amaun = anggaran.cukaiBersih.formatRM(),
                isBold = true,
            )

            // 7. PCB Dipotong
            BarisAmaun(
                label = R.string.cukai_pecahan_pcb_dipotong(labelUnjuran),
                amaun = "− ${anggaran.pcbTahunan.formatRM()}",
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 8. Hasil Akhir
            val [labelAkhir, warnaAkhir] = when (anggaran.statusBaki) {
                StatusBakiCukai.PULANGAN ->
                    R.string.cukai_pecahan_akhir_pulangan() to MaterialTheme.colorScheme.secondary

                StatusBakiCukai.BAKI_BAYAR ->
                    R.string.cukai_pecahan_akhir_baki() to MaterialTheme.colorScheme.error

                StatusBakiCukai.SEIMBANG ->
                    R.string.cukai_pecahan_akhir_seimbang() to MaterialTheme.colorScheme.onSurface
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = labelAkhir,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = warnaAkhir,
                )
                Text(
                    text = anggaran.amaunBakiAtauPulangan.formatRM(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = warnaAkhir,
                )
            }
        }
    }
}

@Composable
private fun BarisAmaun(
    label: String,
    amaun: String,
    isBold: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = amaun,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

@Composable
private fun BarisSubAmaun(
    label: String,
    amaun: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "• $label",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = amaun,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BarisBanjaran(banjaran: PecahanBanjaranCukai) {
    val nf = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
        maximumFractionDigits = 0
    }
    val julat = if (banjaran.hadAtas == null) {
        "> RM ${nf.format(banjaran.hadBawah)}"
    } else {
        "RM ${nf.format(banjaran.hadBawah)} – ${nf.format(banjaran.hadAtas)}"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = julat,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${banjaran.jumlahBercukai.formatRM()} × ${banjaran.kadarPeratus.toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = banjaran.cukaiBanjaran.formatRM(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PecahanCukaiCardPreview() {
    val sample = sampleAnggaranCukaiPreview()
    CufukaifaiTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PecahanCukaiCard(
                    anggaran = sample,
                    isBanjaranExpanded = false,
                    onPressToggleBanjaran = {},
                )
                PecahanCukaiCard(
                    anggaran = sample,
                    isBanjaranExpanded = true,
                    onPressToggleBanjaran = {},
                )
            }
        }
    }
}
