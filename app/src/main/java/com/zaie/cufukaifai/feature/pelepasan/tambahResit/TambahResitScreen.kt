package com.zaie.cufukaifai.feature.pelepasan.tambahResit

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.feature.pelepasan.tambahResit.components.ImbasResitPreviewDialog
import com.zaie.cufukaifai.feature.pelepasan.tambahResit.components.ResitEntryContent
import com.zaie.cufukaifai.ui.asString
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppSnackbarHost
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.components.ImageCompressionDialog
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.bottomFade
import com.zaie.cufukaifai.ui.theme.imeViewportPadding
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

    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    LaunchedEffect(kategoriId, resitId, isRebat) {
        if (resitId != null) {
            viewModel.muatResit(resitId)
        } else {
            viewModel.setInitialKategori(kategoriId, isRebat)
        }
    }

    val errorText = uiState.error?.asString()
    LaunchedEffect(errorText) {
        errorText?.let {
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
                titleText = if (uiState.editResitId != null) {
                    R.string.pelepasan_btn_kemaskini_resit()
                } else {
                    R.string.pelepasan_btn_tambah_resit()
                },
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
                    text = if (uiState.isSubmitting) R.string.resit_btn_menyimpan() else R.string.resit_btn_simpan(),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    ) { paddingValues ->
        ResitEntryContent(
            uiState = uiState,
            onVendorChange = viewModel::setVendor,
            onAmaunChange = viewModel::setAmaun,
            onTarikhSelected = viewModel::setTarikh,
            onNotaChange = viewModel::setNota,
            onKategoriSelected = viewModel::setKategori,
            onTambahKategori = onNavigateToTambahKategori,
            onGambarSelected = viewModel::setGambar,
            onClearGambar = viewModel::clearGambar,
            onBukaPreview = viewModel::bukaImbasPreview,
            isKategoriFixed = !kategoriId.isNullOrBlank(),
            modifier = Modifier
                .fillMaxSize()
                .imeViewportPadding(),
            contentPadding = PaddingValues(
                top = paddingValues.calculateTopPadding() + 16.dp,
                bottom = paddingValues.calculateBottomPadding() + 24.dp,
                start = 20.dp,
                end = 20.dp
            )
        )
    }

    if (uiState.showImbasPreview && uiState.gambarUri != null) {
        ImbasResitPreviewDialog(
            gambarUri = uiState.gambarUri!!,
            isScanning = uiState.isScanning,
            hasilImbas = uiState.hasilImbasResit,
            tagAwal = uiState.tagTerakhir,
            mesejImbas = uiState.mesejImbas?.asString(),
            onGunakan = viewModel::terapkanHasilTag,
            onDismiss = viewModel::tutupImbasPreview,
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
