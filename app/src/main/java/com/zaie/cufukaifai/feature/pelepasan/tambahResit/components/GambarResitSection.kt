package com.zaie.cufukaifai.feature.pelepasan.tambahResit.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.ui.components.AppLinearWavyProgressIndicator
import com.zaie.cufukaifai.ui.components.ciptaUriKamera
import com.zaie.cufukaifai.ui.icons.FeatherX
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsReceiptSparklesOutlined
import com.zaie.cufukaifai.ui.icons.HeroiconsPhoto
import com.zaie.cufukaifai.ui.invoke
@Composable
fun GambarResitSection(
    gambarUri: Uri?,
    existingGambarUrl: String?,
    gambarNama: String?,
    isScanning: Boolean = false,
    mesejImbas: String? = null,
    onBukaPreview: (() -> Unit)? = null,
    onGambarSelected: (Uri, String) -> Unit,
    onClearGambar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var pendingCameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { onGambarSelected(it, context.getString(R.string.resit_gambar_galeri)) }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            pendingCameraUri?.let { uri ->
                onGambarSelected(uri, context.getString(R.string.resit_gambar_kamera))
            }
        }
    }

    Column(modifier = modifier) {
        Text(
            text = R.string.resit_section_gambar(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (gambarUri != null || existingGambarUrl != null) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = HeroiconsPhoto,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (gambarUri != null) {
                            gambarNama ?: R.string.resit_gambar_dipilih()
                        } else {
                            R.string.resit_gambar_sedia_ada()
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = onClearGambar,
                        modifier = Modifier.size(24.dp),
                    ) {
                        Icon(
                            imageVector = FeatherX,
                            contentDescription = R.string.resit_cd_buang_gambar(),
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }

                if (isScanning) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        AppLinearWavyProgressIndicator(
                            isLoading = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = R.string.resit_imbas_membaca(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                } else if (mesejImbas != null) {
                    Text(
                        text = mesejImbas,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (gambarUri != null && !isScanning && onBukaPreview != null) {
                    FilledTonalButton(
                        onClick = onBukaPreview,
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = FluentuiSystemIconsReceiptSparklesOutlined,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(R.string.resit_imbas_btn_semak())
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge)
                    .border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = MaterialTheme.shapes.extraLarge,
                    )
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = FluentuiSystemIconsReceiptSparklesOutlined,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(24.dp),
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = R.string.resit_imbas_prompt(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = R.string.resit_imbas_prompt_desc(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilledTonalButton(
                        onClick = {
                            val uri = ciptaUriKamera(context, prefix = "resit")
                            pendingCameraUri = uri
                            cameraLauncher.launch(uri)
                        },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(R.string.resit_imbas_btn_kamera())
                    }

                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(R.string.resit_imbas_btn_galeri())
                    }
                }
            }
        }
    }
}
