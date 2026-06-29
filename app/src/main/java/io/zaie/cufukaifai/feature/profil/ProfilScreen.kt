package io.zaie.cufukaifai.feature.profil


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.R.string.*
import io.zaie.cufukaifai.feature.profil.components.ProfilHeader
import io.zaie.cufukaifai.feature.suaikenal.model.MaritalStatus
import io.zaie.cufukaifai.feature.suaikenal.model.UserProfile
import io.zaie.cufukaifai.ui.components.AppMenuCard
import io.zaie.cufukaifai.ui.components.AppMenuItem
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.*
import io.zaie.cufukaifai.ui.invoke

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    onNavigateToEditProfil: () -> Unit,
    onNavigateToSenaraiPekerjaan: () -> Unit,
    onNavigateToSenaraiSlip: () -> Unit,
    onNavigateToSenaraiResit: () -> Unit,
    onNavigateToTetapan: () -> Unit,
) {
    // TODO: ambil dari ViewModel / DataStore kemudian
    val profile = UserProfile(
        maritalStatus = MaritalStatus.SINGLE,
        childCount = 0,
        isOku = false,
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { AppTopBar(titleText = profil_title()) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // ── Avatar + summary ──
            ProfilHeader(profile = profile)

            Spacer(modifier = Modifier.height(28.dp))

            // ── Menu sections ──
            AppMenuCard {
                AppMenuItem(
                    icon = HeroiconsUserOutlined,
                    title = profil_menu_peribadi(),
                    subtitle = profil_menu_peribadi_desc(),
                    onPress = onNavigateToEditProfil,
                    showDivider = false,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            AppMenuCard {
                AppMenuItem(
                    icon = FluentuiSystemIconsDocumentBriefcase,
                    title = profil_menu_pekerjaan(),
                    subtitle = profil_menu_pekerjaan_desc(),
                    onPress = onNavigateToSenaraiPekerjaan,
                )
                AppMenuItem(
                    icon = FluentuiSystemIconsBookCoinsOutlined,
                    title = profil_menu_slip(),
                    subtitle = profil_menu_slip_desc(),
                    onPress = onNavigateToSenaraiSlip,
                )
                AppMenuItem(
                    icon = FluentuiSystemIconsReceiptFilled,
                    title = profil_menu_resit(),
                    subtitle = profil_menu_resit_desc(),
                    onPress = onNavigateToSenaraiResit,
                    showDivider = false,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            AppMenuCard {
                AppMenuItem(
                    icon = HeroiconsCog,
                    title = profil_menu_tetapan(),
                    subtitle = profil_menu_tetapan_desc(),
                    onPress = onNavigateToTetapan,
                    showDivider = false,
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
