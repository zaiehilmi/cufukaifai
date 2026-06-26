package io.zaie.cufukaifai.feature.tetapan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.ui.components.AppMenuCard
import io.zaie.cufukaifai.ui.components.AppMenuItem
import io.zaie.cufukaifai.ui.components.AppSectionLabel
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsPersonShield
import io.zaie.cufukaifai.ui.icons.HeroiconsArrowDownTray
import io.zaie.cufukaifai.ui.icons.HeroiconsCloud
import io.zaie.cufukaifai.ui.theme.bottomFade

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TetapanScreen(
    onBack: () -> Unit,
    onNavigateToSupabase: () -> Unit,
    onNavigateToEksport: () -> Unit,
    onNavigateToAdmin: () -> Unit,
) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = "Tetapan",
                onPressNavIcon = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // ── Akaun section ──
            AppSectionLabel(text = "Akaun", modifier = Modifier.padding(horizontal = 4.dp))

            AppMenuCard {
                AppMenuItem(
                    icon = HeroiconsCloud,
                    title = "Supabase",
                    subtitle = "Urus sambungan database anda",
                    onPress = onNavigateToSupabase,
                    showDivider = false,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ── Data section ──
            AppSectionLabel(text = "Data", modifier = Modifier.padding(horizontal = 4.dp))

            AppMenuCard {
                AppMenuItem(
                    icon = HeroiconsArrowDownTray,
                    title = "Eksport Rekod",
                    subtitle = "Muat turun rekod pelepasan ikut tahun",
                    onPress = onNavigateToEksport,
                    showDivider = false,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ── Pentadbir section ──
            AppSectionLabel(text = "Pentadbir", modifier = Modifier.padding(horizontal = 4.dp))

            AppMenuCard {
                AppMenuItem(
                    icon = FluentuiSystemIconsPersonShield,
                    title = "Panel Admin",
                    subtitle = "Urus tahun taksiran dan kategori pelepasan",
                    onPress = onNavigateToAdmin,
                    showDivider = false,
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
