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
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsPerson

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
                    StatusPerkahwinan.BUJANG -> "Bujang"
                    StatusPerkahwinan.BERKAHWIN -> "Berkahwin"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = buildList {
                    if (tahunAktif != null) add("TA $tahunAktif")
                    if (profile.statusPerkahwinan == StatusPerkahwinan.BERKAHWIN && profile.pasanganTiadaPendapatan) {
                        add("Pasangan tiada pendapatan")
                    }
                    if (profile.bilanganAnak > 0) add("${profile.bilanganAnak} anak")
                    if (profile.isOku) add("OKU")
                    if (size <= (if (tahunAktif != null) 1 else 0)) add("Tiada tanggungan")
                }.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
