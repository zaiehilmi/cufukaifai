package io.zaie.cufukaifai.feature.pelepasan.tambahResit

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.feature.pelepasan.tambahResit.components.GambarResitSection
import io.zaie.cufukaifai.feature.pelepasan.tambahResit.components.TambahResitDatePicker
import io.zaie.cufukaifai.feature.pelepasan.tambahResit.components.TambahResitForm
import io.zaie.cufukaifai.ui.components.AppButton
import io.zaie.cufukaifai.ui.components.AppSnackbarHost
import io.zaie.cufukaifai.ui.components.AppTopBar
import org.koin.androidx.compose.koinViewModel

@Composable
fun TambahResitScreen(
    kategoriId: String,
    onBack: () -> Unit,
    viewModel: TambahResitViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                titleText = "Tambah Resit",
                onPressNavIcon = onBack,
            )
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        bottomBar = {
            AppButton(
                modifier = Modifier.fillMaxWidth(),
                onPress = {
                    viewModel.submit(
                        "cd92c58c-01ec-48c3-922d-d4ff344c6c83",
                        onSuccess = onBack
                    )
                },
                enabled = uiState.isFormValid && !uiState.isSubmitting,
                isLoading = uiState.isSubmitting,
                postitionedAtBottom = true
            ) {
                Text(
                    text = if (uiState.isSubmitting) "Menyimpan..." else "Simpan Resit",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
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

                GambarResitSection(
                    gambarUri = uiState.gambarUri,
                    gambarNama = uiState.gambarNama,
                    onGambarSelected = viewModel::setGambar,
                    onClearGambar = viewModel::clearGambar,
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showDatePicker) {
        TambahResitDatePicker(
            onDismiss = { showDatePicker = false },
            onDateSelected = viewModel::setTarikh
        )
    }
}
