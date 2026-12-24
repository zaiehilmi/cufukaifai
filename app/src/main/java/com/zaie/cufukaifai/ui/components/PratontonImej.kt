package com.zaie.cufukaifai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsImageOff

@Composable
fun PratontonImej(
    modifier: Modifier = Modifier,
    gambar: String? = null,
    keteranganTiadaGambar: String = "Tiada gambar",
    height: androidx.compose.ui.unit.Dp = 240.dp,
    onPress: (() -> Unit)? = null
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(MaterialTheme.colorScheme.outlineVariant)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (onPress != null) Modifier.clickable { onPress() } else Modifier),
            contentAlignment = Alignment.Center
        ) {
            if (gambar.isNullOrBlank()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        modifier = Modifier.size(30.dp),
                        imageVector = FluentuiSystemIconsImageOff,
                        contentDescription = null,
                        tint = Color.Unspecified
                    )
                    Text(
                        text = keteranganTiadaGambar,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                AsyncImage(
                    model = gambar,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(
                                alpha = 0.7f
                            )
                        )
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Tekan untuk besarkan",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}
