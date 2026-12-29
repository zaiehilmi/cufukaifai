package com.zaie.cufukaifai.ui.components

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.util.sekarang
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsReceiptSparklesOutlined
import com.zaie.cufukaifai.ui.invoke
import java.io.File

@Composable
fun DiambilDariGambarBadge(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = FluentuiSystemIconsReceiptSparklesOutlined,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = R.string.imbas_badge_diambil(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
    }
}

fun ciptaUriKamera(context: Context, prefix: String = "imbas"): Uri {
    val dir = File(context.cacheDir, "kamera").apply { mkdirs() }
    val fail = File(dir, "${prefix}_${sekarang().toEpochMilliseconds()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        fail,
    )
}
