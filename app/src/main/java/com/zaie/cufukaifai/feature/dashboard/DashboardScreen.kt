package com.zaie.cufukaifai.feature.dashboard

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.R.string.dashboard_label_perincian
import com.zaie.cufukaifai.feature.dashboard.components.*
import com.zaie.cufukaifai.ui.components.AppSectionLabel
import com.zaie.cufukaifai.ui.components.KategoriTidakBerkaitanSection
import com.zaie.cufukaifai.ui.components.NotisTahunBelumBermulaCard
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.util.PanduanOnboarding
import com.zaie.cufukaifai.util.RequestNotificationPermission
import org.koin.androidx.compose.koinViewModel

@OptIn(
    ExperimentalMaterial3Api::class
)
@Composable
fun DashboardScreen(
    onTapKategori: (String) -> Unit = {},
    onTapRebat: (String) -> Unit = {},
    onUrusTahun: () -> Unit = {},
    onUrusKategori: (String) -> Unit = {},
    onNavigateToAcara: (String) -> Unit = {},
    onNavigateToAcaraList: () -> Unit = {},
    onTapAnggaranCukai: (String, Int) -> Unit = { _, _ -> },
    onMuatNaikSlip: (String) -> Unit = {},
    onTambahResit: () -> Unit = {},
    viewModel: DashboardViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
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
                senaraiTahunAkanDatang = uiState.tahunAkanDatang,
                tahunAktif = uiState.tahunAktif,
                onTahunSelected = viewModel::pilihTahun,
                onKembaliTahunSemasa = viewModel::kembaliKeTahunSemasa,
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
            contentPadding = PaddingValues(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // ── Pemberitahuan banner ──
            item {
                AnimatedVisibility(
                    modifier = Modifier.padding(horizontal = 20.dp),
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

            // ── Kad Langkah Mula (pengguna baharu) ──
            item {
                AnimatedVisibility(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    visible = uiState.tunjukPanduanLangkahMula,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut(),
                ) {
                    PanduanLangkahMulaCard(
                        status = uiState.statusLangkahMula,
                        bolehRekodResit = uiState.tahunAktif?.belumBermula == false,
                        onPressTambahTahun = onUrusTahun,
                        onPressUrusKategori = {
                            uiState.tahunAktif?.let { onUrusKategori(it.id) } ?: onUrusTahun()
                        },
                        onPressMuatNaikSlip = {
                            uiState.tahunAktif?.let { onMuatNaikSlip(it.id) } ?: onUrusTahun()
                        },
                        onPressTambahResit = onTambahResit,
                        onPressBukaPanduan = {
                            PanduanOnboarding.bukaPautanLuaran(context, PanduanOnboarding.PANDUAN_URL)
                        },
                        onPressTutup = viewModel::tutupPanduanLangkahMula,
                    )
                }
            }

            // ── Hero summary card ──
            item {
                KesimpulanPelepasanCard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    jumlahDiguna = uiState.jumlahDigunaKeseluruhan,
                    hadMaksimum = uiState.hadMaksimumKeseluruhan,
                    jumlahRebat = uiState.jumlahRebatKeseluruhan,
                )
            }

            // ── Kad Anggaran Cukai & Pulangan PCB / Notis Tahun Belum Bermula ──
            val tahunAktif = uiState.tahunAktif
            if (tahunAktif != null && !uiState.isLoading) {
                item {
                    if (tahunAktif.belumBermula) {
                        NotisTahunBelumBermulaCard(
                            tahun = tahunAktif.tahun,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    } else {
                        AnggaranCukaiCard(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            anggaran = uiState.anggaranCukai,
                            onPress = { onTapAnggaranCukai(tahunAktif.id, tahunAktif.tahun) },
                            onPressMuatNaikSlip = { onMuatNaikSlip(tahunAktif.id) },
                        )
                    }
                }
            }

            // ── Rebat Section ──
            if (uiState.rebatList.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))

                    RebatGroupSection(
                        items = uiState.rebatList,
                        onTapItem = onTapRebat
                    )

                }
            }

            // ── Section label ──
            item {
                Spacer(modifier = Modifier.height(4.dp))
                AppSectionLabel(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    text = dashboard_label_perincian()
                )
            }

            // ── Relief groups (expandable) ──
            if (tunjukPaparanKosong) {
                item {
                    if (uiState.tahunAktif == null) {
                        PaparanPelepasanKosong(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            teksButang = R.string.dashboard_btn_tambah_tahun(),
                            onPressTindakan = onUrusTahun,
                        )
                    } else {
                        PaparanPelepasanKosong(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            teksButang = R.string.dashboard_btn_urus_kategori(),
                            onPressTindakan = { onUrusKategori(uiState.tahunAktif!!.id) },
                        )
                    }
                }
            } else {
                items(
                    items = uiState.reliefGroups,
                    key = { it.model.nama },
                ) { group ->
                    PelepasanGroupSection(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        group = group,
                        onToggle = { viewModel.toggleGroup(group.model.nama) },
                        onTapItem = { item ->
                            Log.i("DashboardScreen", "Pilih ${item.id}")
                            onTapKategori(item.id)
                        },
                    )
                }
            }

            if (uiState.kategoriTidakBerkaitan.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    KategoriTidakBerkaitanSection(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        items = uiState.kategoriTidakBerkaitan,
                        isExpanded = uiState.isTidakBerkaitanExpanded,
                        onPressToggle = viewModel::toggleTidakBerkaitan,
                        onPressItem = { item -> onTapKategori(item.id) },
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
