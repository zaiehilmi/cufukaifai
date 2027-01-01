package com.zaie.cufukaifai.ui.components

import android.content.res.Configuration
import androidx.annotation.RawRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme

@Composable
fun AppEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    @RawRes animationRes: Int = R.raw.lottie_empty_folder,
    animationSize: Dp = 156.dp,
    playOnceOnVisible: Boolean = true,
) {
    val isInspectionMode = LocalInspectionMode.current
    val view = LocalView.current
    var hasEnteredViewport by rememberSaveable { mutableStateOf(false) }

    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(animationRes)
    )
    val shouldPlay = !isInspectionMode && (!playOnceOnVisible || hasEnteredViewport)
    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = shouldPlay,
        iterations = 1,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coordinates ->
                if (hasEnteredViewport || !coordinates.isAttached) return@onGloballyPositioned
                val bounds = coordinates.boundsInWindow()
                val viewportHeight = view.height.toFloat()
                if (
                    viewportHeight > 0f &&
                    bounds.height > 0f &&
                    bounds.bottom > 0f &&
                    bounds.top < viewportHeight * 0.92f
                ) {
                    hasEnteredViewport = true
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        LottieAnimation(
            composition = composition,
            progress = { if (isInspectionMode) 1f else progress },
            modifier = Modifier.size(animationSize),
            contentScale = ContentScale.Fit,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        )

        if (!description.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 40.dp),
            )
        }
    }
}

@Preview(name = "Dengan Penerangan - Light", showBackground = true)
@Preview(name = "Dengan Penerangan - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppEmptyStateWithDescriptionPreview() {
    CufukaifaiTheme {
        Surface {
            AppEmptyState(
                title = R.string.pelepasan_butiran_tiada_resit(),
                description = R.string.pelepasan_butiran_tiada_resit_hint(),
                modifier = Modifier.padding(vertical = 24.dp),
            )
        }
    }
}

@Preview(name = "Tajuk Sahaja - Light", showBackground = true)
@Preview(name = "Tajuk Sahaja - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppEmptyStateTitleOnlyPreview() {
    CufukaifaiTheme {
        Surface {
            AppEmptyState(
                title = R.string.resit_senarai_kosong(),
                modifier = Modifier.padding(vertical = 24.dp),
            )
        }
    }
}
