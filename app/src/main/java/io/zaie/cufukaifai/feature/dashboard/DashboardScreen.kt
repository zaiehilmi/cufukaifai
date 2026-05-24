package io.zaie.cufukaifai.feature.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.zaie.cufukaifai.feature.dashboard.components.DashboardTopBar
import io.zaie.cufukaifai.feature.dashboard.components.DeadlineBanner
import io.zaie.cufukaifai.feature.dashboard.components.KesimpulanPelepasanCard
import io.zaie.cufukaifai.feature.dashboard.components.PelepasanGroupSection
import io.zaie.cufukaifai.navigation.FloatingPillNav
import io.zaie.cufukaifai.navigation.PillNavDestination

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DashboardScreen(
    onNavigateToProfil: () -> Unit = {},
    onNavigateToPelepasan: () -> Unit = {},
    onTapKategori: (String) -> Unit = {},
    viewModel: DashboardViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    var selectedNav by rememberSaveable { mutableStateOf(PillNavDestination.DASHBOARD) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = { DashboardTopBar(scrollBehavior, viewModel) }
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    LoadingIndicator()
                }
                return@Surface
            }

            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 16.dp,
                        bottom = 100.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // ── Deadline banner ──
                    item {
                        AnimatedVisibility(
                            visible = uiState.showDeadlineBanner,
                            enter = fadeIn() + slideInVertically(),
                            exit = fadeOut(),
                        ) {
                            uiState.tahunAktif?.let { tahun ->
                                DeadlineBanner(
                                    tarikhDeadline = tahun.tarikhExpire,
                                    hariSebelumDeadline = tahun.hariSebelumDeadline,
                                    onDismiss = viewModel::dismissBanner,
                                )
                            }
                        }
                    }

                    // ── Hero summary card ──
                    item {
                        KesimpulanPelepasanCard(
                            jumlahDiguna = uiState.jumlahDigunaKeseluruhan,
                            hadMaksimum = uiState.hadMaksimumKeseluruhan,
                            peratusan = uiState.peratusanKeseluruhan,
                        )
                    }

                    // ── Section label ──
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "PERINCIAN PELEPASAN",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            letterSpacing = MaterialTheme.typography.labelSmall.letterSpacing,
                        )
                    }

                    // ── Relief groups (expandable) ──
                    items(
                        items = uiState.reliefGroups,
                        key = { it.nama },
                    ) { group ->
                        PelepasanGroupSection(
                            group = group,
                            onToggle = { viewModel.toggleGroup(group.nama) },
                            onTapItem = { item -> onTapKategori(item.id) },
                        )
                    }
                }

                // ── Floating pill nav ──
                FloatingPillNav(
                    selected = selectedNav,
                    onSelect = { destination ->
                        selectedNav = destination
                        when (destination) {
                            PillNavDestination.PROFIL -> onNavigateToProfil()
                            PillNavDestination.PELEPASAN -> onNavigateToPelepasan()
                            PillNavDestination.DASHBOARD -> Unit
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                )
            }
        }
    }
}
