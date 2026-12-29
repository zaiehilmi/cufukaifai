package com.zaie.cufukaifai.feature.pelepasan.butiran

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.util.keStringTarikh
import com.zaie.cufukaifai.feature.pelepasan.butiran.components.ButiranPelepasanSectionTitle
import com.zaie.cufukaifai.feature.pelepasan.butiran.components.KesimpulanButiranPelepasanCard
import com.zaie.cufukaifai.feature.pelepasan.butiran.components.ResitUntukPelepasanItem
import com.zaie.cufukaifai.feature.pelepasan.tambahResit.components.TambahResitBottomSheet
import com.zaie.cufukaifai.ui.asString
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.components.NotisTahunBelumBermulaCard
import com.zaie.cufukaifai.ui.contohItemUiTexts
import com.zaie.cufukaifai.ui.deskripsiUiText
import com.zaie.cufukaifai.ui.icons.FeatherPlus
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsReceiptFilled
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsReceiptSparklesFilled
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.namaUiText
import com.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

@OptIn(
    ExperimentalLayoutApi::class,
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
fun ButiranPelepasanScreen(
    kategoriId: String,
    onBack: () -> Unit,
    onNavigateToButiranResit: (String) -> Unit,
    viewModel: ButiranPelepasanViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddResitSheet by rememberSaveable { mutableStateOf(false) }

    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = viewModel.scrollIndex,
        initialFirstVisibleItemScrollOffset = viewModel.scrollOffset
    )

    DisposableEffect(Unit) {
        onDispose {
            viewModel.scrollIndex = listState.firstVisibleItemIndex
            viewModel.scrollOffset = listState.firstVisibleItemScrollOffset
        }
    }

    LaunchedEffect(kategoriId) {
        viewModel.loadData(kategoriId)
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
            if (uiState.kategori?.isAutoClaim != true && !uiState.tahunBelumBermula) {
                SmallExtendedFloatingActionButton(
                    onClick = { showAddResitSheet = true },
                    icon = {
                        Icon(
                            imageVector = FeatherPlus,
                            contentDescription = null,
                        )
                    },
                    text = { Text(R.string.pelepasan_btn_tambah_resit()) },
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
        }
    ) { innerPadding ->
        if (uiState.isLoading && uiState.kategori == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator()
            }
        } else {
            val kategori = uiState.kategori ?: return@Scaffold

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + 4.dp,
                    bottom = innerPadding.calculateBottomPadding() + 88.dp,
                ),
            ) {
                item {
                    Text(
                        text = kategori.namaUiText().asString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 14.dp),
                    )
                }

                item {
                    KesimpulanButiranPelepasanCard(
                        modifier = Modifier.padding(bottom = 20.dp),
                        peratusan = uiState.peratusan,
                        hadMaksimum = kategori.hadMaksimum,
                        baki = uiState.baki,
                        jumlahTelahDigunakan = uiState.jumlahDiguna,
                        isAutoClaim = kategori.isAutoClaim
                    )
                }

                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ButiranPelepasanSectionTitle(R.string.pelepasan_butiran_tentang())

                        Text(
                            text = kategori.deskripsiUiText()?.asString()
                                ?: R.string.pelepasan_butiran_tiada_desc(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 22.sp,
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        val contohItems = kategori.contohItemUiTexts()
                        if (contohItems.isNotEmpty()) {
                            ButiranPelepasanSectionTitle(R.string.pelepasan_butiran_contoh())

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                contohItems.forEach { item ->
                                    SuggestionChip(
                                        onClick = {},
                                        label = {
                                            Text(
                                                text = item.asString(),
                                                style = MaterialTheme.typography.labelMedium,
                                            )
                                        },
                                        shape = MaterialTheme.shapes.extraLarge,
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        ),
                                        border = null,
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                        }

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
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    val isAutoClaim = kategori.isAutoClaim
                                    Icon(
                                        imageVector = if (isAutoClaim) FluentuiSystemIconsReceiptSparklesFilled else FluentuiSystemIconsReceiptFilled,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                    )
                                    Text(
                                        text = if (isAutoClaim) {
                                            R.string.pelepasan_butiran_auto_title()
                                        } else {
                                            R.string.pelepasan_butiran_tiada_resit()
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    )
                                    Text(
                                        text = if (isAutoClaim) {
                                            R.string.pelepasan_butiran_auto_desc()
                                        } else {
                                            R.string.pelepasan_butiran_tiada_resit_hint()
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 40.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                items(
                    items = uiState.resitList,
                    key = { it.id },
                ) { resit ->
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
            kategoriId = kategoriId,
            onDismiss = { showAddResitSheet = false },
            onNavigateToTambahKategori = { /* Not needed here */ },
            onSuccess = {
                viewModel.loadData(kategoriId)
            }
        )
    }
}
