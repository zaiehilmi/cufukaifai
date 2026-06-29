package io.zaie.cufukaifai.feature.profil.slipGaji.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.core.util.formatRM
import io.zaie.cufukaifai.feature.profil.slipGaji.SlipGajiDisplay
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsBookCoinsOutlined

@Composable
fun SlipGajiCard(
    slip: SlipGajiDisplay,
    onPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onPress,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                imageVector = FluentuiSystemIconsBookCoinsOutlined,
                contentDescription = null,
                tint = if (slip.adaDokumen)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(24.dp),
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${slip.bulan} ${slip.tahun}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = slip.namaMajikan,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = slip.gajiKasar.formatRM(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!slip.adaDokumen) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Tiada dokumen",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    )
                }
            }
        }
    }
}
