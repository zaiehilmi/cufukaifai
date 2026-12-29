package com.zaie.cufukaifai.ui.components

import android.content.res.Configuration
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsImageOff
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme

private enum class StatusPratontonImej {
    KOSONG,
    MEMUATKAN,
    BERJAYA,
    TIDAK_DAPAT_DIPAPARKAN,
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PratontonImej(
    modifier: Modifier = Modifier,
    gambar: String? = null,
    keteranganTiadaGambar: String? = null,
    height: Dp = 240.dp,
    onPress: (() -> Unit)? = null,
) {
    val keteranganKosong = keteranganTiadaGambar ?: R.string.imej_tiada()
    if (gambar.isNullOrBlank()) {
        PratontonImejKonten(
            status = StatusPratontonImej.KOSONG,
            keteranganTiadaGambar = keteranganKosong,
            height = height,
            modifier = modifier,
        )
        return
    }

    val context = LocalContext.current
    var cubaanSemula by remember(gambar) { mutableIntStateOf(0) }
    var statusImej by remember(gambar, cubaanSemula) {
        mutableStateOf<AsyncImagePainter.State>(AsyncImagePainter.State.Loading(painter = null))
    }

    val status = when (statusImej) {
        is AsyncImagePainter.State.Success -> StatusPratontonImej.BERJAYA
        is AsyncImagePainter.State.Error -> StatusPratontonImej.TIDAK_DAPAT_DIPAPARKAN
        is AsyncImagePainter.State.Loading,
        is AsyncImagePainter.State.Empty -> StatusPratontonImej.MEMUATKAN
    }

    val imageRequest = remember(context, gambar) {
        ImageRequest.Builder(context)
            .data(gambar)
            .crossfade(true)
            .build()
    }

    PratontonImejKonten(
        status = status,
        keteranganTiadaGambar = keteranganKosong,
        height = height,
        modifier = modifier,
        onPress = onPress,
        onCubaLagi = { cubaanSemula++ },
        kandunganImej = {
            key(gambar, cubaanSemula) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    onState = { statusImej = it },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PratontonImejKonten(
    status: StatusPratontonImej,
    keteranganTiadaGambar: String,
    height: Dp,
    modifier: Modifier = Modifier,
    onPress: (() -> Unit)? = null,
    onCubaLagi: (() -> Unit)? = null,
    kandunganImej: @Composable BoxScope.() -> Unit = {},
) {
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val bolehTekan = onPress != null && status == StatusPratontonImej.BERJAYA

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(MaterialTheme.colorScheme.outlineVariant)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (bolehTekan) Modifier.clickable { onPress() } else Modifier),
            contentAlignment = Alignment.Center
        ) {
            if (status != StatusPratontonImej.KOSONG) {
                kandunganImej()
            }

            if (status == StatusPratontonImej.KOSONG) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        modifier = Modifier.size(30.dp),
                        imageVector = FluentuiSystemIconsImageOff,
                        contentDescription = null,
                        tint = Color.Unspecified
                    )
                    Text(
                        text = keteranganTiadaGambar,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = status == StatusPratontonImej.MEMUATKAN,
                enter = fadeIn(animationSpec = effectsSpec),
                exit = fadeOut(animationSpec = effectsSpec),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LoadingIndicator()
                    Text(
                        text = R.string.imej_memuatkan(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = status == StatusPratontonImej.TIDAK_DAPAT_DIPAPARKAN,
                enter = fadeIn(animationSpec = effectsSpec),
                exit = fadeOut(animationSpec = effectsSpec),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        modifier = Modifier.size(30.dp),
                        imageVector = FluentuiSystemIconsImageOff,
                        contentDescription = null,
                        tint = Color.Unspecified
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

            androidx.compose.animation.AnimatedVisibility(
                visible = status == StatusPratontonImej.BERJAYA,
                enter = fadeIn(animationSpec = effectsSpec),
                exit = fadeOut(animationSpec = effectsSpec),
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(
                                alpha = 0.7f
                            )
                        )
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        R.string.imej_tekan_besarkan(),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Preview(name = "Memuatkan - Light", showBackground = true)
@Preview(name = "Memuatkan - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun PreviewPratontonImejMemuatkan() {
    CufukaifaiTheme {
        Surface {
            PratontonImejKonten(
                status = StatusPratontonImej.MEMUATKAN,
                keteranganTiadaGambar = "Tiada gambar resit",
                height = 240.dp,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "Tidak Dapat Dipaparkan - Light", showBackground = true)
@Preview(name = "Tidak Dapat Dipaparkan - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun PreviewPratontonImejTidakDapatDipaparkan() {
    CufukaifaiTheme {
        Surface {
            PratontonImejKonten(
                status = StatusPratontonImej.TIDAK_DAPAT_DIPAPARKAN,
                keteranganTiadaGambar = "Tiada gambar resit",
                height = 240.dp,
                onCubaLagi = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "Kosong - Light", showBackground = true)
@Composable
private fun PreviewPratontonImejKosong() {
    CufukaifaiTheme {
        Surface {
            PratontonImejKonten(
                status = StatusPratontonImej.KOSONG,
                keteranganTiadaGambar = "Tiada gambar resit",
                height = 240.dp,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "Berjaya - Light", showBackground = true)
@Composable
private fun PreviewPratontonImejBerjaya() {
    CufukaifaiTheme {
        Surface {
            PratontonImejKonten(
                status = StatusPratontonImej.BERJAYA,
                keteranganTiadaGambar = "Tiada gambar resit",
                height = 240.dp,
                onPress = {},
                modifier = Modifier.padding(16.dp),
                kandunganImej = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    )
                },
            )
        }
    }
}
