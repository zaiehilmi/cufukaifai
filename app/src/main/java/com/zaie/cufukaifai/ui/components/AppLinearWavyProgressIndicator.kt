package com.zaie.cufukaifai.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(showSystemUi = true)
@Composable
private fun PreviewComponent() {
    AppLinearWavyProgressIndicator(isLoading = true)
}

/**
 * Komponen progress indicator global dengan animasi transisi.
 * Menggunakan expand/shrink vertically supaya tidak meninggalkan jarak kosong
 * apabila tidak loading, tetapi mengekalkan ketinggian 10.dp untuk kesan 'wavy'.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppLinearWavyProgressIndicator(
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = Color.Transparent,
) {
    val motionScheme = MaterialTheme.motionScheme

    AnimatedVisibility(
        visible = isLoading,
        enter = expandVertically(animationSpec = motionScheme.defaultSpatialSpec()) +
            fadeIn(animationSpec = motionScheme.defaultEffectsSpec()),
        exit = shrinkVertically(animationSpec = motionScheme.defaultSpatialSpec()) +
            fadeOut(animationSpec = motionScheme.defaultEffectsSpec()),
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(10.dp), // Ketinggian optimum untuk nampak wavy
            contentAlignment = Alignment.Center
        ) {
            LinearWavyProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = color,
                trackColor = trackColor
            )
        }
    }
}
