package com.zaie.cufukaifai.feature.tetapan.admin.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.belumBermula
import com.zaie.cufukaifai.core.util.sekarang
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentBriefcase
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentEdit
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsDocumentLock
import com.zaie.cufukaifai.ui.icons.HeroiconsEllipsisVertical
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import kotlinx.datetime.LocalDate

@Composable
fun TahunCard(
    tahun: TahunTaksiran,
    onFinalize: () -> Unit,
    onArchive: () -> Unit,
    onRevertDraft: () -> Unit,
    onDelete: () -> Unit,
    onPress: () -> Unit = {},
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
        onClick = onPress,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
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
                            color = statusColor,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    if (tahun.belumBermula()) {
                        Box(
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.extraLarge)
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text(
                                R.string.dashboard_akan_datang(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "${tahun.tarikhMula} - ${tahun.tarikhAkhir}",
                    style = MaterialTheme.typography.bodySmall,
                )
                if (tahun.tarikhAkhirTuntutan != null) {
                    Text(
                        R.string.admin_tahun_tamat_tuntutan(tahun.tarikhAkhirTuntutan.toString()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    R.string.admin_tahun_simpan_sehingga(tahun.tarikhExpire.toString()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }

            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        HeroiconsEllipsisVertical, contentDescription = R.string.admin_cd_pilihan(),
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
                                text = { Text(R.string.admin_tahun_finalisasikan()) },
                                onClick = { showMenu = false; showFinalizeDialog = true })
                            DropdownMenuItem(text = {
                                Text(
                                    R.string.common_padam(),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }, onClick = { showMenu = false; deleteStep = 1 })
                        }

                        TahunStatus.FINALIZED -> {
                            DropdownMenuItem(
                                text = { Text(R.string.admin_tahun_arkibkan()) },
                                onClick = { showMenu = false; onArchive() })
                            DropdownMenuItem(
                                text = { Text(R.string.admin_tahun_kembali_draf()) },
                                onClick = { showMenu = false; onRevertDraft() })
                        }

                        TahunStatus.ARCHIVED -> {
                            DropdownMenuItem(
                                text = { Text(R.string.admin_tahun_kembali_draf()) },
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
                    Text(R.string.admin_tahun_finalize_title(tahun.tahun), fontWeight = FontWeight.SemiBold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(R.string.admin_tahun_finalize_desc(tahun.tahun))
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(
                            R.string.admin_tahun_finalize_warn(),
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
                }) { Text(R.string.admin_tahun_finalize_btn()) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showFinalizeDialog = false
                }) { Text(R.string.common_batal()) }
            },
        )
    }

    if (deleteStep == 1) {
        AlertDialog(
            onDismissRequest = { deleteStep = 0 },
            shape = MaterialTheme.shapes.extraLarge,
            title = { Text(R.string.admin_tahun_padam_title(tahun.tahun), fontWeight = FontWeight.SemiBold) },
            text = { Text(R.string.admin_tahun_padam_desc(tahun.tahun)) },
            confirmButton = {
                TextButton(
                    onClick = { deleteStep = 2 },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(R.string.admin_btn_teruskan()) }
            },
            dismissButton = {
                TextButton(onClick = {
                    deleteStep = 0
                }) { Text(R.string.common_batal()) }
            },
        )
    }

    if (deleteStep == 2) {
        AlertDialog(
            onDismissRequest = { deleteStep = 0 },
            shape = MaterialTheme.shapes.extraLarge,
            title = {
                Text(
                    R.string.admin_tahun_padam_final_title(),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            },
            text = { Text(R.string.admin_tahun_padam_final_desc(tahun.tahun)) },
            confirmButton = {
                Button(
                    onClick = {
                        deleteStep = 0
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text(R.string.admin_tahun_padam_final_btn()) }
            },
            dismissButton = {
                TextButton(onClick = {
                    deleteStep = 0
                }) { Text(R.string.common_batal()) }
            },
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, widthDp = 320)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TahunCardPreview() {
    val now = sekarang()
    CufukaifaiTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TahunCard(
                tahun = TahunTaksiran(
                    id = "2027",
                    tahun = 2027,
                    tarikhMula = LocalDate(2027, 1, 1),
                    tarikhAkhir = LocalDate(2027, 12, 31),
                    tarikhExpire = LocalDate(2034, 12, 31),
                    status = TahunStatus.DRAFT,
                    createdAt = now,
                ),
                onFinalize = {},
                onArchive = {},
                onRevertDraft = {},
                onDelete = {},
            )
            TahunCard(
                tahun = TahunTaksiran(
                    id = "2026",
                    tahun = 2026,
                    tarikhMula = LocalDate(2026, 1, 1),
                    tarikhAkhir = LocalDate(2026, 12, 31),
                    tarikhExpire = LocalDate(2033, 12, 31),
                    status = TahunStatus.DRAFT,
                    createdAt = now,
                ),
                onFinalize = {},
                onArchive = {},
                onRevertDraft = {},
                onDelete = {},
            )
            TahunCard(
                tahun = TahunTaksiran(
                    id = "2025",
                    tahun = 2025,
                    tarikhMula = LocalDate(2025, 1, 1),
                    tarikhAkhir = LocalDate(2025, 12, 31),
                    tarikhExpire = LocalDate(2032, 12, 31),
                    status = TahunStatus.FINALIZED,
                    createdAt = now,
                ),
                onFinalize = {},
                onArchive = {},
                onRevertDraft = {},
                onDelete = {},
            )
        }
    }
}
