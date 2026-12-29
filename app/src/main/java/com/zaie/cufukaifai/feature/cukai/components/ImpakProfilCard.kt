package com.zaie.cufukaifai.feature.cukai.components

import android.content.res.Configuration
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
import androidx.compose.foundation.layout.width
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
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.ui.icons.FeatherEdit2
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsPerson
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImpakProfilCard(
    anggaran: AnggaranCukai,
    onPressUbahProfil: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profil = anggaran.profil
    val statusText = when (profil.statusPerkahwinan) {
        StatusPerkahwinan.BUJANG -> R.string.eksport_doc_status_single()
        StatusPerkahwinan.BERKAHWIN -> if (profil.pasanganTiadaPendapatan) {
            R.string.eksport_doc_status_married_no_income()
        } else {
            R.string.eksport_doc_status_married()
        }
    }
    val anakText = if (profil.bilanganAnak > 0) {
        R.string.cukai_impak_anak_count(profil.bilanganAnak)
    } else {
        R.string.cukai_impak_tiada_anak()
    }
    val okuLabel = R.string.cukai_impak_oku()
    val tagProfil = buildList {
        add(statusText)
        add(anakText)
        if (profil.isOku) {
            add(okuLabel)
        }
    }

    val marginalInt = anggaran.kadarMarginal.toInt()
    val tipMarginal = if (anggaran.cukaiBersih > 0.0) {
        R.string.cukai_impak_tip_nonzero(marginalInt)
    } else {
        R.string.cukai_impak_tip_zero()
    }

    Card(
        modifier = modifier.fillMaxWidth(),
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = FluentuiSystemIconsPerson,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = R.string.cukai_impak_title(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                tagProfil.forEach { tag ->
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = if (anggaran.penjimatanProfil > 0.0) {
                            R.string.cukai_impak_jimat(anggaran.penjimatanProfil.formatRM())
                        } else {
                            R.string.cukai_impak_tiada_jimat()
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = tipMarginal,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            FilledTonalButton(
                onClick = onPressUbahProfil,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = FeatherEdit2,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(R.string.cukai_impak_btn_ubah())
            }
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ImpakProfilCardPreview() {
    val sample = sampleAnggaranCukaiPreview()
    CufukaifaiTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ImpakProfilCard(
                    anggaran = sample,
                    onPressUbahProfil = {},
                )
                ImpakProfilCard(
                    anggaran = sample.copy(
                        cukaiBersih = 0.0,
                        penjimatanProfil = 0.0,
                        kadarMarginal = 0.0,
                        profil = ProfilPengguna(),
                    ),
                    onPressUbahProfil = {},
                )
            }
        }
    }
}
