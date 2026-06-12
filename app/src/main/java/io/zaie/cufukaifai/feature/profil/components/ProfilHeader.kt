package io.zaie.cufukaifai.feature.profil.components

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
import io.zaie.cufukaifai.feature.suaikenal.model.MaritalStatus
import io.zaie.cufukaifai.feature.suaikenal.model.UserProfile
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsPerson

@Composable
fun ProfilHeader(
    profile: UserProfile,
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
                text = when (profile.maritalStatus) {
                    MaritalStatus.SINGLE -> "Bujang"
                    MaritalStatus.MARRIED -> "Berkahwin"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = buildList {
                    if (profile.childCount > 0) add("${profile.childCount} anak")
                    if (profile.isOku) add("OKU")
                    if (isEmpty()) add("Tiada tanggungan")
                }.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
