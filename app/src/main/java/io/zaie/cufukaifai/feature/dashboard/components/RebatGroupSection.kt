package io.zaie.cufukaifai.feature.dashboard.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.core.domain.model.KategoriRebat
import io.zaie.cufukaifai.core.util.formatRM
import io.zaie.cufukaifai.ui.components.TextHeaderSection

@Composable
fun RebatGroupSection(
    modifier: Modifier = Modifier,
    items: List<KategoriRebat>,
    onTapItem: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextHeaderSection(
            modifier = Modifier.padding(horizontal = 20.dp),
            title = "Perincian rebat"
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items) { item ->
                CompactPengecualianCard(
                    item = item,
                    onPress = { onTapItem(item.id) }
                )
            }
        }
    }
}

@Composable
private fun CompactPengecualianCard(
    item: KategoriRebat,
    onPress: () -> Unit
) {
    Card(
        onClick = onPress,
        modifier = Modifier
            .width(200.dp)
            .height(110.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = item.nama,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = item.jumlahTerkumpul.formatRM(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
