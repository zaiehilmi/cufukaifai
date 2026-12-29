package com.zaie.cufukaifai.ui.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsImageOff
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ZoomableImage(
    model: Any?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val modelKosong = model == null || (model is String && model.isBlank())
    var cubaanSemula by remember(model) { mutableIntStateOf(0) }
    var statusImej by remember(model, cubaanSemula) {
        mutableStateOf<AsyncImagePainter.State>(
            if (modelKosong) AsyncImagePainter.State.Empty
            else AsyncImagePainter.State.Loading(painter = null)
        )
    }

    val imageRequest = remember(context, model) {
        if (model is ImageRequest) model
        else ImageRequest.Builder(context)
            .data(model)
            .crossfade(true)
            .build()
    }

    val sedangMemuatkan = !modelKosong && (
        statusImej is AsyncImagePainter.State.Loading ||
            statusImej is AsyncImagePainter.State.Empty
        )
    val tidakDapatDipaparkan = modelKosong || statusImej is AsyncImagePainter.State.Error
    val berjayaDimuatkan = !modelKosong && statusImej is AsyncImagePainter.State.Success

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

        if (!modelKosong) {
            key(model, cubaanSemula) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    onState = { statusImej = it },
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (berjayaDimuatkan) {
                                Modifier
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
                                                    if (targetScale <= 1f) 0f else offset.value.x.coerceIn(
                                                        -maxX,
                                                        maxX
                                                    )
                                                val targetY =
                                                    if (targetScale <= 1f) 0f else offset.value.y.coerceIn(
                                                        -maxY,
                                                        maxY
                                                    )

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
                                                    offset.animateTo(
                                                        Offset(targetX, targetY),
                                                        bouncyOffsetSpec
                                                    )
                                                }
                                            }
                                        }
                                    }
                            } else {
                                Modifier
                            }
                        )
                        .graphicsLayer(
                            scaleX = scale.value,
                            scaleY = scale.value,
                            translationX = offset.value.x,
                            translationY = offset.value.y
                        )
                )
            }
        }

        ZoomableImageStatusOverlay(
            sedangMemuatkan = sedangMemuatkan,
            tidakDapatDipaparkan = tidakDapatDipaparkan,
            onCubaLagi = if (!modelKosong) ({ cubaanSemula++ }) else null,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ZoomableImageStatusOverlay(
    sedangMemuatkan: Boolean,
    tidakDapatDipaparkan: Boolean,
    onCubaLagi: (() -> Unit)? = null,
) {
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    AnimatedVisibility(
        visible = sedangMemuatkan,
        enter = fadeIn(animationSpec = effectsSpec),
        exit = fadeOut(animationSpec = effectsSpec),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LoadingIndicator()
            Text(
                text = R.string.imej_memuatkan(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    AnimatedVisibility(
        visible = tidakDapatDipaparkan,
        enter = fadeIn(animationSpec = effectsSpec),
        exit = fadeOut(animationSpec = effectsSpec),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                modifier = Modifier.size(36.dp),
                imageVector = FluentuiSystemIconsImageOff,
                contentDescription = null,
                tint = Color.Unspecified,
            )
            Text(
                text = R.string.imej_gagal(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (onCubaLagi != null) {
                TextButton(
                    onClick = onCubaLagi,
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(R.string.common_cuba_lagi())
                }
            }
        }
    }
}

@Preview(name = "Memuatkan - Light", showBackground = true)
@Preview(name = "Memuatkan - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun PreviewZoomableImageMemuatkan() {
    CufukaifaiTheme {
        Surface(
            modifier = Modifier.size(width = 360.dp, height = 320.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Box(contentAlignment = Alignment.Center) {
                ZoomableImageStatusOverlay(
                    sedangMemuatkan = true,
                    tidakDapatDipaparkan = false,
                )
            }
        }
    }
}

@Preview(name = "Tidak Dapat Dipaparkan - Light", showBackground = true)
@Preview(name = "Tidak Dapat Dipaparkan - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun PreviewZoomableImageTidakDapatDipaparkan() {
    CufukaifaiTheme {
        Surface(
            modifier = Modifier.size(width = 360.dp, height = 320.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Box(contentAlignment = Alignment.Center) {
                ZoomableImageStatusOverlay(
                    sedangMemuatkan = false,
                    tidakDapatDipaparkan = true,
                    onCubaLagi = {},
                )
            }
        }
    }
}
