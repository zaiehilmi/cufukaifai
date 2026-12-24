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
import com.zaie.cufukaifai.feature.dashboard.DashboardScreen
import com.zaie.cufukaifai.feature.pelepasan.PelepasanScreen
import com.zaie.cufukaifai.feature.profil.ProfilScreen
import com.zaie.cufukaifai.ui.components.KemaskiniDialogHost
import com.zaie.cufukaifai.ui.icons.*

private val bottomNavItems = listOf(
    HomeItem(
        BottomNavTab.Dashboard,
        "Utama",
        HeroiconsHomeFilled,
        HeroiconsHomeOutlined,
    ),
    HomeItem(
        BottomNavTab.Pelepasan,
        "Pelepasan",
        HeroiconsDocumentTextFilled,
        HeroiconsDocumentTextOutlined,
    ),
    HomeItem(
        BottomNavTab.Profil,
        "Profil",
        HeroiconsUserFilled,
        HeroiconsUserOutlined,
    ),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BottomNavHost(
    onNavigate: (CufukaifaiNavKey) -> Unit,
) {
    var selectedTab by rememberSaveable { mutableStateOf(BottomNavTab.Dashboard) }
    var showNavBar by remember { mutableStateOf(true) }
    val motionScheme = MaterialTheme.motionScheme

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        showNavBar = true
    }

    KemaskiniDialogHost()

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
                    onNavigateToAcara = { notifikasiId ->
                        showNavBar = false
                        onNavigate(ButiranAcara(notifikasiId))
                    },
                    onNavigateToAcaraList = {
                        showNavBar = false
                        onNavigate(SenaraiAcara)
                    }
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
                        onNavigate(UrusKategori)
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
    onSelect: (BottomNavTab) -> Unit,
) {
    ShortNavigationBar {
        bottomNavItems.forEach { item ->
            ShortNavigationBarItem(
                icon = {
                    Icon(
                        if (selected == item.key) item.selectedIcon else item.unselectedIcon,
                        contentDescription = null,
                    )
                },
                label = { Text(item.label) },
                selected = selected == item.key,
                onClick = { onSelect(item.key) },
            )
        }
    }
}

data class HomeItem(
    val key: BottomNavTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

enum class BottomNavTab { Dashboard, Pelepasan, Profil }
