package com.zaie.cufukaifai.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Memberikan kesan fade (gradien lutsinar) di bahagian bawah komponen.
 * Berguna untuk Scaffold yang bukan berada dalam Bottom Navigation Bar.
 */
fun Modifier.bottomFade(height: Dp = 16.dp): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val gradientHeight = height.toPx()
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Black, Color.Transparent),
                startY = size.height - gradientHeight,
                endY = size.height
            ),
            blendMode = BlendMode.DstIn
        )
    }
