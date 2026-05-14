package io.zaie.cufukaifai.feature.onboarding.components.steps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.feature.onboarding.components.OnboardingOption
import io.zaie.cufukaifai.feature.onboarding.components.OnboardingStepContent

@Composable
fun TanggunganAnakStep(
    childCount: Int,
    onCountChange: (Int) -> Unit,
) {
    OnboardingStepContent(
        title = "Ada tanggungan anak?",
        subtitle = "Setiap anak layak mendapat pelepasan tambahan.",
    ) {
        OnboardingOption(
            label = "Tiada",
            isSelected = childCount == 0,
            onClick = { onCountChange(0) },
        )
        Spacer(modifier = Modifier.height(10.dp))
        OnboardingOption(
            label = "Ada anak",
            isSelected = childCount > 0,
            onClick = { if (childCount == 0) onCountChange(1) },
        )

        if (childCount > 0) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(Color.White.copy(alpha = 0.1f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Bilangan anak",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CounterButton(label = "−") { onCountChange(childCount - 1) }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "$childCount",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    CounterButton(label = "+") { onCountChange(childCount + 1) }
                }
            }
        }
    }
}

@Composable
private fun CounterButton(
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.2f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
        )
    }
}