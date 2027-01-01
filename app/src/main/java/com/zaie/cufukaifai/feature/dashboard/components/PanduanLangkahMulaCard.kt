package com.zaie.cufukaifai.feature.dashboard.components

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R.string.*
import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.SlipGaji
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.util.tarikhHariIni
import com.zaie.cufukaifai.ui.icons.FeatherChevronRight
import com.zaie.cufukaifai.ui.icons.FeatherX
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme

data class StatusLangkahMula(
    val adaTahunTaksiran: Boolean = false,
    val adaKategoriPelepasan: Boolean = false,
    val adaSlipGaji: Boolean = false,
    val adaResitPertama: Boolean = false,
) {
    val bilanganSelesai: Int
        get() = listOf(adaTahunTaksiran, adaKategoriPelepasan, adaSlipGaji, adaResitPertama).count { it }
    val jumlahLangkah: Int get() = 4
    val semuaSelesai: Boolean get() = bilanganSelesai == jumlahLangkah
    val kemajuan: Float get() = bilanganSelesai.toFloat() / jumlahLangkah.toFloat()
}

data class SejarahLangkahMula(
    val adaSlipManaManaTahun: Boolean = false,
    val adaResitManaManaTahun: Boolean = false,
    val adaRekodTahunLain: Boolean = false,
) {
    val adalahPenggunaLama: Boolean
        get() = adaRekodTahunLain || (adaSlipManaManaTahun && adaResitManaManaTahun)
}

fun nilaiSejarahLangkahMula(
    slips: List<SlipGaji>,
    resits: List<Resit>,
    tahunList: List<TahunTaksiran>,
    tahunSemasa: Int = tarikhHariIni().year,
): SejarahLangkahMula {
    val idTahunSemasa = tahunList
        .filter { it.tahun == tahunSemasa }
        .map { it.id }
        .toSet()
    val adaSlipTahunLain = slips.any { it.tahunId !in idTahunSemasa }
    val adaResitTahunLain = resits.any { it.tarikh.year != tahunSemasa }
    return SejarahLangkahMula(
        adaSlipManaManaTahun = slips.isNotEmpty(),
        adaResitManaManaTahun = resits.isNotEmpty(),
        adaRekodTahunLain = adaSlipTahunLain || adaResitTahunLain,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PanduanLangkahMulaCard(
    status: StatusLangkahMula,
    bolehRekodResit: Boolean,
    onPressTambahTahun: () -> Unit,
    onPressUrusKategori: () -> Unit,
    onPressMuatNaikSlip: () -> Unit,
    onPressTambahResit: () -> Unit,
    onPressBukaPanduan: () -> Unit,
    onPressTutup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motionScheme = MaterialTheme.motionScheme
    val animatedProgress by animateFloatAsState(
        targetValue = status.kemajuan,
        animationSpec = motionScheme.slowSpatialSpec(),
        label = "langkahMulaProgress",
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = motionScheme.defaultSpatialSpec()),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = langkah_mula_tajuk(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = langkah_mula_kemajuan(status.bilanganSelesai, status.jumlahLangkah),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                IconButton(
                    onClick = onPressTutup,
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(
                        imageVector = FeatherX,
                        contentDescription = langkah_mula_cd_tutup(),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearWavyProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LangkahMulaRow(
                    nombor = 1,
                    tajuk = langkah_mula_1_tajuk(),
                    penerangan = langkah_mula_1_desc(),
                    selesai = status.adaTahunTaksiran,
                    aktif = true,
                    onPress = onPressTambahTahun,
                )
                LangkahMulaRow(
                    nombor = 2,
                    tajuk = langkah_mula_2_tajuk(),
                    penerangan = langkah_mula_2_desc(),
                    selesai = status.adaKategoriPelepasan,
                    aktif = status.adaTahunTaksiran,
                    onPress = onPressUrusKategori,
                )
                LangkahMulaRow(
                    nombor = 3,
                    tajuk = langkah_mula_3_tajuk(),
                    penerangan = langkah_mula_3_desc(),
                    selesai = status.adaSlipGaji,
                    aktif = status.adaTahunTaksiran,
                    onPress = onPressMuatNaikSlip,
                )
                LangkahMulaRow(
                    nombor = 4,
                    tajuk = langkah_mula_4_tajuk(),
                    penerangan = langkah_mula_4_desc(),
                    selesai = status.adaResitPertama,
                    aktif = status.adaTahunTaksiran && status.adaKategoriPelepasan && bolehRekodResit,
                    onPress = onPressTambahResit,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            TextButton(
                onClick = onPressBukaPanduan,
                modifier = Modifier.align(Alignment.End).padding(end = 4.dp),
            ) {
                Text(
                    text = langkah_mula_btn_panduan(),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun LangkahMulaRow(
    nombor: Int,
    tajuk: String,
    penerangan: String,
    selesai: Boolean,
    aktif: Boolean,
    onPress: () -> Unit,
) {
    val bolehTekan = aktif && !selesai
    val alpha = when {
        selesai -> 0.65f
        aktif -> 1f
        else -> 0.45f
    }

    Surface(
        onClick = onPress,
        enabled = bolehTekan,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = if (bolehTekan) {
            MaterialTheme.colorScheme.surfaceContainerLowest
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            selesai -> MaterialTheme.colorScheme.primary
                            aktif -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerHighest
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (selesai) "✓" else nombor.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        selesai -> MaterialTheme.colorScheme.onPrimary
                        aktif -> MaterialTheme.colorScheme.onPrimaryContainer
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = tajuk,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                    textDecoration = if (selesai) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = penerangan,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (bolehTekan) {
                Icon(
                    imageVector = FeatherChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Preview(name = "0/4 Light", showBackground = true)
@Preview(name = "0/4 Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PanduanLangkahMulaKosongPreview() {
    CufukaifaiTheme {
        Surface {
            PanduanLangkahMulaCard(
                status = StatusLangkahMula(),
                bolehRekodResit = true,
                onPressTambahTahun = {},
                onPressUrusKategori = {},
                onPressMuatNaikSlip = {},
                onPressTambahResit = {},
                onPressBukaPanduan = {},
                onPressTutup = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "2/4 Separuh", showBackground = true)
@Composable
private fun PanduanLangkahMulaSeparuhPreview() {
    CufukaifaiTheme {
        Surface {
            PanduanLangkahMulaCard(
                status = StatusLangkahMula(
                    adaTahunTaksiran = true,
                    adaKategoriPelepasan = true,
                ),
                bolehRekodResit = true,
                onPressTambahTahun = {},
                onPressUrusKategori = {},
                onPressMuatNaikSlip = {},
                onPressTambahResit = {},
                onPressBukaPanduan = {},
                onPressTutup = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "3/4 Hampir Siap", showBackground = true)
@Composable
private fun PanduanLangkahMulaHampirSiapPreview() {
    CufukaifaiTheme {
        Surface {
            PanduanLangkahMulaCard(
                status = StatusLangkahMula(
                    adaTahunTaksiran = true,
                    adaKategoriPelepasan = true,
                    adaSlipGaji = true,
                ),
                bolehRekodResit = false,
                onPressTambahTahun = {},
                onPressUrusKategori = {},
                onPressMuatNaikSlip = {},
                onPressTambahResit = {},
                onPressBukaPanduan = {},
                onPressTutup = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
