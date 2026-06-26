package io.zaie.cufukaifai.feature.acara.tambah.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.zaie.cufukaifai.ui.components.AppDateRangeCard
import kotlinx.datetime.LocalDate

@Deprecated("mungkin dah tak pakai lagi", ReplaceWith("AppDateRangeCard"))
@Composable
fun PilihTarikhCard(
    modifier: Modifier = Modifier,
    tarikhMula: LocalDate,
    tarikhAkhir: LocalDate,
    onTarikhMulaChange: (LocalDate) -> Unit,
    onTarikhAkhirChange: (LocalDate) -> Unit,
) {
    AppDateRangeCard(
        modifier = modifier,
        tarikhMula = tarikhMula,
        tarikhAkhir = tarikhAkhir,
        onDatesSelected = { mula, akhir ->
            mula?.let { onTarikhMulaChange(it) }
            akhir?.let { onTarikhAkhirChange(it) }
        }
    )
}
