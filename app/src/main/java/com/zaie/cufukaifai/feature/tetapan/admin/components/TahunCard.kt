package com.zaie.cufukaifai.feature.tetapan.admin.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentBriefcase
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentEdit
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentLock
import com.zaie.cufukaifai.ui.icons.HeroiconsEllipsisVertical

@Composable
fun TahunCard(
    tahun: TahunTaksiran,
    onFinalize: () -> Unit,
    onArchive: () -> Unit,
    onRevertDraft: () -> Unit,
    onDelete: () -> Unit,
) {
    var showMenu by rememberSaveable { mutableStateOf(false) }
    var deleteStep by rememberSaveable { mutableIntStateOf(0) }
    var showFinalizeDialog by rememberSaveable { mutableStateOf(false) }

    val statusColor = when (tahun.status) {
        TahunStatus.DRAFT -> MaterialTheme.colorScheme.tertiary
        TahunStatus.FINALIZED -> MaterialTheme.colorScheme.primary
        TahunStatus.ARCHIVED -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    }

    val statusContentColor = when (tahun.status) {
        TahunStatus.DRAFT -> MaterialTheme.colorScheme.onTertiaryContainer
        TahunStatus.FINALIZED -> MaterialTheme.colorScheme.onPrimaryContainer
        TahunStatus.ARCHIVED -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Status icon
            Icon(
                imageVector = when (tahun.status) {
                    TahunStatus.DRAFT -> FluentuiSystemIconsDocumentEdit
                    TahunStatus.FINALIZED -> FluentuiSystemIconsDocumentLock
                    TahunStatus.ARCHIVED -> FluentuiSystemIconsDocumentBriefcase
                },
                contentDescription = null,
                tint = statusContentColor,
                modifier = Modifier.size(24.dp),
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = tahun.tahun.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Box(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.extraLarge)
                            .background(statusColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            tahun.status.name,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "${tahun.tarikhMula} - ${tahun.tarikhAkhir}",
                    style = MaterialTheme.typography.bodySmall,
                )
                if (tahun.tarikhAkhirTuntutan != null) {
                    Text(
                        "Tamat Tuntutan: ${tahun.tarikhAkhirTuntutan}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    "Simpan rekod sehingga: ${tahun.tarikhExpire}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }

            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        HeroiconsEllipsisVertical, contentDescription = "Pilihan",
                    )
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    when (tahun.status) {
                        TahunStatus.DRAFT -> {
                            DropdownMenuItem(
                                text = { Text("Finalisasikan") },
                                onClick = { showMenu = false; showFinalizeDialog = true })
                            DropdownMenuItem(text = {
                                Text(
                                    "Padam",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }, onClick = { showMenu = false; deleteStep = 1 })
                        }

                        TahunStatus.FINALIZED -> {
                            DropdownMenuItem(
                                text = { Text("Arkibkan") },
                                onClick = { showMenu = false; onArchive() })
                            DropdownMenuItem(
                                text = { Text("Kembali ke Draf") },
                                onClick = { showMenu = false; onRevertDraft() })
                        }

                        TahunStatus.ARCHIVED -> {
                            DropdownMenuItem(
                                text = { Text("Kembali ke Draf") },
                                onClick = { showMenu = false; onRevertDraft() })
                        }
                    }
                }
            }
        }
    }

    if (showFinalizeDialog) {
        AlertDialog(
            onDismissRequest = { showFinalizeDialog = false },
            shape = MaterialTheme.shapes.extraLarge,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        FluentuiSystemIconsDocumentLock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text("Finalisasikan Tahun ${tahun.tahun}?", fontWeight = FontWeight.SemiBold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tahun ${tahun.tahun} akan ditandakan sebagai finalisasi.")
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(
                            "AMARAN: Kategori pelepasan tidak boleh diubah atau dipadam selepas ini.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showFinalizeDialog = false; onFinalize()
                }) { Text("Finalisasi") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showFinalizeDialog = false
                }) { Text("Batal") }
            },
        )
    }

    if (deleteStep == 1) {
        AlertDialog(
            onDismissRequest = { deleteStep = 0 },
            shape = MaterialTheme.shapes.extraLarge,
            title = { Text("Padam Tahun ${tahun.tahun}?", fontWeight = FontWeight.SemiBold) },
            text = { Text("Semua data berkaitan tahun ${tahun.tahun} termasuk kategori dan resit akan turut dipadam. Tindakan ini tidak boleh diundur.") },
            confirmButton = {
                TextButton(
                    onClick = { deleteStep = 2 },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text("Teruskan") }
            },
            dismissButton = {
                TextButton(onClick = {
                    deleteStep = 0
                }) { Text("Batal") }
            },
        )
    }

    if (deleteStep == 2) {
        AlertDialog(
            onDismissRequest = { deleteStep = 0 },
            shape = MaterialTheme.shapes.extraLarge,
            title = {
                Text(
                    "Pengesahan Terakhir",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            },
            text = { Text("Adakah anda benar-benar pasti ingin memadam Tahun ${tahun.tahun}? Semua rekod akan hilang selama-lamanya.") },
            confirmButton = {
                Button(
                    onClick = {
                        deleteStep = 0
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text("Ya, Padam Sekarang") }
            },
            dismissButton = {
                TextButton(onClick = {
                    deleteStep = 0
                }) { Text("Batal") }
            },
        )
    }
}
