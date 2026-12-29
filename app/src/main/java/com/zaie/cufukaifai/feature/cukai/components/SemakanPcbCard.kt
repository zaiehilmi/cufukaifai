package com.zaie.cufukaifai.feature.cukai.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.model.PuncaSemakanPcb
import com.zaie.cufukaifai.core.domain.model.SemakanPcb
import com.zaie.cufukaifai.core.domain.model.StatusSemakanPcb
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import kotlin.math.abs

@Composable
fun SemakanPcbCard(
    semakan: SemakanPcb,
    onPressUbahProfil: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val [containerColor, contentColor] = when (semakan.status) {
        StatusSemakanPcb.TERLEBIH_POTONG ->
            MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer

        StatusSemakanPcb.TERKURANG_POTONG ->
            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer

        StatusSemakanPcb.SELARAS ->
            MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurface
    }

    val bezaBulananAbs = abs(semakan.bezaBulanan).formatRM()
    val tajuk = when (semakan.status) {
        StatusSemakanPcb.TERLEBIH_POTONG -> R.string.cukai_pcb_terlebih(bezaBulananAbs)
        StatusSemakanPcb.TERKURANG_POTONG -> R.string.cukai_pcb_terkurang(bezaBulananAbs)
        StatusSemakanPcb.SELARAS -> R.string.cukai_pcb_selaras()
    }

    val penerangan = when (semakan.punca) {
        PuncaSemakanPcb.CUKAI_SIFAR_PCB_MASIH_DIPOTONG -> R.string.cukai_pcb_punca_sifar()
        PuncaSemakanPcb.PROFIL_KELUARGA_OKU_BELUM_KEMASKINI -> R.string.cukai_pcb_punca_profil()
        PuncaSemakanPcb.PELEPASAN_ATAU_ZAKAT_TP1 -> R.string.cukai_pcb_punca_tp1()
        PuncaSemakanPcb.PCB_KURANG_DARIPADA_ANGGARAN -> R.string.cukai_pcb_punca_kurang()
        null -> R.string.cukai_pcb_punca_selaras()
    }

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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = R.string.cukai_pcb_label(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = contentColor.copy(alpha = 0.75f),
                )
                Text(
                    text = tajuk,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PetakPerbandinganPcb(
                    label = R.string.cukai_pcb_semasa_bln(),
                    nilai = semakan.pcbBulananPurata.formatRM(),
                    contentColor = contentColor,
                    modifier = Modifier.weight(1f),
                )
                PetakPerbandinganPcb(
                    label = R.string.cukai_pcb_anggaran_bln(),
                    nilai = semakan.cukaiBulananAnggaran.formatRM(),
                    contentColor = contentColor,
                    modifier = Modifier.weight(1f),
                )
            }

            Text(
                text = penerangan,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.9f),
            )

            if (semakan.adalahUnjuran && semakan.bilBulanRujukan < 3) {
                Text(
                    text = R.string.cukai_pcb_nota_unjuran(semakan.bilBulanRujukan),
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.75f),
                )
            }

            if (semakan.punca == PuncaSemakanPcb.PROFIL_KELUARGA_OKU_BELUM_KEMASKINI) {
                FilledTonalButton(
                    onClick = onPressUbahProfil,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(R.string.cukai_pcb_btn_semak_profil())
                }
            }
        }
    }
}

@Composable
private fun PetakPerbandinganPcb(
    label: String,
    nilai: String,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = contentColor.copy(alpha = 0.12f),
        contentColor = contentColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.8f),
            )
            Text(
                text = nilai,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor,
            )
        }
    }
}

internal fun sampleSemakanPcbTerlebihPreview() = SemakanPcb(
    status = StatusSemakanPcb.TERLEBIH_POTONG,
    pcbBulananPurata = 320.0,
    cukaiBulananAnggaran = 140.0,
    bezaBulanan = 180.0,
    bezaTahunan = 2_160.0,
    punca = PuncaSemakanPcb.PROFIL_KELUARGA_OKU_BELUM_KEMASKINI,
    bilBulanRujukan = 2,
    adalahUnjuran = true,
)

@Preview(name = "Terlebih & Cukai Sifar - Light", showBackground = true)
@Preview(name = "Terlebih & Cukai Sifar - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Skrin Kecil", showBackground = true, widthDp = 320)
@Composable
private fun SemakanPcbCardTerlebihPreview() {
    CufukaifaiTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SemakanPcbCard(
                    semakan = sampleSemakanPcbTerlebihPreview(),
                    onPressUbahProfil = {},
                )
                SemakanPcbCard(
                    semakan = SemakanPcb(
                        status = StatusSemakanPcb.TERLEBIH_POTONG,
                        pcbBulananPurata = 120.0,
                        cukaiBulananAnggaran = 0.0,
                        bezaBulanan = 120.0,
                        bezaTahunan = 1_440.0,
                        punca = PuncaSemakanPcb.CUKAI_SIFAR_PCB_MASIH_DIPOTONG,
                        bilBulanRujukan = 6,
                        adalahUnjuran = true,
                    ),
                    onPressUbahProfil = {},
                )
            }
        }
    }
}

@Preview(name = "Terkurang - Light", showBackground = true)
@Preview(name = "Terkurang - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SemakanPcbCardTerkurangPreview() {
    CufukaifaiTheme {
        Surface {
            SemakanPcbCard(
                semakan = SemakanPcb(
                    status = StatusSemakanPcb.TERKURANG_POTONG,
                    pcbBulananPurata = 95.0,
                    cukaiBulananAnggaran = 245.0,
                    bezaBulanan = -150.0,
                    bezaTahunan = -1_800.0,
                    punca = PuncaSemakanPcb.PCB_KURANG_DARIPADA_ANGGARAN,
                    bilBulanRujukan = 12,
                    adalahUnjuran = false,
                ),
                onPressUbahProfil = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
