package io.zaie.cufukaifai.feature.dashboard

import android.util.Log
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.feature.dashboard.components.*
import io.zaie.cufukaifai.util.RequestNotificationPermission
import org.koin.androidx.compose.koinViewModel

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
fun DashboardScreen(
    onTapKategori: (String) -> Unit = {},
    onTapPengecualian: (String) -> Unit = {},
    onUrusTahun: () -> Unit = {},
    onNavigateToAcara: (String) -> Unit = {},
    onNavigateToAcaraList: () -> Unit = {},
    viewModel: DashboardViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    RequestNotificationPermission()

    val tunjukPaparanKosong = !uiState.isLoading &&
            (uiState.reliefGroups.isEmpty() || uiState.reliefGroups.all { it.model.items.isEmpty() })

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            DashboardTopBar(
                scrollBehavior = scrollBehavior,
                senaraiTahun = uiState.tahunList,
                tahunAktif = uiState.tahunAktif,
                onTahunSelected = viewModel::pilihTahun,
                onUrusTahun = onUrusTahun,
                onNavigateToKalendar = onNavigateToAcaraList,
                isLoading = uiState.isLoading
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // ── Pemberitahuan banner ──
            item {
                AnimatedVisibility(
                    visible = uiState.unreadPemberitahuan != null,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut(),
                ) {
                    uiState.unreadPemberitahuan?.let { notif ->
                        PemberitahuanBanner(
                            title = notif.tajuk,
                            subTitle = notif.subTajuk
                                ?: (notif.kandungan.take(60) + if (notif.kandungan.length > 60) "..." else ""),
                            onPress = {
                                Log.i("DashboardScreen", "Buka pemberitahuan ${notif.id}")
                                onNavigateToAcara(notif.id)
                            },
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
                    jumlahPengecualian = uiState.jumlahPengecualianKeseluruhan,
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
            if (tunjukPaparanKosong) {
                item { PaparanPelepasanKosong() }
            } else {
                items(
                    items = uiState.reliefGroups,
                    key = { it.model.nama },
                ) { group ->
                    PelepasanGroupSection(
                        group = group,
                        onToggle = { viewModel.toggleGroup(group.model.nama) },
                        onTapItem = { item ->
                            Log.i("DashboardScreen", "Pilih ${item.id}")
                            onTapKategori(item.id)
                        },
                    )
                }
            }

            // ── Pengecualian Section ──
            if (uiState.pengecualianList.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(24.dp))

                    PengecualianDashboardSection(
                        items = uiState.pengecualianList,
                        onTapItem = onTapPengecualian
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
