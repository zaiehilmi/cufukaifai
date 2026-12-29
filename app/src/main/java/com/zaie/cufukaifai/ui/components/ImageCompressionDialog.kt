package com.zaie.cufukaifai.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.util.ImageUtils
import com.zaie.cufukaifai.ui.invoke

@Composable
fun ImageCompressionDialog(
    originalBytes: ByteArray,
    compressedBytes: ByteArray,
    onConfirm: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                R.string.mampat_tajuk(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = R.string.mampat_penerangan(
                        ImageUtils.bytesToSizeString(originalBytes),
                        ImageUtils.bytesToSizeString(compressedBytes),
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = R.string.mampat_label_pratonton(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                AsyncImage(
                    model = compressedBytes,
                    contentDescription = R.string.mampat_cd_pratonton(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(MaterialTheme.shapes.large),
                    contentScale = ContentScale.Crop
                )

                Text(
                    text = R.string.mampat_nota(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(true) },
                shape = MaterialTheme.shapes.medium
            ) {
                Text(R.string.mampat_btn_ya())
            }
        },
        dismissButton = {
            TextButton(
                onClick = { onConfirm(false) }
            ) {
                Text(R.string.mampat_btn_asal())
            }
        },
        shape = MaterialTheme.shapes.extraLarge
    )
}
