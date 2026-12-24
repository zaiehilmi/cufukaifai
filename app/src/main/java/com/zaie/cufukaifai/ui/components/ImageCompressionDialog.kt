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
import com.zaie.cufukaifai.core.util.ImageUtils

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
                "Kecilkan Saiz Gambar?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Gambar anda agak besar (${ImageUtils.bytesToSizeString(originalBytes)}). " +
                            "Adakah anda mahu mengecilkan saiznya kepada ${
                                ImageUtils.bytesToSizeString(
                                    compressedBytes
                                )
                            } " +
                            "untuk penjimatan ruang?",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Pratinjau gambar dikecilkan:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                AsyncImage(
                    model = compressedBytes,
                    contentDescription = "Pratinjau mampatan",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(MaterialTheme.shapes.large),
                    contentScale = ContentScale.Crop
                )

                Text(
                    text = "Boleh nampak butiran penting lagi tak? Jika tidak, pilih 'Guna Asal'.",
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
                Text("Ya, Kecilkan")
            }
        },
        dismissButton = {
            TextButton(
                onClick = { onConfirm(false) }
            ) {
                Text("Guna Asal")
            }
        },
        shape = MaterialTheme.shapes.extraLarge
    )
}
