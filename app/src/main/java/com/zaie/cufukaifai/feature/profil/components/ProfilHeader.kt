package com.zaie.cufukaifai.feature.profil.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsPerson
import com.zaie.cufukaifai.ui.invoke

@Composable
fun ProfilHeader(
    profile: ProfilPengguna,
    tahunAktif: Int? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            imageVector = FluentuiSystemIconsPerson,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = Color.Unspecified,
        )
        Column {
            Text(
                text = when (profile.statusPerkahwinan) {
                    StatusPerkahwinan.BUJANG -> R.string.suaikenal_kahwin_bujang()
                    StatusPerkahwinan.BERKAHWIN -> R.string.suaikenal_kahwin_berkahwin()
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            val taLabel = tahunAktif?.let { R.string.dashboard_ta_short(it) }
            val pasanganLabel = R.string.profil_edit_pasangan_tiada()
            val anakLabel = R.string.cukai_impak_anak_count(profile.bilanganAnak)
            val okuLabel = R.string.cukai_impak_oku()
            val tiadaTanggunganLabel = R.string.profil_tiada_tanggungan()
            Text(
                text = buildList {
                    if (taLabel != null) add(taLabel)
                    if (profile.statusPerkahwinan == StatusPerkahwinan.BERKAHWIN && profile.pasanganTiadaPendapatan) {
                        add(pasanganLabel)
                    }
                    if (profile.bilanganAnak > 0) add(anakLabel)
                    if (profile.isOku) add(okuLabel)
                    if (size <= (if (tahunAktif != null) 1 else 0)) add(tiadaTanggunganLabel)
                }.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
