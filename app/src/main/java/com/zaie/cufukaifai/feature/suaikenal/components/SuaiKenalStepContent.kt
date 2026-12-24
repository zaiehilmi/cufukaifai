package com.zaie.cufukaifai.feature.suaikenal.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SuaiKenalStepContent(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    val contentColor = LocalContentColor.current

    Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        color = contentColor,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = contentColor.copy(alpha = 0.7f),
    )
    Spacer(modifier = Modifier.height(28.dp))
    content()
}