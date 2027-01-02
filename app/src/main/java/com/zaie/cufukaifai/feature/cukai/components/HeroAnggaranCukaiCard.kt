package com.zaie.cufukaifai.feature.cukai.components

import android.content.res.Configuration
import androidx.annotation.RawRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.model.AnggaranCukai
import com.zaie.cufukaifai.core.domain.model.ModPengiraanCukai
import com.zaie.cufukaifai.core.domain.model.PecahanBanjaranCukai
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.StatusBakiCukai
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import java.util.Locale

enum class InfoKadarCukai {
    MARGINAL,
    EFEKTIF,
}

@Composable
fun HeroAnggaranCukaiCard(
    anggaran: AnggaranCukai,
    modifier: Modifier = Modifier,
    initialInfoAktif: InfoKadarCukai? = null,
) {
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

    val peneranganStatus = when (anggaran.statusBaki) {
        StatusBakiCukai.PULANGAN -> R.string.cukai_hero_desc_pulangan()
        StatusBakiCukai.BAKI_BAYAR -> R.string.cukai_hero_desc_baki()
        StatusBakiCukai.SEIMBANG -> R.string.cukai_hero_desc_seimbang()
    }

    val marginalInt = anggaran.kadarMarginal.toInt()
    val kadarEfektifText = String.format(Locale.US, "%.2f%%", anggaran.kadarEfektif)
    var infoAktif by rememberSaveable { mutableStateOf(initialInfoAktif) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()),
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
                .padding(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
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
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = peneranganStatus,
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor.copy(alpha = 0.8f),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                AnimasiStatusCukai(
                    animationRes = when (anggaran.statusBaki) {
                        StatusBakiCukai.PULANGAN -> R.raw.lottie_pulangan_cukai
                        StatusBakiCukai.BAKI_BAYAR -> R.raw.lottie_baki_bayar
                        StatusBakiCukai.SEIMBANG -> R.raw.lottie_seimbang
                    },
                    modifier = Modifier.size(96.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricTile(
                    label = R.string.cukai_label_tangga(),
                    nilai = "$marginalInt%",
                    contentColor = contentColor,
                    selected = infoAktif == InfoKadarCukai.MARGINAL,
                    onPress = {
                        infoAktif = if (infoAktif == InfoKadarCukai.MARGINAL) {
                            null
                        } else {
                            InfoKadarCukai.MARGINAL
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = R.string.cukai_label_efektif(),
                    nilai = kadarEfektifText,
                    contentColor = contentColor,
                    selected = infoAktif == InfoKadarCukai.EFEKTIF,
                    onPress = {
                        infoAktif = if (infoAktif == InfoKadarCukai.EFEKTIF) {
                            null
                        } else {
                            InfoKadarCukai.EFEKTIF
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            AnimatedVisibility(visible = infoAktif != null) {
                val aktif = infoAktif ?: return@AnimatedVisibility
                InfoKadarBox(
                    infoAktif = aktif,
                    marginalInt = marginalInt,
                    kadarEfektifText = kadarEfektifText,
                    cukaiBersihText = anggaran.cukaiBersih.formatRM(),
                    pendapatanTahunanText = anggaran.pendapatanTahunan.formatRM(),
                    contentColor = contentColor,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    nilai: String,
    contentColor: Color,
    selected: Boolean,
    onPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onPress,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = contentColor.copy(alpha = if (selected) 0.24f else 0.14f),
        contentColor = contentColor,
        border = if (selected) BorderStroke(1.dp, contentColor.copy(alpha = 0.45f)) else null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.8f),
                    maxLines = 1,
                )
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(contentColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "i",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                    )
                }
            }
            Text(
                text = nilai,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun InfoKadarBox(
    infoAktif: InfoKadarCukai,
    marginalInt: Int,
    kadarEfektifText: String,
    cukaiBersihText: String,
    pendapatanTahunanText: String,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    val [tajuk, maksud, kegunaan] = when (infoAktif) {
        InfoKadarCukai.MARGINAL -> Triple(
            R.string.cukai_info_marginal_title(marginalInt),
            if (marginalInt > 0) {
                R.string.cukai_info_marginal_desc_nonzero()
            } else {
                R.string.cukai_info_marginal_desc_zero()
            },
            if (marginalInt > 0) {
                R.string.cukai_info_marginal_use_nonzero(marginalInt)
            } else {
                R.string.cukai_info_marginal_use_zero()
            },
        )

        InfoKadarCukai.EFEKTIF -> Triple(
            R.string.cukai_info_efektif_title(kadarEfektifText),
            R.string.cukai_info_efektif_desc(cukaiBersihText, pendapatanTahunanText),
            R.string.cukai_info_efektif_use(),
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = contentColor.copy(alpha = 0.12f),
        contentColor = contentColor,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = tajuk,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = maksud,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.9f),
            )
            Text(
                text = kegunaan,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = contentColor.copy(alpha = 0.9f),
            )
        }
    }
}

@Composable
private fun AnimasiStatusCukai(
    @RawRes animationRes: Int,
    modifier: Modifier = Modifier,
) {
    val isInspectionMode = LocalInspectionMode.current
    var sudahMain by rememberSaveable(animationRes) { mutableStateOf(false) }
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(animationRes)
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = !isInspectionMode && !sudahMain,
        iterations = 1,
    )
    LaunchedEffect(progress) {
        if (progress >= 1f) sudahMain = true
    }
    LottieAnimation(
        composition = composition,
        progress = { if (isInspectionMode || sudahMain) 1f else progress },
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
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
@Preview(name = "Skrin Kecil", showBackground = true, widthDp = 320, uiMode = Configuration.UI_MODE_NIGHT_YES)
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

@Preview(name = "Info Terbuka - Light", showBackground = true)
@Preview(name = "Info Terbuka - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HeroAnggaranCukaiCardInfoPreview() {
    val sample = sampleAnggaranCukaiPreview()
    CufukaifaiTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HeroAnggaranCukaiCard(
                    anggaran = sample.copy(
                        statusBaki = StatusBakiCukai.BAKI_BAYAR,
                        amaunBakiAtauPulangan = 1_707.16,
                        kadarMarginal = 19.0,
                        kadarEfektif = 5.55,
                    ),
                    initialInfoAktif = InfoKadarCukai.MARGINAL,
                )
                HeroAnggaranCukaiCard(
                    anggaran = sample,
                    initialInfoAktif = InfoKadarCukai.EFEKTIF,
                )
            }
        }
    }
}
