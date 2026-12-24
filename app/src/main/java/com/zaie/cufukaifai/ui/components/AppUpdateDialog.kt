package com.zaie.cufukaifai.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.util.AppUpdateChecker
import com.zaie.cufukaifai.util.KemaskiniTersedia
import kotlinx.coroutines.launch

@Composable
fun KemaskiniDialogHost() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var kemaskini by remember { mutableStateOf<KemaskiniTersedia?>(null) }
    var isDownloading by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf<Float?>(null) }
    var ralat by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        kemaskini = AppUpdateChecker.semakKemaskini(context)
    }

    val info = kemaskini ?: return

    AlertDialog(
        onDismissRequest = { if (!isDownloading) kemaskini = null },
        shape = MaterialTheme.shapes.extraLarge,
        title = {
            Text(
                text = "Versi Baharu Tersedia (${info.tag})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = info.nota.ifBlank { "Kemas kini baharu Cufukaifai sedia untuk dimuat turun." },
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (isDownloading) {
                    AppLinearWavyProgressIndicator(
                        isLoading = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    val peratus = progress?.let { "${(it * 100).toInt()}%" } ?: ""
                    Text(
                        text = "Memuat turun kemas kini... $peratus".trim(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (ralat != null) {
                    Text(
                        text = ralat!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isDownloading,
                onClick = {
                    scope.launch {
                        isDownloading = true
                        ralat = null
                        val fail = AppUpdateChecker.muatTurunApk(
                            context = context,
                            apkUrl = info.apkUrl,
                            onProgress = { progress = it },
                        )
                        isDownloading = false
                        if (fail != null) {
                            AppUpdateChecker.pasangApk(context, fail)
                            kemaskini = null
                        } else {
                            ralat = "Gagal memuat turun APK. Sila cuba lagi."
                        }
                    }
                },
            ) {
                Text("Kemas Kini")
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isDownloading,
                onClick = { kemaskini = null },
            ) {
                Text("Nanti")
            }
        },
    )
}
