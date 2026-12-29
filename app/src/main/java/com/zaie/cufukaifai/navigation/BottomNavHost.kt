package com.zaie.cufukaifai.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.feature.dashboard.DashboardScreen
import com.zaie.cufukaifai.feature.pelepasan.PelepasanScreen
import com.zaie.cufukaifai.feature.profil.ProfilScreen
import com.zaie.cufukaifai.ui.icons.*
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.util.AppUpdateManager
import org.koin.compose.koinInject

private val bottomNavItems = listOf(
    HomeItem(
        BottomNavTab.Dashboard,
        R.string.nav_utama,
        HeroiconsHomeFilled,
        HeroiconsHomeOutlined,
    ),
    HomeItem(
        BottomNavTab.Pelepasan,
        R.string.nav_pelepasan,
        HeroiconsDocumentTextFilled,
        HeroiconsDocumentTextOutlined,
    ),
    HomeItem(
        BottomNavTab.Profil,
        R.string.nav_profil,
        HeroiconsUserFilled,
        HeroiconsUserOutlined,
    ),
)
@Composable
fun BottomNavHost(
    onNavigate: (CufukaifaiNavKey) -> Unit,
    appUpdateManager: AppUpdateManager = koinInject(),
) {
    var selectedTab by rememberSaveable { mutableStateOf(BottomNavTab.Dashboard) }
    var showNavBar by remember { mutableStateOf(true) }
    val motionScheme = MaterialTheme.motionScheme
    val updateState by appUpdateManager.state.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        showNavBar = true
    }

    LaunchedEffect(Unit) {
        appUpdateManager.semakSekaliJikaPerlu()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AnimatedVisibility(
                visible = showNavBar,
                enter = slideInVertically(
                    animationSpec = motionScheme.fastSpatialSpec(),
                    initialOffsetY = { it },
                ),
                exit = slideOutVertically(
                    animationSpec = motionScheme.fastSpatialSpec(),
                    targetOffsetY = { it },
                ),
            ) {
                BottomBar(
                    selected = selectedTab,
                    adaDotProfil = updateState.adaDotKemaskini,
                    onSelect = { selectedTab = it }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            when (selectedTab) {
                BottomNavTab.Dashboard -> DashboardScreen(
                    onTapKategori = { kategoriId ->
                        showNavBar = false
                        onNavigate(ButiranPelepasan(kategoriId))
                    },
                    onTapRebat = { rebatId ->
                        showNavBar = false
                        onNavigate(ButiranRebat(rebatId))
                    },
                    onUrusTahun = { onNavigate(UrusTahun) },
                    onUrusKategori = { tahunId ->
                        showNavBar = false
                        onNavigate(UrusKategori(tahunId = tahunId))
                    },
                    onNavigateToAcara = { notifikasiId ->
                        showNavBar = false
                        onNavigate(ButiranAcara(notifikasiId))
                    },
                    onNavigateToAcaraList = {
                        showNavBar = false
                        onNavigate(SenaraiAcara)
                    },
                    onTapAnggaranCukai = { tahunId, tahun ->
                        showNavBar = false
                        onNavigate(AnggaranCukai(tahunId = tahunId, tahun = tahun))
                    },
                    onMuatNaikSlip = { tahunId ->
                        showNavBar = false
                        onNavigate(MuatnaikSlip(fromOnboarding = false, tahunId = tahunId))
                    },
                    onTambahResit = {
                        showNavBar = false
                        onNavigate(TambahResit())
                    },
                )

                BottomNavTab.Pelepasan -> PelepasanScreen(
                    onTapKategori = { kategoriId ->
                        showNavBar = false
                        onNavigate(ButiranPelepasan(kategoriId))
                    },
                    onTapRebat = { rebatId ->
                        showNavBar = false
                        onNavigate(ButiranRebat(rebatId))
                    },
                    onNavigateToUrusKategori = {
                        showNavBar = false
                        onNavigate(UrusKategori())
                    },
                )

                BottomNavTab.Profil -> ProfilScreen(
                    onNavigateToEditProfil = {
                        showNavBar = false
                        onNavigate(KemaskiniProfil)
                    },
                    onNavigateToSenaraiPekerjaan = {
                        showNavBar = false
                        onNavigate(SenaraiPekerjaan)
                    },
                    onNavigateToSenaraiSlip = {
                        showNavBar = false
                        onNavigate(SenaraiSlip)
                    },
                    onNavigateToSenaraiResit = {
                        showNavBar = false
                        onNavigate(SenaraiResit)
                    },
                    onNavigateToTetapan = {
                        showNavBar = false
                        onNavigate(Tetapan)
                    }
                )
            }
        }
    }
}

@Composable
private fun BottomBar(
    selected: BottomNavTab,
    adaDotProfil: Boolean,
    onSelect: (BottomNavTab) -> Unit,
) {
    ShortNavigationBar {
        bottomNavItems.forEach { item ->
            ShortNavigationBarItem(
                icon = {
                    BadgedBox(
                        badge = {
                            if (item.key == BottomNavTab.Profil && adaDotProfil) {
                                Badge()
                            }
                        }
                    ) {
                        Icon(
                            if (selected == item.key) item.selectedIcon else item.unselectedIcon,
                            contentDescription = null,
                        )
                    }
                },
                label = { Text(item.labelRes()) },
                selected = selected == item.key,
                onClick = { onSelect(item.key) },
            )
        }
    }
}

data class HomeItem(
    val key: BottomNavTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

enum class BottomNavTab { Dashboard, Pelepasan, Profil }
