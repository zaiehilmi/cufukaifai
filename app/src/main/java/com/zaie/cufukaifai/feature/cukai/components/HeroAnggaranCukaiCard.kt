package com.zaie.cufukaifai.feature.cukai.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.core.domain.model.AnggaranCukai
import com.zaie.cufukaifai.core.domain.model.StatusBakiCukai
import com.zaie.cufukaifai.core.util.formatRM
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeroAnggaranCukaiCard(
    anggaran: AnggaranCukai,
    modifier: Modifier = Modifier,
) {
    val (containerColor, contentColor, labelStatus) = when (anggaran.statusBaki) {
        StatusBakiCukai.PULANGAN -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            "Anggaran Pulangan (Refund)",
        )

        StatusBakiCukai.BAKI_BAYAR -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            "Anggaran Baki Perlu Dibayar",
        )

        StatusBakiCukai.SEIMBANG -> Triple(
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurface,
            "Anggaran Cukai Seimbang",
        )
    }

    val kadarEfektifText = String.format(Locale.US, "%.2f%%", anggaran.kadarEfektif)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
        ) {
            Text(
                text = labelStatus,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor.copy(alpha = 0.8f),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = anggaran.amaunBakiAtauPulangan.formatRM(),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = contentColor,
            )
            Spacer(modifier = Modifier.height(14.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MetricChip(
                    text = "Tangga ${anggaran.kadarMarginal.toInt()}%",
                    contentColor = contentColor,
                )
                MetricChip(
                    text = "Kadar Efektif $kadarEfektifText",
                    contentColor = contentColor,
                )
            }
        }
    }
}

@Composable
private fun MetricChip(
    text: String,
    contentColor: androidx.compose.ui.graphics.Color,
) {
    Surface(
        shape = CircleShape,
        color = contentColor.copy(alpha = 0.14f),
        contentColor = contentColor,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}
