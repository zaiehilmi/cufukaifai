package com.zaie.cufukaifai.feature.cukai.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.core.domain.model.AnggaranCukai
import com.zaie.cufukaifai.core.domain.model.ModPengiraanCukai
import com.zaie.cufukaifai.core.domain.model.PecahanBanjaranCukai
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.StatusBakiCukai
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeroAnggaranCukaiCard(
    anggaran: AnggaranCukai,
    modifier: Modifier = Modifier,
) {
    val [containerColor, contentColor, labelStatus] = when (anggaran.statusBaki) {
        StatusBakiCukai.PULANGAN -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            "Anggaran Pulangan (Refund)",
        )

        StatusBakiCukai.BAKI_BAYAR -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            "Anggaran Baki Perlu Dibayar",
        )

        StatusBakiCukai.SEIMBANG -> Triple(
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurface,
            "Anggaran Cukai Seimbang",
        )
    }

    val kadarEfektifText = String.format(Locale.US, "%.2f%%", anggaran.kadarEfektif)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
        ) {
            Text(
                text = labelStatus,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor.copy(alpha = 0.8f),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = anggaran.amaunBakiAtauPulangan.formatRM(),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = contentColor,
            )
            Spacer(modifier = Modifier.height(14.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MetricChip(
                    text = "Tangga ${anggaran.kadarMarginal.toInt()}%",
                    contentColor = contentColor,
                )
                MetricChip(
                    text = "Kadar Efektif $kadarEfektifText",
                    contentColor = contentColor,
                )
            }
        }
    }
}

@Composable
private fun MetricChip(
    text: String,
    contentColor: androidx.compose.ui.graphics.Color,
) {
    Surface(
        shape = CircleShape,
        color = contentColor.copy(alpha = 0.14f),
        contentColor = contentColor,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

internal fun sampleAnggaranCukaiPreview(): AnggaranCukai = AnggaranCukai(
    tahun = 2026,
    bilBulanSlipUnik = 6,
    modAktif = ModPengiraanCukai.UNJURAN,
    bolehTukarMod = true,
    pendapatanTahunan = 84_000.0,
    pelepasanProfil = 24_000.0,
    pelepasanResitDanSocso = 3_500.0,
    pelepasanKwspAuto = 4_000.0,
    jumlahPelepasan = 31_500.0,
    pendapatanBercukai = 52_500.0,
    cukaiKasar = 1_775.0,
    pecahanBanjaran = listOf(
        PecahanBanjaranCukai(
            hadBawah = 0.0,
            hadAtas = 5_000.0,
            kadarPeratus = 0.0,
            jumlahBercukai = 5_000.0,
            cukaiBanjaran = 0.0,
        ),
        PecahanBanjaranCukai(
            hadBawah = 5_000.0,
            hadAtas = 20_000.0,
            kadarPeratus = 1.0,
            jumlahBercukai = 15_000.0,
            cukaiBanjaran = 150.0,
        ),
        PecahanBanjaranCukai(
            hadBawah = 20_000.0,
            hadAtas = 35_000.0,
            kadarPeratus = 3.0,
            jumlahBercukai = 15_000.0,
            cukaiBanjaran = 450.0,
        ),
        PecahanBanjaranCukai(
            hadBawah = 35_000.0,
            hadAtas = 50_000.0,
            kadarPeratus = 6.0,
            jumlahBercukai = 15_000.0,
            cukaiBanjaran = 900.0,
        ),
        PecahanBanjaranCukai(
            hadBawah = 50_000.0,
            hadAtas = 70_000.0,
            kadarPeratus = 11.0,
            jumlahBercukai = 2_500.0,
            cukaiBanjaran = 275.0,
        ),
    ),
    rebatIndividu = 0.0,
    rebatPasangan = 0.0,
    rebatZakatDanLain = 300.0,
    jumlahRebatDipakai = 300.0,
    cukaiBersih = 1_475.0,
    pcbTahunan = 2_100.0,
    statusBaki = StatusBakiCukai.PULANGAN,
    amaunBakiAtauPulangan = 625.0,
    kadarMarginal = 11.0,
    kadarEfektif = 1.76,
    penjimatanProfil = 1_425.0,
    profil = ProfilPengguna(
        statusPerkahwinan = StatusPerkahwinan.BERKAHWIN,
        pasanganTiadaPendapatan = true,
        bilanganAnak = 2,
        isOku = true,
    ),
    peluangPenjimatan = samplePeluangPenjimatanPreview(),
)

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HeroAnggaranCukaiCardPreview() {
    val sample = sampleAnggaranCukaiPreview()
    CufukaifaiTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HeroAnggaranCukaiCard(anggaran = sample)
                HeroAnggaranCukaiCard(
                    anggaran = sample.copy(
                        statusBaki = StatusBakiCukai.BAKI_BAYAR,
                        amaunBakiAtauPulangan = 420.0,
                    ),
                )
                HeroAnggaranCukaiCard(
                    anggaran = sample.copy(
                        statusBaki = StatusBakiCukai.SEIMBANG,
                        amaunBakiAtauPulangan = 0.0,
                    ),
                )
            }
        }
    }
}
