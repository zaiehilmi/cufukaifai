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
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R.string.*
import com.zaie.cufukaifai.ui.components.AppMenuCard
import com.zaie.cufukaifai.ui.components.AppMenuItem
import com.zaie.cufukaifai.ui.components.AppSectionLabel
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.components.TetapanSwitch
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsPersonShield
import com.zaie.cufukaifai.ui.icons.HeroiconsArrowDownTray
import com.zaie.cufukaifai.ui.icons.HeroiconsBell
import com.zaie.cufukaifai.ui.icons.HeroiconsCloud
import com.zaie.cufukaifai.ui.icons.HeroiconsPuzzlePieceOutlined
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TetapanScreen(
    onBack: () -> Unit,
    onNavigateToSupabase: () -> Unit,
    onNavigateToEksport: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onNavigateToTentang: () -> Unit,
    viewModel: TetapanViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.tukarPeringatanPelepasan(true)
    }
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
                    onCheckedChange = { aktif ->
                        if (!aktif) {
                            viewModel.tukarPeringatanPelepasan(false)
                            return@TetapanSwitch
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
                    }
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

            AppSectionLabel(
                text = tetapan_section_aplikasi(),
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            AppMenuCard {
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
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
