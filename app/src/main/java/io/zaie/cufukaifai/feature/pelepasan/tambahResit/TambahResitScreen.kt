package io.zaie.cufukaifai.feature.pelepasan.tambahResit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.feature.pelepasan.tambahResit.components.GambarResitSection
import io.zaie.cufukaifai.feature.pelepasan.tambahResit.components.KategoriResitPicker
import io.zaie.cufukaifai.feature.pelepasan.tambahResit.components.TambahResitDatePicker
import io.zaie.cufukaifai.feature.pelepasan.tambahResit.components.TambahResitForm
import io.zaie.cufukaifai.ui.components.AppButton
import io.zaie.cufukaifai.ui.components.AppSnackbarHost
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.components.ImageCompressionDialog
import io.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahResitScreen(
    kategoriId: String?,
    resitId: String? = null,
    isRebat: Boolean = false,
    onBack: () -> Unit,
    onNavigateToTambahKategori: () -> Unit,
    viewModel: TambahResitViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDatePicker by remember { mutableStateOf(false) }

    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    LaunchedEffect(kategoriId, resitId, isRebat) {
        if (resitId != null) {
            viewModel.muatResit(resitId)
        } else {
            viewModel.setInitialKategori(kategoriId, isRebat)
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        modifier = Modifier
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = if (uiState.editResitId != null) "Kemaskini Resit" else "Tambah Resit",
                onPressNavIcon = onBack,
                scrollBehavior = topAppBarScrollBehavior
            )
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        bottomBar = {
            AppButton(
                onPress = {
                    viewModel.submit(
                        onSuccess = onBack
                    )
                },
                enabled = uiState.isFormValid && !uiState.isSubmitting,
                isLoading = uiState.isSubmitting,
                positionedAtBottom = true
            ) {
                Text(
                    text = if (uiState.isSubmitting) "Menyimpan..." else "Simpan Resit",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = paddingValues.calculateTopPadding() + 16.dp,
                bottom = paddingValues.calculateBottomPadding() + 100.dp,
                start = 20.dp,
                end = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                KategoriResitPicker(
                    selectedKategoriId = uiState.selectedKategoriId,
                    isRebat = uiState.isRebat,
                    senaraiKategori = uiState.senaraiKategori,
                    senaraiRebat = uiState.senaraiRebat,
                    onKategoriSelected = viewModel::setKategori,
                    onTambahKategori = onNavigateToTambahKategori,
                    isLoading = uiState.isLoadingKategori,
                    isFixed = !kategoriId.isNullOrBlank()
                )
            }

            item {
                TambahResitForm(
                    vendor = uiState.vendor,
                    onVendorChange = viewModel::setVendor,
                    amaun = uiState.amaun,
                    onAmaunChange = viewModel::setAmaun,
                    tarikh = uiState.tarikh,
                    onTarikhClick = { showDatePicker = true },
                    nota = uiState.nota,
                    onNotaChange = viewModel::setNota,
                )
            }

            item {
                GambarResitSection(
                    gambarUri = uiState.gambarUri,
                    existingGambarUrl = uiState.existingGambarUrl,
                    gambarNama = uiState.gambarNama,
                    onGambarSelected = viewModel::setGambar,
                    onClearGambar = viewModel::clearGambar,
                )
            }
        }
    }

    if (showDatePicker) {
        TambahResitDatePicker(
            onDismiss = { showDatePicker = false },
            onDateSelected = viewModel::setTarikh
        )
    }

    if (uiState.showCompressionDialog && uiState.pendingOriginalBytes != null && uiState.pendingCompressedBytes != null) {
        ImageCompressionDialog(
            originalBytes = uiState.pendingOriginalBytes!!,
            compressedBytes = uiState.pendingCompressedBytes!!,
            onConfirm = { useCompressed ->
                viewModel.onConfirmCompression(useCompressed, onSuccess = onBack)
            },
            onDismiss = { viewModel.onCancelCompression() }
        )
    }
}
