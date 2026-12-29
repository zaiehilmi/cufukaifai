package com.zaie.cufukaifai.feature.dashboard.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R.string.dashboard_empty_desc
import com.zaie.cufukaifai.R.string.dashboard_empty_title
import com.zaie.cufukaifai.ui.icons.HeroiconsPuzzlePieceOutlined
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme

@Composable
fun PaparanPelepasanKosong(
    modifier: Modifier = Modifier,
    teksButang: String? = null,
    onPressTindakan: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            imageVector = HeroiconsPuzzlePieceOutlined,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
        )
        Text(
            text = dashboard_empty_title(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = dashboard_empty_desc(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
        if (teksButang != null && onPressTindakan != null) {
            Button(
                onClick = onPressTindakan,
                shape = MaterialTheme.shapes.extraLarge,
            ) {
                Text(teksButang)
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PaparanPelepasanKosongPreview() {
    CufukaifaiTheme {
        Surface {
            Column {
                PaparanPelepasanKosong(
                    teksButang = "Tambah Tahun Taksiran",
                    onPressTindakan = {},
                )
                PaparanPelepasanKosong(
                    teksButang = "Urus Kategori",
                    onPressTindakan = {},
                )
            }
        }
    }
}
