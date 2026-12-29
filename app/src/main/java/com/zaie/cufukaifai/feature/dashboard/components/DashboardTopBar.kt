package com.zaie.cufukaifai.feature.dashboard.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.model.TahunTaksiranModel
import com.zaie.cufukaifai.ui.components.AppLinearWavyProgressIndicator
import com.zaie.cufukaifai.ui.icons.FeatherChevronDown
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsReceiptSparklesOutlined
import com.zaie.cufukaifai.ui.icons.HeroiconsCalendar
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardTopBar(
    scrollBehavior: TopAppBarScrollBehavior? = null,
    senaraiTahun: List<TahunTaksiranModel>,
    senaraiTahunAkanDatang: List<TahunTaksiranModel> = emptyList(),
    tahunAktif: TahunTaksiranModel?,
    onTahunSelected: (TahunTaksiranModel) -> Unit,
    onKembaliTahunSemasa: () -> Unit = {},
    onUrusTahun: () -> Unit,
    onNavigateToKalendar: () -> Unit,
    isLoading: Boolean = false,
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
                actions = {
                    if (senaraiTahunAkanDatang.isNotEmpty()) {
                        PratontonTahunAkanDatangPill(
                            senaraiTahunAkanDatang = senaraiTahunAkanDatang,
                            tahunAktif = tahunAktif,
                            onTahunSelected = onTahunSelected,
                            onKembaliTahunSemasa = onKembaliTahunSemasa,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    IconButton(
                        onClick = onNavigateToKalendar,
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(
                            imageVector = HeroiconsCalendar,
                            contentDescription = R.string.dashboard_cd_acara(),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                )
            )

            PilihTahunBar(
                tahunList = senaraiTahun,
                tahunAktif = tahunAktif,
                onTahunSelected = onTahunSelected,
                onUrusTahun = onUrusTahun,
                contentPadding = PaddingValues(horizontal = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            AppLinearWavyProgressIndicator(isLoading = isLoading)
        }
    }
}

@Composable
private fun PratontonTahunAkanDatangPill(
    senaraiTahunAkanDatang: List<TahunTaksiranModel>,
    tahunAktif: TahunTaksiranModel?,
    onTahunSelected: (TahunTaksiranModel) -> Unit,
    onKembaliTahunSemasa: () -> Unit,
) {
    val sedangPratonton = tahunAktif?.belumBermula == true
    val containerColor = if (sedangPratonton) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = if (sedangPratonton) {
        MaterialTheme.colorScheme.onTertiaryContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }

    if (senaraiTahunAkanDatang.size == 1) {
        val tahunDepan = senaraiTahunAkanDatang.first()
        FilledTonalButton(
            onClick = {
                if (sedangPratonton) onKembaliTahunSemasa() else onTahunSelected(tahunDepan)
            },
            shape = MaterialTheme.shapes.extraLarge,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = containerColor,
                contentColor = contentColor,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.height(34.dp),
        ) {
            Icon(
                imageVector = FluentuiSystemIconsReceiptSparklesOutlined,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = R.string.dashboard_ta_short(tahunDepan.tahun),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        return
    }

    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        FilledTonalButton(
            onClick = { expanded = true },
            shape = MaterialTheme.shapes.extraLarge,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = containerColor,
                contentColor = contentColor,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.height(34.dp),
        ) {
            Icon(
                imageVector = FluentuiSystemIconsReceiptSparklesOutlined,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (sedangPratonton) R.string.dashboard_ta_short(tahunAktif.tahun) else R.string.dashboard_akan_datang(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = FeatherChevronDown,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = MaterialTheme.shapes.extraLarge,
        ) {
            senaraiTahunAkanDatang.forEach { tahun ->
                val isSelected = tahun.id == tahunAktif?.id
                DropdownMenuItem(
                    text = {
                        Text(
                            text = R.string.dashboard_tahun_label(tahun.tahun),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    onClick = {
                        expanded = false
                        onTahunSelected(tahun)
                    },
                )
            }
            if (sedangPratonton) {
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text(R.string.dashboard_kembali_tahun_semasa()) },
                    onClick = {
                        expanded = false
                        onKembaliTahunSemasa()
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DashboardTopBarPreview() {
    val lepas = listOf(
        TahunTaksiranModel("2026", 2026, "31 Disember 2033", 2500),
        TahunTaksiranModel("2025", 2025, "31 Disember 2032", 2135),
    )
    val depan1 = listOf(
        TahunTaksiranModel("2027", 2027, "31 Disember 2034", 2865, belumBermula = true),
    )
    val depan2 = listOf(
        TahunTaksiranModel("2027", 2027, "31 Disember 2034", 2865, belumBermula = true),
        TahunTaksiranModel("2028", 2028, "31 Disember 2035", 3230, belumBermula = true),
    )
    CufukaifaiTheme {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DashboardTopBar(
                senaraiTahun = lepas,
                tahunAktif = lepas.first(),
                onTahunSelected = {},
                onUrusTahun = {},
                onNavigateToKalendar = {},
            )
            DashboardTopBar(
                senaraiTahun = lepas,
                senaraiTahunAkanDatang = depan1,
                tahunAktif = lepas.first(),
                onTahunSelected = {},
                onUrusTahun = {},
                onNavigateToKalendar = {},
            )
            DashboardTopBar(
                senaraiTahun = lepas,
                senaraiTahunAkanDatang = depan1,
                tahunAktif = depan1.first(),
                onTahunSelected = {},
                onUrusTahun = {},
                onNavigateToKalendar = {},
            )
            DashboardTopBar(
                senaraiTahun = lepas,
                senaraiTahunAkanDatang = depan2,
                tahunAktif = lepas.first(),
                onTahunSelected = {},
                onUrusTahun = {},
                onNavigateToKalendar = {},
            )
        }
    }
}
