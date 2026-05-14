package io.zaie.cufukaifai.feature.dashboard.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.ui.icons.FeatherX

@Composable
fun DeadlineBanner(
    tarikhDeadline: String,
    hariSebelumDeadline: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        ),
        shape = MaterialTheme.shapes.large,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "⏰ Deadline e-BE menghampiri",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = if (hariSebelumDeadline > 0)
                        "$hariSebelumDeadline hari lagi sebelum $tarikhDeadline"
                    else
                        "Tarikh akhir: $tarikhDeadline",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                )
            }

            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = FeatherX,
                    contentDescription = "Tutup",
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}