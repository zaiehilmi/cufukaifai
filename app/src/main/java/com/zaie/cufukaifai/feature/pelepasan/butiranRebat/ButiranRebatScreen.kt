package com.zaie.cufukaifai.feature.pelepasan.butiranRebat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.util.keStringTarikh
import com.zaie.cufukaifai.feature.pelepasan.butiran.components.ButiranPelepasanSectionTitle
import com.zaie.cufukaifai.feature.pelepasan.butiran.components.ResitUntukPelepasanItem
import com.zaie.cufukaifai.feature.pelepasan.butiranRebat.components.KesimpulanButiranRebatCard
import com.zaie.cufukaifai.feature.pelepasan.tambahResit.components.TambahResitBottomSheet
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.components.NotisTahunBelumBermulaCard
import com.zaie.cufukaifai.ui.icons.FeatherPlus
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsReceiptFilled
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ButiranRebatScreen(
    rebatId: String,
    onBack: () -> Unit,
    onNavigateToButiranResit: (String) -> Unit,
    viewModel: ButiranRebatViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddResitSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(rebatId) {
        viewModel.loadData(rebatId)
    }

    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = null,
                onPressNavIcon = onBack,
                scrollBehavior = topAppBarScrollBehavior,
                transparentOnScroll = true,
            )
        },
        floatingActionButton = {
            if (!uiState.tahunBelumBermula) {
                SmallExtendedFloatingActionButton(
                    onClick = { showAddResitSheet = true },
                    icon = { Icon(FeatherPlus, null) },
                    text = { Text(R.string.pelepasan_btn_tambah_resit()) },
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator()
            }
        } else {
            val rebat = uiState.rebat ?: return@Scaffold

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + 4.dp,
                    bottom = innerPadding.calculateBottomPadding() + 88.dp,
                ),
            ) {
                item {
                    Text(
                        text = rebat.nama,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 14.dp),
                    )
                }

                item {
                    KesimpulanButiranRebatCard(
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 20.dp),
                        jumlahTerkumpul = uiState.jumlahDiguna
                    )
                }

                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ButiranPelepasanSectionTitle(R.string.pelepasan_rebat_tentang())
                        Text(
                            text = rebat.deskripsiRingkas ?: R.string.pelepasan_butiran_tiada_desc(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 22.sp,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        ButiranPelepasanSectionTitle(R.string.pelepasan_butiran_resit_count(uiState.resitList.size))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (uiState.resitList.isEmpty()) {
                    item {
                        if (uiState.tahunBelumBermula && uiState.tahunTaksiran != null) {
                            NotisTahunBelumBermulaCard(
                                tahun = uiState.tahunTaksiran!!.tahun,
                                modifier = Modifier
                                    .padding(horizontal = 20.dp)
                                    .padding(top = 8.dp),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        FluentuiSystemIconsReceiptFilled,
                                        null,
                                        modifier = Modifier.size(48.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                    )
                                    Text(
                                        R.string.pelepasan_butiran_tiada_resit(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                }

                items(items = uiState.resitList, key = { it.id }) { resit ->
                    ResitUntukPelepasanItem(
                        vendor = resit.vendor ?: R.string.pelepasan_butiran_tiada_nama(),
                        tarikh = resit.tarikh.keStringTarikh(),
                        amaun = resit.amaun,
                        nota = resit.nota,
                        adaGambar = !resit.gambarUrl.isNullOrBlank(),
                        onPress = { onNavigateToButiranResit(resit.id) },
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    if (showAddResitSheet) {
        TambahResitBottomSheet(
            kategoriId = rebatId,
            isRebat = true,
            onDismiss = { showAddResitSheet = false },
            onNavigateToTambahKategori = { /* Not needed */ },
            onSuccess = {
                viewModel.loadData(rebatId)
            }
        )
    }
}
