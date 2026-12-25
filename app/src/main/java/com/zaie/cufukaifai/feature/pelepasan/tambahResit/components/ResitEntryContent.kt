package com.zaie.cufukaifai.feature.pelepasan.tambahResit.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.feature.pelepasan.tambahResit.TambahResitUiState

@Composable
fun ResitEntryContent(
    uiState: TambahResitUiState,
    onVendorChange: (String) -> Unit,
    onAmaunChange: (String) -> Unit,
    onTarikhSelected: (kotlinx.datetime.LocalDate?) -> Unit,
    onNotaChange: (String) -> Unit,
    onKategoriSelected: (String, Boolean) -> Unit,
    onTambahKategori: () -> Unit,
    onGambarSelected: (android.net.Uri?, String?) -> Unit,
    onClearGambar: () -> Unit,
    onBukaPreview: () -> Unit,
    isKategoriFixed: Boolean,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            KategoriResitPicker(
                selectedKategoriId = uiState.selectedKategoriId,
                isRebat = uiState.isRebat,
                senaraiKategori = uiState.senaraiKategori,
                senaraiRebat = uiState.senaraiRebat,
                onKategoriSelected = onKategoriSelected,
                onTambahKategori = onTambahKategori,
                isLoading = uiState.isLoadingKategori,
                isFixed = isKategoriFixed
            )
        }

        item {
            GambarResitSection(
                gambarUri = uiState.gambarUri,
                existingGambarUrl = uiState.existingGambarUrl,
                gambarNama = uiState.gambarNama,
                isScanning = uiState.isScanning,
                mesejImbas = uiState.mesejImbas,
                onBukaPreview = onBukaPreview,
                onGambarSelected = onGambarSelected,
                onClearGambar = onClearGambar,
            )
        }

        item {
            TambahResitForm(
                vendor = uiState.vendor,
                onVendorChange = onVendorChange,
                amaun = uiState.amaun,
                onAmaunChange = onAmaunChange,
                tarikh = uiState.tarikh,
                onTarikhSelected = onTarikhSelected,
                nota = uiState.nota,
                onNotaChange = onNotaChange,
                medanDariGambar = uiState.medanDariGambar,
            )
        }
    }
}
