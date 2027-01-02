package com.zaie.cufukaifai.feature.pelepasan.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme

@Composable
fun KesimpulanUtamaRebatCard(
    item: KategoriRebat,
    onPress: () -> Unit
) {
    val adaTerkumpul = item.jumlahTerkumpul > 0.0

    Card(
        onClick = onPress,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )

                if (adaTerkumpul) {
                    Spacer(modifier = Modifier.width(8.dp))
                    PelepasanPenuhLottie(modifier = Modifier.size(28.dp))
                }
            }

            if (!item.deskripsiRingkas.isNullOrBlank()) {
                Text(
                    text = item.deskripsiRingkas!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = R.string.pelepasan_jumlah_terkumpul(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = item.jumlahTerkumpul.formatRM(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun KesimpulanUtamaRebatCardPreview() {
    CufukaifaiTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                KesimpulanUtamaRebatCard(
                    item = KategoriRebat(
                        id = "1",
                        tahunId = "2027",
                        nama = "Zakat & Fitrah",
                        deskripsiRingkas = "Potongan rebat penuh cukai",
                        jumlahTerkumpul = 0.0,
                    ),
                    onPress = {},
                )
                KesimpulanUtamaRebatCard(
                    item = KategoriRebat(
                        id = "2",
                        tahunId = "2027",
                        nama = "Zakat Pendapatan",
                        deskripsiRingkas = "Resit rasmi pusat zakat negeri",
                        jumlahTerkumpul = 400.0,
                    ),
                    onPress = {},
                )
            }
        }
    }
}
