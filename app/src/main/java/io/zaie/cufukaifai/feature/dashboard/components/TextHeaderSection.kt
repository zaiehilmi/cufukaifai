package io.zaie.cufukaifai.feature.dashboard.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun TextHeaderSection(modifier: Modifier = Modifier, title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        letterSpacing = MaterialTheme.typography.labelSmall.letterSpacing,
        modifier = modifier
    )
}
