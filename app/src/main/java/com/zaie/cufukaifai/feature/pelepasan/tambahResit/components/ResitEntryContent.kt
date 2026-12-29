package com.zaie.cufukaifai.feature.pelepasan.tambahResit.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.util.sekarang
import com.zaie.cufukaifai.feature.pelepasan.tambahResit.TambahResitUiState
import com.zaie.cufukaifai.ui.asString
import com.zaie.cufukaifai.ui.components.AmaranTahunFinalisasiCard
import com.zaie.cufukaifai.ui.components.NotisTahunBelumBermulaCard
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import kotlinx.datetime.LocalDate

@Composable
fun ResitEntryContent(
    uiState: TambahResitUiState,
    onVendorChange: (String) -> Unit,
    onAmaunChange: (String) -> Unit,
    onTarikhSelected: (LocalDate?) -> Unit,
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
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val tahunAktif = uiState.tahunAktif
        when {
            uiState.tahunBelumBermula && tahunAktif != null -> {
                NotisTahunBelumBermulaCard(tahun = tahunAktif.tahun)
            }
            uiState.perluAmaranFinalisasi && tahunAktif != null -> {
                AmaranTahunFinalisasiCard(
                    tahun = tahunAktif.tahun,
                    status = tahunAktif.status,
                )
            }
        }

        uiState.error?.let { mesejRalat ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            ) {
                Text(
                    text = mesejRalat.asString(),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }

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

        GambarResitSection(
            gambarUri = uiState.gambarUri,
            existingGambarUrl = uiState.existingGambarUrl,
            gambarNama = uiState.gambarNama,
            isScanning = uiState.isScanning,
            mesejImbas = uiState.mesejImbas?.asString(),
            onBukaPreview = onBukaPreview,
            onGambarSelected = onGambarSelected,
            onClearGambar = onClearGambar,
        )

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
            tarikhMula = tahunAktif?.tarikhMula,
            tarikhAkhir = tahunAktif?.tarikhAkhir,
            mesejRalatTarikh = uiState.ralatTarikh?.asString(),
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ResitEntryContentNormalPreview() {
    CufukaifaiTheme {
        ResitEntryContent(
            uiState = TambahResitUiState(
                vendor = "Popular Bookstore",
                amaun = "120.00",
                tarikh = LocalDate(2026, 5, 10),
                tahunAktif = TahunTaksiran(
                    id = "2026",
                    tahun = 2026,
                    tarikhMula = LocalDate(2026, 1, 1),
                    tarikhAkhir = LocalDate(2026, 12, 31),
                    tarikhExpire = LocalDate(2033, 12, 31),
                    status = TahunStatus.DRAFT,
                    createdAt = sekarang(),
                ),
            ),
            onVendorChange = {},
            onAmaunChange = {},
            onTarikhSelected = {},
            onNotaChange = {},
            onKategoriSelected = { _, _ -> },
            onTambahKategori = {},
            onGambarSelected = { _, _ -> },
            onClearGambar = {},
            onBukaPreview = {},
            isKategoriFixed = false,
            contentPadding = PaddingValues(16.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ResitEntryContentFinalizedPreview() {
    CufukaifaiTheme {
        ResitEntryContent(
            uiState = TambahResitUiState(
                vendor = "Klinik Kesihatan",
                amaun = "85.00",
                tarikh = LocalDate(2025, 8, 12),
                tahunAktif = TahunTaksiran(
                    id = "2025",
                    tahun = 2025,
                    tarikhMula = LocalDate(2025, 1, 1),
                    tarikhAkhir = LocalDate(2025, 12, 31),
                    tarikhExpire = LocalDate(2032, 12, 31),
                    status = TahunStatus.FINALIZED,
                    createdAt = sekarang(),
                ),
            ),
            onVendorChange = {},
            onAmaunChange = {},
            onTarikhSelected = {},
            onNotaChange = {},
            onKategoriSelected = { _, _ -> },
            onTambahKategori = {},
            onGambarSelected = { _, _ -> },
            onClearGambar = {},
            onBukaPreview = {},
            isKategoriFixed = false,
            contentPadding = PaddingValues(16.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ResitEntryContentFuturePreview() {
    CufukaifaiTheme {
        ResitEntryContent(
            uiState = TambahResitUiState(
                tarikh = LocalDate(2026, 12, 29),
                tahunAktif = TahunTaksiran(
                    id = "2027",
                    tahun = 2027,
                    tarikhMula = LocalDate(2027, 1, 1),
                    tarikhAkhir = LocalDate(2027, 12, 31),
                    tarikhExpire = LocalDate(2034, 12, 31),
                    status = TahunStatus.DRAFT,
                    createdAt = sekarang(),
                ),
            ),
            onVendorChange = {},
            onAmaunChange = {},
            onTarikhSelected = {},
            onNotaChange = {},
            onKategoriSelected = { _, _ -> },
            onTambahKategori = {},
            onGambarSelected = { _, _ -> },
            onClearGambar = {},
            onBukaPreview = {},
            isKategoriFixed = false,
            contentPadding = PaddingValues(16.dp),
        )
    }
}
