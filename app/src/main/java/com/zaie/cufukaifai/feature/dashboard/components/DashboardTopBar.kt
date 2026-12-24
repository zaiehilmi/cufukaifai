package com.zaie.cufukaifai.feature.dashboard.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.model.TahunTaksiranModel
import com.zaie.cufukaifai.ui.components.AppLinearWavyProgressIndicator
import com.zaie.cufukaifai.ui.icons.HeroiconsCalendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
private fun PreviewComponent() {
    DashboardTopBar(
        senaraiTahun = listOf(
            TahunTaksiranModel("1", 2025, "31 Disember 2025", 5),
            TahunTaksiranModel("2", 2026, "31 Disember 2025", 5),
            TahunTaksiranModel("3", 2027, "31 Disember 2025", 5)
        ),
        tahunAktif = TahunTaksiranModel("2", 2026, "31 Disember 2025", 5),
        onTahunSelected = {},
        onUrusTahun = {},
        onNavigateToKalendar = {},
        isLoading = true
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DashboardTopBar(
    scrollBehavior: TopAppBarScrollBehavior? = null,
    senaraiTahun: List<TahunTaksiranModel>,
    tahunAktif: TahunTaksiranModel?,
    onTahunSelected: (TahunTaksiranModel) -> Unit,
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
                    IconButton(
                        onClick = onNavigateToKalendar,
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(
                            imageVector = HeroiconsCalendar,
                            contentDescription = "Acara",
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
