package com.zaie.cufukaifai.feature.profil.senaraiPekerjaan.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R.string.pekerjaan_btn_tambah
import com.zaie.cufukaifai.R.string.pekerjaan_title_tambah
import com.zaie.cufukaifai.feature.profil.tambahPekerjaan.TambahPekerjaanViewModel
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.invoke
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PekerjaanBottomSheet(
    tahunId: String,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: TambahPekerjaanViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    LaunchedEffect(tahunId) {
        viewModel.setTahunId(tahunId)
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
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 120.dp)
            ) {
                Text(
                    text = pekerjaan_title_tambah(),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                PekerjaanForm(
                    namaMajikan = uiState.namaMajikan,
                    onNamaMajikanChange = viewModel::setNamaMajikan,
                    noPendaftaran = uiState.noPendaftaran,
                    onNoPendaftaranChange = viewModel::setNoPendaftaran,
                    tarikhMula = uiState.tarikhMula,
                    tarikhTamat = uiState.tarikhTamat,
                    onDatesSelected = { mula, tamat ->
                        viewModel.setTarikhMula(mula)
                        viewModel.setTarikhTamat(tamat)
                    }
                )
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
                        viewModel.simpan(onSuccess = {
                            onSuccess()
                            onDismiss()
                        })
                    },
                    enabled = uiState.isFormValid && !uiState.isSubmitting,
                    isLoading = uiState.isSubmitting,
                    horizontalPadding = 24.dp,
                    modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    Text(pekerjaan_btn_tambah())
                }
            }
        }
    }
}
