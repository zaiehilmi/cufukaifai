package com.zaie.cufukaifai.feature.profil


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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R.string.*
import com.zaie.cufukaifai.feature.profil.components.ProfilHeader
import com.zaie.cufukaifai.ui.components.AppMenuCard
import com.zaie.cufukaifai.ui.components.AppMenuItem
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.icons.*
import com.zaie.cufukaifai.ui.invoke
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    onNavigateToEditProfil: () -> Unit,
    onNavigateToSenaraiPekerjaan: () -> Unit,
    onNavigateToSenaraiSlip: () -> Unit,
    onNavigateToSenaraiResit: () -> Unit,
    onNavigateToTetapan: () -> Unit,
    viewModel: ProfilViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
        topBar = {
            AppTopBar(
                titleText = profil_title(),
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
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // ── Avatar + summary ──
            ProfilHeader(
                profile = uiState.profil,
                tahunAktif = uiState.tahunAktif?.tahun,
            )

            Spacer(modifier = Modifier.height(28.dp))

            // ── Menu sections ──
            AppMenuCard {
                AppMenuItem(
                    icon = HeroiconsUserOutlined,
                    title = profil_menu_peribadi(),
                    subtitle = profil_menu_peribadi_desc(),
                    onPress = onNavigateToEditProfil,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            AppMenuCard {
                AppMenuItem(
                    icon = FluentuiSystemIconsDocumentBriefcase,
                    title = profil_menu_pekerjaan(),
                    subtitle = profil_menu_pekerjaan_desc(),
                    onPress = onNavigateToSenaraiPekerjaan,
                    index = 0,
                    count = 3,
                )
                AppMenuItem(
                    icon = FluentuiSystemIconsBookCoinsOutlined,
                    title = profil_menu_slip(),
                    subtitle = profil_menu_slip_desc(),
                    onPress = onNavigateToSenaraiSlip,
                    index = 1,
                    count = 3,
                )
                AppMenuItem(
                    icon = FluentuiSystemIconsReceiptFilled,
                    title = profil_menu_resit(),
                    subtitle = profil_menu_resit_desc(),
                    onPress = onNavigateToSenaraiResit,
                    index = 2,
                    count = 3,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            AppMenuCard {
                AppMenuItem(
                    icon = HeroiconsCog,
                    title = profil_menu_tetapan(),
                    subtitle = profil_menu_tetapan_desc(),
                    onPress = onNavigateToTetapan,
                    tunjukBadge = uiState.adaDotKemaskini,
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
