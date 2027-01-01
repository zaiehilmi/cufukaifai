package com.zaie.cufukaifai.feature.tetapan

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R.string.*
import com.zaie.cufukaifai.core.model.enum.ModTema
import com.zaie.cufukaifai.core.model.enum.PilihanTema
import com.zaie.cufukaifai.core.model.enum.SumberWarnaTema
import com.zaie.cufukaifai.ui.components.AppMenuCard
import com.zaie.cufukaifai.ui.components.AppMenuItem
import com.zaie.cufukaifai.ui.components.AppSectionLabel
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.components.TetapanSwitch
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsPersonShield
import com.zaie.cufukaifai.ui.icons.HeroiconsArrowDownTray
import com.zaie.cufukaifai.ui.icons.HeroiconsArrowTopRightOnSquare
import com.zaie.cufukaifai.ui.icons.HeroiconsBell
import com.zaie.cufukaifai.ui.icons.HeroiconsCloud
import com.zaie.cufukaifai.ui.icons.HeroiconsLanguage
import com.zaie.cufukaifai.ui.icons.HeroiconsPuzzlePieceOutlined
import com.zaie.cufukaifai.ui.icons.HeroiconsSwatch
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.labelRes
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import com.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

@Composable
fun TetapanScreen(
    onBack: () -> Unit,
    onNavigateToSupabase: () -> Unit,
    onNavigateToEksport: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onNavigateToTema: () -> Unit,
    onNavigateToTentang: () -> Unit,
    viewModel: TetapanViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.tukarPeringatanPelepasan(true)
    }

    TetapanContent(
        uiState = uiState,
        labelBahasa = ingatLabelBahasaSemasa(),
        onBack = onBack,
        onTogglePeringatan = { aktif ->
            if (!aktif) {
                viewModel.tukarPeringatanPelepasan(false)
                return@TetapanContent
            }
            val sudahDibenarkan = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (sudahDibenarkan) {
                viewModel.tukarPeringatanPelepasan(true)
            } else {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onNavigateToSupabase = onNavigateToSupabase,
        onNavigateToEksport = onNavigateToEksport,
        onNavigateToAdmin = onNavigateToAdmin,
        onNavigateToTema = onNavigateToTema,
        onPressBahasa = { bukaTetapanBahasaAplikasi(context) },
        onNavigateToTentang = onNavigateToTentang,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TetapanContent(
    uiState: TetapanUiState,
    labelBahasa: String,
    onBack: () -> Unit,
    onTogglePeringatan: (Boolean) -> Unit,
    onNavigateToSupabase: () -> Unit,
    onNavigateToEksport: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onNavigateToTema: () -> Unit,
    onPressBahasa: () -> Unit,
    onNavigateToTentang: () -> Unit,
) {
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = tetapan_title(),
                onPressNavIcon = onBack,
                scrollBehavior = topAppBarScrollBehavior,
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding(),
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // ── Notifikasi section ──
            AppSectionLabel(
                text = tetapan_section_notifikasi(),
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            AppMenuCard {
                TetapanSwitch(
                    icon = HeroiconsBell,
                    tajuk = tetapan_menu_peringatan_pelepasan(),
                    subTajuk = tetapan_menu_peringatan_pelepasan_desc(),
                    checkedState = uiState.peringatanPelepasanAktif,
                    onCheckedChange = onTogglePeringatan,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ── Akaun section ──
            AppSectionLabel(
                text = tetapan_section_akaun(),
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            AppMenuCard {
                AppMenuItem(
                    icon = HeroiconsArrowDownTray,
                    title = tetapan_menu_eksport(),
                    subtitle = tetapan_menu_eksport_desc(),
                    onPress = onNavigateToEksport,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ── Pentadbir section ──
            AppSectionLabel(
                text = tetapan_section_pentadbir(),
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            AppMenuCard {
                AppMenuItem(
                    icon = FluentuiSystemIconsPersonShield,
                    title = tetapan_menu_admin(),
                    subtitle = tetapan_menu_admin_desc(),
                    onPress = onNavigateToAdmin,
                    index = 0,
                    count = 2,
                )
                AppMenuItem(
                    icon = HeroiconsCloud,
                    title = tetapan_menu_supabase(),
                    subtitle = tetapan_menu_supabase_desc(),
                    onPress = onNavigateToSupabase,
                    index = 1,
                    count = 2,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ── Aplikasi section ──
            AppSectionLabel(
                text = tetapan_section_aplikasi(),
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            AppMenuCard {
                val ringkasanTema = tetapan_menu_tema_ringkasan(
                    stringResource(uiState.pilihanTema.modTema.labelRes()),
                    stringResource(uiState.pilihanTema.sumberWarna.labelRes()),
                )
                AppMenuItem(
                    icon = HeroiconsSwatch,
                    title = tetapan_menu_tema(),
                    subtitle = ringkasanTema,
                    onPress = onNavigateToTema,
                    index = 0,
                    count = 3,
                )
                AppMenuItem(
                    icon = HeroiconsLanguage,
                    title = tetapan_menu_bahasa(),
                    subtitle = labelBahasa,
                    trailingIcon = HeroiconsArrowTopRightOnSquare,
                    onPress = onPressBahasa,
                    index = 1,
                    count = 3,
                )
                AppMenuItem(
                    icon = HeroiconsPuzzlePieceOutlined,
                    title = tetapan_menu_tentang(),
                    subtitle = if (uiState.adaKemaskiniTersedia) {
                        tetapan_menu_tentang_kemaskini()
                    } else {
                        tetapan_menu_tentang_versi(uiState.versiSemasa)
                    },
                    tunjukBadge = uiState.adaDotKemaskini,
                    onPress = onNavigateToTentang,
                    index = 2,
                    count = 3,
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview(name = "Tetapan - Light", showBackground = true)
@Composable
private fun TetapanLightPreview() {
    CufukaifaiTheme(modTema = ModTema.CERAH, sumberWarna = SumberWarnaTema.WARNA_BULANAN) {
        TetapanContent(
            uiState = TetapanUiState(
                peringatanPelepasanAktif = true,
                pilihanTema = PilihanTema(ModTema.IKUT_SISTEM, SumberWarnaTema.WARNA_BULANAN),
                versiSemasa = "1.2.0",
            ),
            labelBahasa = "Ikut sistem · Bahasa Melayu",
            onBack = {},
            onTogglePeringatan = {},
            onNavigateToSupabase = {},
            onNavigateToEksport = {},
            onNavigateToAdmin = {},
            onNavigateToTema = {},
            onPressBahasa = {},
            onNavigateToTentang = {},
        )
    }
}

@Preview(name = "Tetapan - Dark", showBackground = true)
@Composable
private fun TetapanDarkPreview() {
    CufukaifaiTheme(modTema = ModTema.GELAP, sumberWarna = SumberWarnaTema.JENAMA) {
        TetapanContent(
            uiState = TetapanUiState(
                peringatanPelepasanAktif = false,
                pilihanTema = PilihanTema(ModTema.GELAP, SumberWarnaTema.JENAMA),
                versiSemasa = "1.2.0",
                adaKemaskiniTersedia = true,
                adaDotKemaskini = true,
            ),
            labelBahasa = "English",
            onBack = {},
            onTogglePeringatan = {},
            onNavigateToSupabase = {},
            onNavigateToEksport = {},
            onNavigateToAdmin = {},
            onNavigateToTema = {},
            onPressBahasa = {},
            onNavigateToTentang = {},
        )
    }
}
