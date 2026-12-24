package com.zaie.cufukaifai.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch

@Composable
fun ZoomableImage(
    model: Any?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val scope = rememberCoroutineScope()

    val scale = remember { Animatable(1f) }
    val offset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        // Ambil saiz semasa dari constraints untuk pengiraan boundary
        val maxWidth = constraints.maxWidth.toFloat()
        val maxHeight = constraints.maxHeight.toFloat()

        val state = rememberTransformableState { _, zoomChange, panChange, _ ->
            scope.launch {
                val newScale = (scale.value * zoomChange).coerceIn(0.7f, 6f)
                scale.snapTo(newScale)

                val newOffset = offset.value + panChange
                offset.snapTo(newOffset)
            }
        }

        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .transformable(state = state)
                .pointerInput(Unit) {
                    // Mengesan bila pengguna melepaskan jari (gesture tamat)
                    awaitEachGesture {
                        awaitFirstDown()
                        do {
                            val event = awaitPointerEvent()
                        } while (event.changes.any { it.pressed })

                        // Apabila jari diangkat, kita buat "snap back" dengan kesan bouncy
                        scope.launch {
                            val targetScale = scale.value.coerceIn(1f, 5f)

                            // Kira semula had boundary berdasarkan scale sasaran (1x - 5x)
                            val extraWidth = (targetScale - 1) * maxWidth
                            val extraHeight = (targetScale - 1) * maxHeight
                            val maxX = extraWidth / 2
                            val maxY = extraHeight / 2

                            // Jika scale kembali ke 1, offset mesti kembali ke 0 (tengah)
                            val targetX =
                                if (targetScale <= 1f) 0f else offset.value.x.coerceIn(-maxX, maxX)
                            val targetY =
                                if (targetScale <= 1f) 0f else offset.value.y.coerceIn(-maxY, maxY)

                            // Konfigurasi spring: MediumBouncy + StiffnessLow memberikan rasa fluid & natural
                            val bouncySpec = spring<Float>(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                            val bouncyOffsetSpec = spring<Offset>(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )

                            // Jalankan animasi kembali ke posisi/saiz yang betul secara serentak
                            launch {
                                scale.animateTo(targetScale, bouncySpec)
                            }
                            launch {
                                offset.animateTo(Offset(targetX, targetY), bouncyOffsetSpec)
                            }
                        }
                    }
                }
                .graphicsLayer(
                    scaleX = scale.value,
                    scaleY = scale.value,
                    translationX = offset.value.x,
                    translationY = offset.value.y
                )
        )
    }
}
