package com.zaie.cufukaifai.feature.auth.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaie.cufukaifai.R.string.*
import com.zaie.cufukaifai.ui.icons.FeatherChevronRight
import com.zaie.cufukaifai.ui.icons.HeroiconsDocumentTextOutlined
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import com.zaie.cufukaifai.util.PanduanOnboarding

@Composable
fun KadBantuanSetupSupabase(
    onPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onPress,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = HeroiconsDocumentTextOutlined,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = panduan_supabase_kad_tajuk(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = panduan_supabase_kad_subtajuk(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Icon(
                imageVector = FeatherChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanduanSupabaseSheet(
    sudahDisalin: Boolean,
    onPressSalinSql: () -> Unit,
    onPressBukaPanduan: () -> Unit,
    onPressTutup: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )

    ModalBottomSheet(
        onDismissRequest = onPressTutup,
        sheetState = sheetState,
    ) {
        PanduanSupabaseSheetContent(
            sudahDisalin = sudahDisalin,
            onPressSalinSql = onPressSalinSql,
            onPressBukaPanduan = onPressBukaPanduan,
        )
    }
}

@Composable
internal fun PanduanSupabaseSheetContent(
    sudahDisalin: Boolean,
    onPressSalinSql: () -> Unit,
    onPressBukaPanduan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = panduan_supabase_sheet_tajuk(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = panduan_supabase_sheet_subtajuk(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            LangkahItem(
                nombor = 1,
                tajuk = panduan_supabase_langkah_1_tajuk(),
                penerangan = panduan_supabase_langkah_1_desc(),
            )
            LangkahItem(
                nombor = 2,
                tajuk = panduan_supabase_langkah_2_tajuk(),
                penerangan = panduan_supabase_langkah_2_desc(),
            )
            LangkahItem(
                nombor = 3,
                tajuk = panduan_supabase_langkah_3_tajuk(),
                penerangan = panduan_supabase_langkah_3_desc(),
            )
            LangkahItem(
                nombor = 4,
                tajuk = panduan_supabase_langkah_4_tajuk(),
                penerangan = panduan_supabase_langkah_4_desc(),
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = panduan_supabase_label_sql(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = PanduanOnboarding.SQL_GATEWAY_SCRIPT,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                FilledTonalButton(
                    onClick = onPressSalinSql,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (sudahDisalin) {
                            panduan_supabase_btn_disalin()
                        } else {
                            panduan_supabase_btn_salin_sql()
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
        ) {
            Text(
                text = panduan_supabase_amaran_kunci(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(12.dp),
            )
        }

        OutlinedButton(
            onClick = onPressBukaPanduan,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = panduan_supabase_btn_buka_penuh(),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun LangkahItem(
    nombor: Int,
    tajuk: String,
    penerangan: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = nombor.toString(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = tajuk,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = penerangan,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(name = "Kad Light", showBackground = true)
@Preview(name = "Kad Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun KadBantuanSetupSupabasePreview() {
    CufukaifaiTheme {
        Surface {
            KadBantuanSetupSupabase(
                onPress = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "Sheet Light", showBackground = true)
@Preview(name = "Sheet Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PanduanSupabaseSheetContentPreview() {
    CufukaifaiTheme {
        Surface {
            PanduanSupabaseSheetContent(
                sudahDisalin = false,
                onPressSalinSql = {},
                onPressBukaPanduan = {},
            )
        }
    }
}

@Preview(name = "Sheet Copied", showBackground = true)
@Composable
private fun PanduanSupabaseSheetCopiedPreview() {
    CufukaifaiTheme {
        Surface {
            PanduanSupabaseSheetContent(
                sudahDisalin = true,
                onPressSalinSql = {},
                onPressBukaPanduan = {},
            )
        }
    }
}
