package com.zaie.cufukaifai.feature.tetapan.admin.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.bakiHariSebelumPadamKekal
import com.zaie.cufukaifai.core.util.sekarang
import com.zaie.cufukaifai.ui.icons.FeatherChevronDown
import com.zaie.cufukaifai.ui.icons.FeatherTrash2
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import kotlinx.datetime.LocalDate
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

@Composable
fun BaruDipadamSection(
    items: List<TahunTaksiran>,
    isExpanded: Boolean,
    onPressToggle: () -> Unit,
    onPressPulihkan: (TahunTaksiran) -> Unit,
    onPressPadamKekal: (TahunTaksiran) -> Unit,
    modifier: Modifier = Modifier,
    sedangProsesId: String? = null,
) {
    if (items.isEmpty()) return

    var tahunPadamKekalId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteStep by rememberSaveable { mutableIntStateOf(0) }
    val tahunPadamKekal = tahunPadamKekalId?.let { id -> items.find { it.id == id } }

    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(300),
        label = "baruDipadamChevron",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(tween(300)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    if (isExpanded) {
                        RoundedCornerShape(
                            topStart = 24.dp,
                            topEnd = 24.dp,
                            bottomStart = 0.dp,
                            bottomEnd = 0.dp,
                        )
                    } else {
                        MaterialTheme.shapes.extraLarge
                    }
                )
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .clickable(onClick = onPressToggle)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = FeatherTrash2,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp),
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = R.string.admin_tahun_baru_dipadam_tajuk(items.size),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = R.string.admin_tahun_baru_dipadam_subtajuk(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
            }

            Icon(
                imageVector = FeatherChevronDown,
                contentDescription = if (isExpanded) R.string.common_tutup() else R.string.common_buka(),
                modifier = Modifier
                    .size(20.dp)
                    .rotate(rotationAngle),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(tween(300)),
            exit = shrinkVertically(tween(300)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(
                            topStart = 0.dp,
                            topEnd = 0.dp,
                            bottomStart = 24.dp,
                            bottomEnd = 24.dp,
                        )
                    )
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                items.forEachIndexed { index, tahun ->
                    BaruDipadamRow(
                        tahun = tahun,
                        sedangDiproses = sedangProsesId == tahun.id,
                        onPressPulihkan = { onPressPulihkan(tahun) },
                        onPressPadamKekal = {
                            tahunPadamKekalId = tahun.id
                            deleteStep = 1
                        },
                    )
                    if (index < items.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(1.dp)
                                .background(
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                ),
                        )
                    }
                }
            }
        }
    }

    if (tahunPadamKekal != null && deleteStep == 1) {
        AlertDialog(
            onDismissRequest = {
                deleteStep = 0
                tahunPadamKekalId = null
            },
            shape = MaterialTheme.shapes.extraLarge,
            title = {
                Text(
                    R.string.admin_tahun_padam_kekal_title(tahunPadamKekal.tahun),
                    fontWeight = FontWeight.SemiBold,
                )
            },
            text = { Text(R.string.admin_tahun_padam_kekal_desc(tahunPadamKekal.tahun)) },
            confirmButton = {
                TextButton(
                    onClick = { deleteStep = 2 },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) { Text(R.string.admin_btn_teruskan()) }
            },
            dismissButton = {
                TextButton(onClick = {
                    deleteStep = 0
                    tahunPadamKekalId = null
                }) { Text(R.string.common_batal()) }
            },
        )
    }

    if (tahunPadamKekal != null && deleteStep == 2) {
        AlertDialog(
            onDismissRequest = {
                deleteStep = 0
                tahunPadamKekalId = null
            },
            shape = MaterialTheme.shapes.extraLarge,
            title = {
                Text(
                    R.string.admin_tahun_padam_final_title(),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error,
                )
            },
            text = { Text(R.string.admin_tahun_padam_final_desc(tahunPadamKekal.tahun)) },
            confirmButton = {
                Button(
                    onClick = {
                        val sasaran = tahunPadamKekal
                        deleteStep = 0
                        tahunPadamKekalId = null
                        onPressPadamKekal(sasaran)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                    ),
                ) { Text(R.string.admin_tahun_padam_final_btn()) }
            },
            dismissButton = {
                TextButton(onClick = {
                    deleteStep = 0
                    tahunPadamKekalId = null
                }) { Text(R.string.common_batal()) }
            },
        )
    }
}

@Composable
private fun BaruDipadamRow(
    tahun: TahunTaksiran,
    sedangDiproses: Boolean,
    onPressPulihkan: () -> Unit,
    onPressPadamKekal: () -> Unit,
) {
    val bakiHari = tahun.bakiHariSebelumPadamKekal()
    val warnaBaki = if (bakiHari <= 3) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = tahun.tahun.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
            )
            Text(
                text = "${tahun.tarikhMula} - ${tahun.tarikhAkhir}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = if (bakiHari > 0) {
                    R.string.admin_tahun_baki_padam_hari(bakiHari)
                } else {
                    R.string.admin_tahun_baki_padam_hari_ini()
                },
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = warnaBaki,
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FilledTonalButton(
                onClick = onPressPulihkan,
                enabled = !sedangDiproses,
                shape = MaterialTheme.shapes.large,
            ) {
                Text(R.string.admin_tahun_pulihkan())
            }
            TextButton(
                onClick = onPressPadamKekal,
                enabled = !sedangDiproses,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Text(R.string.admin_tahun_padam_kekal())
            }
        }
    }
}

@Preview(name = "Tertutup - Light", showBackground = true)
@Preview(name = "Tertutup - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BaruDipadamClosedPreview() {
    CufukaifaiTheme {
        Surface {
            BaruDipadamSection(
                items = sampleBaruDipadamPreview(),
                isExpanded = false,
                onPressToggle = {},
                onPressPulihkan = {},
                onPressPadamKekal = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "Terbuka - Light", showBackground = true)
@Preview(name = "Terbuka - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Terbuka - Skrin Kecil", showBackground = true, widthDp = 320)
@Composable
private fun BaruDipadamExpandedPreview() {
    CufukaifaiTheme {
        Surface {
            BaruDipadamSection(
                items = sampleBaruDipadamPreview(),
                isExpanded = true,
                onPressToggle = {},
                onPressPulihkan = {},
                onPressPadamKekal = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

private fun sampleBaruDipadamPreview(): List<TahunTaksiran> {
    val now = sekarang()
    return listOf(
        TahunTaksiran(
            id = "del-2025",
            tahun = 2025,
            tarikhMula = LocalDate(2025, 1, 1),
            tarikhAkhir = LocalDate(2025, 12, 31),
            tarikhExpire = LocalDate(2032, 12, 31),
            status = TahunStatus.DRAFT,
            createdAt = now,
            deletedAt = now - 2.days,
        ),
        TahunTaksiran(
            id = "del-2024",
            tahun = 2024,
            tarikhMula = LocalDate(2024, 1, 1),
            tarikhAkhir = LocalDate(2024, 12, 31),
            tarikhExpire = LocalDate(2031, 12, 31),
            status = TahunStatus.DRAFT,
            createdAt = now,
            deletedAt = now - 29.days - 12.hours,
        ),
        TahunTaksiran(
            id = "del-2023",
            tahun = 2023,
            tarikhMula = LocalDate(2023, 1, 1),
            tarikhAkhir = LocalDate(2023, 12, 31),
            tarikhExpire = LocalDate(2030, 12, 31),
            status = TahunStatus.DRAFT,
            createdAt = now,
            deletedAt = now - 30.days,
        ),
    )
}
