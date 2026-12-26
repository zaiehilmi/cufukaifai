package com.zaie.cufukaifai.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.zaie.cufukaifai.core.domain.usecase.imbas.BlokTeksImbas
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

data class GayaTagBlok(
    val warna: Color,
    val onWarna: Color,
    val labelBadge: String? = null,
)

@Composable
fun KawasanImbasInteraktif(
    imejModel: Any,
    contentDescription: String,
    blokTeks: List<BlokTeksImbas>,
    lebarImej: Int,
    tinggiImej: Int,
    blokDipilihId: Int?,
    gayaUntukBlok: (BlokTeksImbas) -> GayaTagBlok?,
    onPressBlok: (BlokTeksImbas) -> Unit,
    onPressKosong: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    val inverseSurface = MaterialTheme.colorScheme.inverseSurface
    val surface = MaterialTheme.colorScheme.surface
    val outline = MaterialTheme.colorScheme.outline

    val labelStyleBase = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)

    var scale by remember(imejModel, blokTeks) { mutableFloatStateOf(1f) }
    var offset by remember(imejModel, blokTeks) { mutableStateOf(Offset.Zero) }

    val latestScale by rememberUpdatedState(scale)
    val latestOffset by rememberUpdatedState(offset)
    val latestBlokTeks by rememberUpdatedState(blokTeks)
    val latestOnPressBlok by rememberUpdatedState(onPressBlok)
    val latestOnPressKosong by rememberUpdatedState(onPressKosong)

    BoxWithConstraints(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .clipToBounds(),
        contentAlignment = Alignment.Center,
    ) {
        val containerW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val containerH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        val imgW = lebarImej.coerceAtLeast(1).toFloat()
        val imgH = tinggiImej.coerceAtLeast(1).toFloat()
        val fitScale = minOf(containerW / imgW, containerH / imgH)
        val fittedW = (imgW * fitScale).coerceAtLeast(1f)
        val fittedH = (imgH * fitScale).coerceAtLeast(1f)

        val fittedWDp = with(density) { fittedW.toDp() }
        val fittedHDp = with(density) { fittedH.toDp() }
        val touchPaddingPx = with(density) { 8.dp.toPx() }
        val strokeBasePx = with(density) { 1.dp.toPx() }
        val strokeSelectedPx = with(density) { 2.dp.toPx() }
        val badgePadH = with(density) { 5.dp.toPx() }
        val badgePadV = with(density) { 2.dp.toPx() }
        val badgeRadius = with(density) { 6.dp.toPx() }
        val boxRadius = with(density) { 4.dp.toPx() }

        fun kemaskiniZoom(newScale: Float, rawOffset: Offset) {
            val clampedScale = newScale.coerceIn(1f, 6f)
            val maxX = ((fittedW * clampedScale - containerW).coerceAtLeast(0f)) / 2f
            val maxY = ((fittedH * clampedScale - containerH).coerceAtLeast(0f)) / 2f
            scale = clampedScale
            offset = if (clampedScale <= 1f) {
                Offset.Zero
            } else {
                Offset(
                    x = rawOffset.x.coerceIn(-maxX, maxX),
                    y = rawOffset.y.coerceIn(-maxY, maxY),
                )
            }
        }

        val gestureModifier = Modifier
            .fillMaxSize()
            .pointerInput(fittedW, fittedH, containerW, containerH) {
                awaitEachGesture {
                    val firstDown = awaitFirstDown(requireUnconsumed = false)
                    val downPos = firstDown.position
                    val touchSlop = viewConfiguration.touchSlop
                    var moved = false
                    var multiTouch = false
                    var pastTouchSlop = false
                    var zoomAcc = 1f
                    var panAcc = Offset.Zero

                    do {
                        val event = awaitPointerEvent()
                        val pressedCount = event.changes.count { it.pressed }
                        if (pressedCount > 1) {
                            multiTouch = true
                            pastTouchSlop = true
                            moved = true
                        }

                        val zoomChange = event.calculateZoom()
                        val panChange = event.calculatePan()
                        val centroid = event.calculateCentroid(useCurrent = false)

                        if (!pastTouchSlop) {
                            zoomAcc *= zoomChange
                            panAcc += panChange
                            val centroidSize = event.calculateCentroidSize(useCurrent = false)
                            if (abs(1f - zoomAcc) * centroidSize > touchSlop || panAcc.getDistance() > touchSlop) {
                                pastTouchSlop = true
                                moved = true
                            }
                        }

                        if (pastTouchSlop && (zoomChange != 1f || panChange != Offset.Zero)) {
                            val oldScale = scale
                            val targetScale = (oldScale * zoomChange).coerceIn(1f, 6f)
                            val scaleFactor = targetScale / oldScale
                            val center = Offset(containerW / 2f, containerH / 2f)
                            val rawOffset = if (centroid == Offset.Unspecified) {
                                offset + panChange
                            } else {
                                val centroidFromCenter = centroid - center
                                (offset - centroidFromCenter) * scaleFactor + centroidFromCenter + panChange
                            }
                            kemaskiniZoom(targetScale, rawOffset)
                            event.changes.forEach {
                                if (it.positionChanged()) it.consume()
                            }
                        }
                    } while (event.changes.any { it.pressed })

                    if (!moved && !multiTouch) {
                        val curScale = latestScale
                        val curOffset = latestOffset
                        val unscaledX = (downPos.x - containerW / 2f - curOffset.x) / curScale + fittedW / 2f
                        val unscaledY = (downPos.y - containerH / 2f - curOffset.y) / curScale + fittedH / 2f
                        val nx = unscaledX / fittedW
                        val ny = unscaledY / fittedH

                        val blokHit = cariBlokPadaTitik(
                            blokTeks = latestBlokTeks,
                            nx = nx,
                            ny = ny,
                            padX = (touchPaddingPx / curScale) / fittedW,
                            padY = (touchPaddingPx / curScale) / fittedH,
                        )
                        if (blokHit != null) {
                            latestOnPressBlok(blokHit)
                        } else {
                            latestOnPressKosong()
                        }
                    }
                }
            }

        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = gestureModifier,
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(fittedWDp, fittedHDp)
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y,
                        ),
                ) {
                    AsyncImage(
                        model = imejModel,
                        contentDescription = contentDescription,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize(),
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val invScale = (1f / scale).coerceAtLeast(0.2f)
                        val radius = CornerRadius(boxRadius * invScale, boxRadius * invScale)
                        val strokeThin = Stroke(width = strokeBasePx * invScale)
                        val strokeThick = Stroke(width = strokeSelectedPx * invScale)

                        for (blok in blokTeks) {
                            val bx = blok.left * size.width
                            val by = blok.top * size.height
                            val bw = ((blok.right - blok.left) * size.width).coerceAtLeast(2f)
                            val bh = ((blok.bottom - blok.top) * size.height).coerceAtLeast(2f)

                            val gaya = gayaUntukBlok(blok)
                            val isDipilih = blok.id == blokDipilihId

                            if (gaya != null) {
                                drawRoundRect(
                                    color = gaya.warna.copy(alpha = 0.28f),
                                    topLeft = Offset(bx, by),
                                    size = Size(bw, bh),
                                    cornerRadius = radius,
                                )
                                drawRoundRect(
                                    color = gaya.warna,
                                    topLeft = Offset(bx, by),
                                    size = Size(bw, bh),
                                    cornerRadius = radius,
                                    style = strokeThick,
                                )

                                val teksBadge = gaya.labelBadge
                                if (!teksBadge.isNullOrBlank()) {
                                    val scaledFontSize = labelStyleBase.fontSize * invScale.coerceAtMost(1f)
                                    val measured = textMeasurer.measure(
                                        text = teksBadge,
                                        style = labelStyleBase.copy(
                                            fontSize = scaledFontSize,
                                            color = gaya.onWarna,
                                        ),
                                    )
                                    val pillW = measured.size.width + badgePadH * 2f * invScale
                                    val pillH = measured.size.height + badgePadV * 2f * invScale
                                    val pillY = (by - pillH - 2f * invScale).coerceAtLeast(0f)
                                    val pillX = bx.coerceAtMost((size.width - pillW).coerceAtLeast(0f))

                                    drawRoundRect(
                                        color = gaya.warna,
                                        topLeft = Offset(pillX, pillY),
                                        size = Size(pillW, pillH),
                                        cornerRadius = CornerRadius(badgeRadius * invScale, badgeRadius * invScale),
                                    )
                                    drawText(
                                        textLayoutResult = measured,
                                        topLeft = Offset(
                                            pillX + badgePadH * invScale,
                                            pillY + badgePadV * invScale,
                                        ),
                                    )
                                }
                            } else if (isDipilih) {
                                drawRoundRect(
                                    color = inverseSurface.copy(alpha = 0.22f),
                                    topLeft = Offset(bx, by),
                                    size = Size(bw, bh),
                                    cornerRadius = radius,
                                )
                                drawRoundRect(
                                    color = inverseSurface,
                                    topLeft = Offset(bx, by),
                                    size = Size(bw, bh),
                                    cornerRadius = radius,
                                    style = strokeThick,
                                )
                            } else {
                                drawRoundRect(
                                    color = surface.copy(alpha = 0.10f),
                                    topLeft = Offset(bx, by),
                                    size = Size(bw, bh),
                                    cornerRadius = radius,
                                )
                                drawRoundRect(
                                    color = outline.copy(alpha = 0.45f),
                                    topLeft = Offset(bx, by),
                                    size = Size(bw, bh),
                                    cornerRadius = radius,
                                    style = strokeThin,
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                tonalElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                ) {
                    IconButton(
                        onClick = {
                            val newScale = (scale - 0.75f).coerceAtLeast(1f)
                            val ratio = newScale / scale
                            kemaskiniZoom(newScale, offset * ratio)
                        },
                        enabled = scale > 1.01f,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Text(
                            text = "−",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Text(
                        text = "${(scale * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(enabled = scale > 1.01f) {
                                kemaskiniZoom(1f, Offset.Zero)
                            }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                    )

                    IconButton(
                        onClick = {
                            val newScale = (scale + 0.75f).coerceAtMost(6f)
                            val ratio = newScale / scale
                            kemaskiniZoom(newScale, offset * ratio)
                        },
                        enabled = scale < 5.99f,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

internal fun cariBlokPadaTitik(
    blokTeks: List<BlokTeksImbas>,
    nx: Float,
    ny: Float,
    padX: Float,
    padY: Float,
): BlokTeksImbas? {
    val tepat = blokTeks.filter {
        nx in it.left..it.right && ny in it.top..it.bottom
    }
    if (tepat.isNotEmpty()) {
        return tepat.minByOrNull { (it.right - it.left) * (it.bottom - it.top) }
    }

    val dekat = blokTeks.filter {
        nx in (it.left - padX)..(it.right + padX) &&
            ny in (it.top - padY)..(it.bottom + padY)
    }
    return dekat.minByOrNull {
        val cx = (it.left + it.right) / 2f
        val cy = (it.top + it.bottom) / 2f
        hypot(nx - cx, ny - cy)
    }
}
