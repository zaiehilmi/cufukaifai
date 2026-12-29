package com.zaie.cufukaifai.feature.acara.tambah.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.feature.acara.tambah.TambahAcaraViewModel
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.invoke
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahAcaraBottomSheet(
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: TambahAcaraViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            viewModel.clearForm()
            onSuccess()
            onDismiss()
        }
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 120.dp) // Space for floating button
            ) {
                Text(
                    text = R.string.acara_sheet_title(),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                AcaraForm(
                    tajuk = uiState.tajuk,
                    onTajukChange = viewModel::onTajukChange,
                    subTajuk = uiState.subTajuk,
                    onSubTajukChange = viewModel::onSubTajukChange,
                    kandungan = uiState.kandungan,
                    onKandunganChange = viewModel::onKandunganChange,
                    tarikhMula = uiState.tarikhMula,
                    tarikhAkhir = uiState.tarikhAkhir,
                    onDatesSelected = { mula, akhir ->
                        mula?.let { viewModel.onTarikhMulaChange(it) }
                        akhir?.let { viewModel.onTarikhAkhirChange(it) }
                    },
                    hantarNotifikasi = uiState.hantarNotifikasiSistem,
                    onHantarNotifikasiChange = viewModel::onHantarNotifikasiSistemChange
                )
            }

            // Floating Button at Bottom
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                androidx.compose.ui.graphics.Color.Transparent,
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .padding(top = 24.dp)
            ) {
                AppButton(
                    onPress = viewModel::simpan,
                    enabled = uiState.isFormValid && !uiState.isLoading,
                    isLoading = uiState.isLoading,
                    horizontalPadding = 24.dp,
                    modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    Text(R.string.acara_btn_simpan())
                }
            }
        }
    }
}
