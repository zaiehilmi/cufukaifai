package com.zaie.cufukaifai.ui.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.model.PelepasanItemModel
import com.zaie.cufukaifai.core.util.formatRM
import com.zaie.cufukaifai.ui.icons.FeatherChevronDown
import com.zaie.cufukaifai.ui.icons.FeatherChevronRight
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme

@Composable
fun KategoriTidakBerkaitanSection(
    items: List<PelepasanItemModel>,
    isExpanded: Boolean,
    onPressToggle: () -> Unit,
    onPressItem: (PelepasanItemModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return

    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(300),
        label = "tidakBerkaitanChevron",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(tween(300)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    if (isExpanded) RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = 0.dp,
                        bottomEnd = 0.dp,
                    ) else MaterialTheme.shapes.large
                )
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .clickable(onClick = onPressToggle)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = R.string.tidak_berkaitan_tajuk(items.size),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = R.string.tidak_berkaitan_subtajuk(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
            }

            Icon(
                imageVector = FeatherChevronDown,
                contentDescription = if (isExpanded) R.string.common_tutup() else R.string.common_buka(),
                modifier = Modifier
                    .size(20.dp)
                    .rotate(rotationAngle),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(tween(300)),
            exit = shrinkVertically(tween(300)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(
                            topStart = 0.dp,
                            topEnd = 0.dp,
                            bottomStart = 16.dp,
                            bottomEnd = 16.dp,
                        )
                    )
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                items.forEachIndexed { index, item ->
                    KategoriTidakBerkaitanRow(
                        item = item,
                        onPress = { onPressItem(item) },
                    )
                    if (index < items.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(1.dp)
                                .background(
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KategoriTidakBerkaitanRow(
    item: PelepasanItemModel,
    onPress: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPress)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = item.nama,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = R.string.pelepasan_label_had(item.hadMaksimum.formatRM().removePrefix("RM ")),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
                item.sebabTidakBerkaitan?.let { sebab ->
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ) {
                        Text(
                            text = sebab,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }

        Icon(
            imageVector = FeatherChevronRight,
            contentDescription = R.string.common_lihat_butiran(),
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
    }
}

@Preview(name = "Tertutup - Light", showBackground = true)
@Preview(name = "Tertutup - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun KategoriTidakBerkaitanClosedPreview() {
    CufukaifaiTheme {
        Surface {
            KategoriTidakBerkaitanSection(
                items = sampleTidakBerkaitanPreview(),
                isExpanded = false,
                onPressToggle = {},
                onPressItem = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "Terbuka - Light", showBackground = true)
@Preview(name = "Terbuka - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun KategoriTidakBerkaitanExpandedPreview() {
    CufukaifaiTheme {
        Surface {
            KategoriTidakBerkaitanSection(
                items = sampleTidakBerkaitanPreview(),
                isExpanded = true,
                onPressToggle = {},
                onPressItem = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

private fun sampleTidakBerkaitanPreview() = listOf(
    PelepasanItemModel(
        id = "kat-sspn",
        kod = "SSPN",
        nama = "Simpanan Bersih SSPN",
        hadMaksimum = 8000.0,
        jumlahDiguna = 0.0,
        sebabTidakBerkaitan = "Memerlukan tanggungan anak",
    ),
    PelepasanItemModel(
        id = "kat-oku",
        kod = "PERALATAN_OKU",
        nama = "Peralatan Sokongan Asas OKU",
        hadMaksimum = 6000.0,
        jumlahDiguna = 0.0,
        sebabTidakBerkaitan = "Khusus untuk individu OKU",
    ),
)
