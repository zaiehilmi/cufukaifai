package io.zaie.cufukaifai.feature.profil


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.feature.profil.components.ProfilHeader
import io.zaie.cufukaifai.feature.suaikenal.model.MaritalStatus
import io.zaie.cufukaifai.feature.suaikenal.model.UserProfile
import io.zaie.cufukaifai.ui.components.AppMenuCard
import io.zaie.cufukaifai.ui.components.AppMenuItem
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.*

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
        topBar = { AppTopBar() }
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
                    title = "Maklumat Peribadi",
                    subtitle = "Status, tanggungan, OKU",
                    onPress = onNavigateToEditProfil,
                    showDivider = false,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            AppMenuCard {
                AppMenuItem(
                    icon = FluentuiSystemIconsDocumentBriefcase,
                    title = "Senarai Pekerjaan",
                    subtitle = "Urus maklumat majikan",
                    onPress = onNavigateToSenaraiPekerjaan,
                )
                AppMenuItem(
                    icon = FluentuiSystemIconsBookCoinsOutlined,
                    title = "Slip Gaji",
                    subtitle = "Urus slip gaji mengikut tahun",
                    onPress = onNavigateToSenaraiSlip,
                )
                AppMenuItem(
                    icon = FluentuiSystemIconsReceiptFilled,
                    title = "Arkib Resit",
                    subtitle = "Senarai semua resit yang dimuat naik",
                    onPress = onNavigateToSenaraiResit,
                    showDivider = false,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            AppMenuCard {
                AppMenuItem(
                    icon = HeroiconsCog,
                    title = "Tetapan",
                    subtitle = "Supabase, eksport rekod, admin",
                    onPress = onNavigateToTetapan,
                    showDivider = false,
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
