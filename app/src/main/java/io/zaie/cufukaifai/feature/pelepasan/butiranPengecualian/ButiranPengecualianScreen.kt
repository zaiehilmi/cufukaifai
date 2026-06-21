package io.zaie.cufukaifai.feature.pelepasan.butiranPengecualian

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.core.util.keStringTarikh
import io.zaie.cufukaifai.feature.pelepasan.butiran.components.ButiranPelepasanSectionTitle
import io.zaie.cufukaifai.feature.pelepasan.butiran.components.ResitUntukPelepasanItem
import io.zaie.cufukaifai.feature.pelepasan.butiranPengecualian.components.KesimpulanButiranPengecualianCard
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.FeatherPlus
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsReceiptFilled
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ButiranPengecualianScreen(
    pengecualianId: String,
    onBack: () -> Unit,
    onTambahResit: (String) -> Unit,
    onNavigateToButiranResit: (String) -> Unit,
    viewModel: ButiranPengecualianViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(pengecualianId) {
        viewModel.loadData(pengecualianId)
    }

    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
        topBar = {
            AppTopBar(
                titleText = uiState.pengecualian?.nama ?: "Butiran",
                onPressNavIcon = onBack,
                scrollBehavior = topAppBarScrollBehavior
            )
        },
        floatingActionButton = {
            SmallExtendedFloatingActionButton(
                onClick = { onTambahResit(pengecualianId) },
                icon = { Icon(FeatherPlus, null) },
                text = { Text("Tambah Resit") },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
            )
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
            return@Scaffold
        }

        val pengecualian = uiState.pengecualian ?: return@Scaffold

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + 80.dp
            ),
        ) {
            item {
                KesimpulanButiranPengecualianCard(
                    modifier = Modifier.padding(bottom = 20.dp),
                    jumlahTerkumpul = uiState.jumlahDiguna
                )
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ButiranPelepasanSectionTitle("Tentang Pengecualian Ini")
                    Text(
                        text = pengecualian.deskripsiRingkas ?: "Tiada deskripsi tersedia.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 22.sp,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    ButiranPelepasanSectionTitle("Resit (${uiState.resitList.size})")
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (uiState.resitList.isEmpty()) {
                item {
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
                                "Tiada resit lagi",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }

            items(items = uiState.resitList, key = { it.id }) { resit ->
                ResitUntukPelepasanItem(
                    vendor = resit.vendor ?: "Tiada Nama",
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
