package com.zaie.cufukaifai.feature.pelepasan.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.zaie.cufukaifai.R

@Composable
fun PelepasanPenuhLottie(
    modifier: Modifier = Modifier,
    speed: Float = 1f,
) {
    val isInspectionMode = LocalInspectionMode.current
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.lottie_pelepasan_penuh)
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = !isInspectionMode,
        iterations = 1,
        speed = speed,
    )

    LottieAnimation(
        composition = composition,
        progress = { if (isInspectionMode) 1f else progress },
        contentScale = ContentScale.Fit,
        modifier = modifier,
    )
}
