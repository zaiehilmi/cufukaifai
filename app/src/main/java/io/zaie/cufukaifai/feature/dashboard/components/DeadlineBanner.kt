package io.zaie.cufukaifai.feature.dashboard.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.zaie.cufukaifai.ui.components.Banner

@Composable
fun DeadlineBanner(
    tarikhDeadline: String,
    hariSebelumDeadline: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Banner(
        modifier = modifier,
        title = "⏰ Deadline e-BE menghampiri",
        subTitle = if (hariSebelumDeadline > 0)
            "$hariSebelumDeadline hari lagi sebelum $tarikhDeadline"
        else
            "Tarikh akhir: $tarikhDeadline"
    ) { onDismiss() }
}
