package io.zaie.cufukaifai.feature.tetapan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.R.string.*
import io.zaie.cufukaifai.ui.components.AppMenuCard
import io.zaie.cufukaifai.ui.components.AppMenuItem
import io.zaie.cufukaifai.ui.components.AppSectionLabel
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsPersonShield
import io.zaie.cufukaifai.ui.icons.HeroiconsArrowDownTray
import io.zaie.cufukaifai.ui.icons.HeroiconsCloud
import io.zaie.cufukaifai.ui.invoke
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
                titleText = tetapan_title(),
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
            AppSectionLabel(
                text = tetapan_section_akaun(),
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            AppMenuCard {
                AppMenuItem(
                    icon = HeroiconsCloud,
                    title = tetapan_menu_supabase(),
                    subtitle = tetapan_menu_supabase_desc(),
                    onPress = onNavigateToSupabase,
                    showDivider = false,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ── Data section ──
            AppSectionLabel(
                text = tetapan_section_data(),
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            AppMenuCard {
                AppMenuItem(
                    icon = HeroiconsArrowDownTray,
                    title = tetapan_menu_eksport(),
                    subtitle = tetapan_menu_eksport_desc(),
                    onPress = onNavigateToEksport,
                    showDivider = false,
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
                    showDivider = false,
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
