package com.zaie.cufukaifai.feature.profil.tambahPekerjaan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.feature.profil.senaraiPekerjaan.components.PekerjaanForm
import com.zaie.cufukaifai.ui.asString
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppSnackbarHost
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.bottomFade
import com.zaie.cufukaifai.ui.theme.imeViewportPadding
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahPekerjaanScreen(
    tahunId: String,
    pekerjaanId: String? = null,
    onBack: () -> Unit,
    viewModel: TambahPekerjaanViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    LaunchedEffect(tahunId, pekerjaanId) {
        viewModel.setTahunId(tahunId)
        if (pekerjaanId != null) {
            viewModel.muatPekerjaan(pekerjaanId)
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
                titleText = if (pekerjaanId != null) {
                    R.string.pekerjaan_title_kemaskini()
                } else {
                    R.string.pekerjaan_btn_tambah()
                },
                onPressNavIcon = onBack,
                scrollBehavior = topAppBarScrollBehavior,
            )
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        bottomBar = {
            AppButton(
                onPress = { viewModel.simpan(onSuccess = onBack) },
                enabled = uiState.isFormValid && !uiState.isSubmitting,
                isLoading = uiState.isSubmitting,
                positionedAtBottom = true
            ) {
                Text(R.string.pekerjaan_btn_simpan_maklumat())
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
                    top = innerPadding.calculateTopPadding() + 20.dp,
                    bottom = innerPadding.calculateBottomPadding() + 24.dp,
                ),
        ) {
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
    }
}
