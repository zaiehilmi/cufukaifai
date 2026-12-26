package com.zaie.cufukaifai.ui.theme

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged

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

@Composable
fun Modifier.imeViewportPadding(): Modifier {
    val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    return padding(bottom = imeBottom)
}

@Composable
fun Modifier.autoScrollOnImeFocus(extraBottom: Dp = 16.dp): Modifier {
    val density = LocalDensity.current
    val imeInsets = WindowInsets.ime
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    var hasFocus by remember { mutableStateOf(false) }
    var fieldSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(hasFocus) {
        if (!hasFocus) return@LaunchedEffect
        val extraBottomPx = with(density) { extraBottom.toPx() }
        snapshotFlow { imeInsets.getBottom(density) to fieldSize.height }
            .distinctUntilChanged()
            .collectLatest { [imeBottom, height] ->
                if (imeBottom > 0 && height > 0) {
                    withFrameNanos { }
                    bringIntoViewRequester.bringIntoView(
                        Rect(
                            left = 0f,
                            top = 0f,
                            right = fieldSize.width.toFloat(),
                            bottom = height.toFloat() + extraBottomPx,
                        )
                    )
                }
            }
    }

    return this
        .onFocusChanged { hasFocus = it.hasFocus }
        .onSizeChanged { fieldSize = it }
        .bringIntoViewRequester(bringIntoViewRequester)
}
