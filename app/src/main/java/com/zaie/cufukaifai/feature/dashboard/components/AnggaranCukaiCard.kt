package com.zaie.cufukaifai.feature.dashboard.components

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.model.AnggaranCukai
import com.zaie.cufukaifai.core.domain.model.ModPengiraanCukai
import com.zaie.cufukaifai.core.domain.model.PeluangPenjimatan
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.StatusBakiCukai
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.ui.icons.FeatherChevronRight
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsBookCoinsOutlined
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme

@Composable
fun AnggaranCukaiCard(
    anggaran: AnggaranCukai?,
    onPress: () -> Unit,
    onPressMuatNaikSlip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (anggaran == null) {
        AnggaranCukaiEmptyCard(
            modifier = modifier,
            onPressMuatNaikSlip = onPressMuatNaikSlip,
        )
        return
    }

    AnggaranCukaiSummaryCard(
        modifier = modifier,
        anggaran = anggaran,
        onPress = onPress,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnggaranCukaiSummaryCard(
    anggaran: AnggaranCukai,
    onPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motionScheme = MaterialTheme.motionScheme
    val [containerColor, contentColor, labelStatus] = when (anggaran.statusBaki) {
        StatusBakiCukai.PULANGAN -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            R.string.dashboard_anggaran_pulangan(),
        )

        StatusBakiCukai.BAKI_BAYAR -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            R.string.dashboard_anggaran_baki_bayar(),
        )

        StatusBakiCukai.SEIMBANG -> Triple(
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurface,
            R.string.dashboard_anggaran_seimbang(),
        )
    }

    Card(
        onClick = onPress,
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = motionScheme.defaultSpatialSpec()),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = labelStatus,
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor.copy(alpha = 0.8f),
                )
                Text(
                    text = anggaran.amaunBakiAtauPulangan.formatRM(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (anggaran.bolehTukarMod) {
                        val teksMod = if (anggaran.modAktif == ModPengiraanCukai.UNJURAN) {
                            R.string.dashboard_anggaran_unjuran()
                        } else {
                            R.string.dashboard_anggaran_sebenar(anggaran.bilBulanSlipUnik)
                        }
                        BadgePill(
                            text = teksMod,
                            contentColor = contentColor,
                        )
                    }
                    BadgePill(
                        text = R.string.dashboard_anggaran_tangga(anggaran.kadarMarginal.toInt()),
                        contentColor = contentColor,
                    )
                    anggaran.peluangPenjimatan?.let { peluang ->
                        if (!peluang.sudahSifarCukai && peluang.potensiPenjimatanMaksimum > 0.0) {
                            BadgePill(
                                text = R.string.dashboard_anggaran_jimat(peluang.potensiPenjimatanMaksimum.formatRM()),
                                contentColor = contentColor,
                            )
                        } else if (peluang.sudahSifarCukai) {
                            BadgePill(
                                text = R.string.dashboard_anggaran_cukai_sifar(),
                                contentColor = contentColor,
                            )
                        }
                    }
                }
            }

            Icon(
                imageVector = FeatherChevronRight,
                contentDescription = R.string.dashboard_anggaran_cd_perincian(),
                tint = contentColor.copy(alpha = 0.8f),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun BadgePill(
    text: String,
    contentColor: androidx.compose.ui.graphics.Color,
) {
    Surface(
        shape = CircleShape,
        color = contentColor.copy(alpha = 0.12f),
        contentColor = contentColor,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun AnggaranCukaiEmptyCard(
    onPressMuatNaikSlip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Icon(
                        imageVector = FluentuiSystemIconsBookCoinsOutlined,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = R.string.dashboard_anggaran_kosong_tajuk(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = R.string.dashboard_anggaran_kosong_desc(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            FilledTonalButton(
                onClick = onPressMuatNaikSlip,
                shape = MaterialTheme.shapes.large,
            ) {
                Text(R.string.dashboard_anggaran_btn_muat_naik())
            }
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AnggaranCukaiCardPreview() {
    val sample = AnggaranCukai(
        tahun = 2026,
        bilBulanSlipUnik = 6,
        modAktif = ModPengiraanCukai.UNJURAN,
        bolehTukarMod = true,
        pendapatanTahunan = 72000.0,
        pelepasanProfil = 15000.0,
        pelepasanResitDanSocso = 3000.0,
        pelepasanKwspAuto = 4000.0,
        jumlahPelepasan = 22000.0,
        pendapatanBercukai = 50000.0,
        cukaiKasar = 1500.0,
        pecahanBanjaran = emptyList(),
        rebatIndividu = 0.0,
        rebatPasangan = 0.0,
        rebatZakatDanLain = 0.0,
        jumlahRebatDipakai = 0.0,
        cukaiBersih = 1500.0,
        pcbTahunan = 2000.0,
        statusBaki = StatusBakiCukai.PULANGAN,
        amaunBakiAtauPulangan = 500.0,
        kadarMarginal = 6.0,
        kadarEfektif = 2.08,
        penjimatanProfil = 360.0,
        profil = ProfilPengguna(),
        peluangPenjimatan = PeluangPenjimatan(
            sudahSifarCukai = false,
            jumlahBakiBolehTuntut = 5000.0,
            potensiPenjimatanMaksimum = 300.0,
        ),
    )
    CufukaifaiTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AnggaranCukaiCard(
                    anggaran = sample,
                    onPress = {},
                    onPressMuatNaikSlip = {},
                )
                AnggaranCukaiCard(
                    anggaran = sample.copy(
                        statusBaki = StatusBakiCukai.BAKI_BAYAR,
                        amaunBakiAtauPulangan = 320.0,
                        peluangPenjimatan = PeluangPenjimatan(
                            sudahSifarCukai = true,
                            jumlahBakiBolehTuntut = 3000.0,
                            potensiPenjimatanMaksimum = 0.0,
                        ),
                    ),
                    onPress = {},
                    onPressMuatNaikSlip = {},
                )
                AnggaranCukaiCard(
                    anggaran = null,
                    onPress = {},
                    onPressMuatNaikSlip = {},
                )
            }
        }
    }
}
