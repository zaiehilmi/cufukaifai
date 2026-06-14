package io.zaie.cufukaifai.feature.tetapan.admin.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import io.zaie.cufukaifai.core.domain.model.TahunTaksiran
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentBriefcase
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentEdit
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentLock
import io.zaie.cufukaifai.ui.icons.HeroiconsEllipsisVertical

@Composable
fun TahunCard(
    tahun: TahunTaksiran,
    onFinalize: () -> Unit,
    onArchive: () -> Unit,
    onRevertDraft: () -> Unit,
    onDelete: () -> Unit,
) {
    var showMenu by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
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
                        fontWeight = FontWeight.ExtraBold,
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
                            }, onClick = { showMenu = false; showDeleteDialog = true })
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
            title = { Text("Finalisasikan Tahun ${tahun.tahun}?", fontWeight = FontWeight.Bold) },
            text = { Text("Tahun ${tahun.tahun} akan ditandakan sebagai finalisasi. Kategori pelepasan tidak boleh diubah selepas ini.") },
            confirmButton = {
                TextButton(onClick = {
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

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            shape = MaterialTheme.shapes.extraLarge,
            title = { Text("Padam Tahun ${tahun.tahun}?", fontWeight = FontWeight.Bold) },
            text = { Text("Semua data berkaitan tahun ${tahun.tahun} termasuk kategori dan resit akan turut dipadam.") },
            confirmButton = {
                TextButton(
                    onClick = { showDeleteDialog = false; onDelete() },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text("Padam") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                }) { Text("Batal") }
            },
        )
    }
}
