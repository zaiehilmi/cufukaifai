package com.zaie.cufukaifai.feature.acara.tambah

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R.string.acara_btn_save
import com.zaie.cufukaifai.R.string.acara_title_edit
import com.zaie.cufukaifai.feature.acara.tambah.components.AcaraForm
import com.zaie.cufukaifai.ui.asString
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.bottomFade
import com.zaie.cufukaifai.ui.theme.imeViewportPadding
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahAcaraScreen(
    notifikasiId: String? = null,
    onBack: () -> Unit,
    viewModel: TambahAcaraViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    LaunchedEffect(notifikasiId) {
        if (notifikasiId != null) {
            viewModel.muatAcara(notifikasiId)
        }
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onBack()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = acara_title_edit(),
                onPressNavIcon = onBack,
                isLoading = uiState.isLoading,
                scrollBehavior = topAppBarScrollBehavior
            )
        },
        bottomBar = {
            AppButton(
                onPress = viewModel::simpan,
                enabled = uiState.isFormValid && !uiState.isLoading,
                isLoading = uiState.isLoading,
                positionedAtBottom = true
            ) {
                Text(
                    text = acara_btn_save(),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imeViewportPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(
                    top = innerPadding.calculateTopPadding() + 24.dp,
                    bottom = innerPadding.calculateBottomPadding() + 24.dp,
                ),
        ) {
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

            uiState.error?.let { err ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = err.asString(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
