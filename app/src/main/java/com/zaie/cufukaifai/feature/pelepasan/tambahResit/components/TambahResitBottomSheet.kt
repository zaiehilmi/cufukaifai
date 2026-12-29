package com.zaie.cufukaifai.feature.pelepasan.tambahResit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.feature.pelepasan.tambahResit.TambahResitViewModel
import com.zaie.cufukaifai.ui.asString
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.ImageCompressionDialog
import com.zaie.cufukaifai.ui.invoke
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahResitBottomSheet(
    kategoriId: String?,
    isRebat: Boolean = false,
    onDismiss: () -> Unit,
    onNavigateToTambahKategori: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: TambahResitViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val density = LocalDensity.current
    val enabledValues = remember { setOf(SheetValue.Hidden, SheetValue.Expanded) }
    val positionalThreshold = remember(density) { { with(density) { 220.dp.toPx() } } }
    val velocityThreshold = remember(density) { { with(density) { 800.dp.toPx() } } }
    val sheetState = rememberSaveable(
        enabledValues,
        saver = SheetState.Saver(
            enabledValues = enabledValues,
            positionalThreshold = positionalThreshold,
            velocityThreshold = velocityThreshold,
            confirmValueChange = { true },
        )
    ) {
        SheetState(
            enabledValues = enabledValues,
            positionalThreshold = positionalThreshold,
            velocityThreshold = velocityThreshold,
            initialValue = SheetValue.Hidden,
            confirmValueChange = { true },
        )
    }
    val absorbDownwardFling = remember {
        object : NestedScrollConnection {
            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity =
                if (available.y > 0f) Velocity(0f, available.y) else Velocity.Zero
        }
    }

    LaunchedEffect(kategoriId, isRebat) {
        viewModel.setInitialKategori(kategoriId, isRebat)
    }

    ModalBottomSheet(
        onDismissRequest = {
            viewModel.clearForm()
            onDismiss()
        },
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = R.string.resit_sheet_title_baru(),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .nestedScroll(absorbDownwardFling)
                ) {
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
                            .fillMaxWidth()
                            .imePadding(),
                        contentPadding = PaddingValues(bottom = 120.dp)
                    )
                }
            }

            // Floating Button
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .padding(top = 24.dp)
            ) {
                AppButton(
                    onPress = {
                        viewModel.submit(onSuccess = {
                            viewModel.clearForm()
                            onSuccess()
                            onDismiss()
                        })
                    },
                    enabled = uiState.isFormValid && !uiState.isSubmitting,
                    isLoading = uiState.isSubmitting,
                    horizontalPadding = 24.dp,
                    modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    Text(R.string.resit_btn_simpan())
                }
            }
        }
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
                viewModel.onConfirmCompression(useCompressed, onSuccess = {
                    viewModel.clearForm()
                    onSuccess()
                    onDismiss()
                })
            },
            onDismiss = { viewModel.onCancelCompression() }
        )
    }
}
