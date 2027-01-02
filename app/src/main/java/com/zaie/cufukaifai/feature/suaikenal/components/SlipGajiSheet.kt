package com.zaie.cufukaifai.feature.suaikenal.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.model.enum.ModTema
import com.zaie.cufukaifai.core.model.enum.SumberWarnaTema
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlipGajiSheet(
    onUploadNow: () -> Unit,
    onSkip: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        SlipGajiSheetContent(
            onUploadNow = onUploadNow,
            onSkip = onSkip,
        )
    }
}

@Composable
internal fun SlipGajiSheetContent(
    onUploadNow: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isInspectionMode = LocalInspectionMode.current
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.lottie_suaikenal_slip)
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = !isInspectionMode,
        iterations = LottieConstants.IterateForever,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LottieAnimation(
            composition = composition,
            progress = { if (isInspectionMode) 0f else progress },
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(144.dp),
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = R.string.suaikenal_slip_tajuk(),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = R.string.suaikenal_slip_desc(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onUploadNow,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(R.string.suaikenal_slip_btn_sekarang())
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = onSkip,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(R.string.suaikenal_slip_btn_langkau())
        }
    }
}

@Preview(name = "Slip Gaji Sheet - Light", showBackground = true)
@Preview(name = "Slip Gaji Sheet - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SlipGajiSheetPreview() {
    CufukaifaiTheme(
        modTema = ModTema.IKUT_SISTEM,
        sumberWarna = SumberWarnaTema.JENAMA,
    ) {
        Surface {
            SlipGajiSheetContent(
                onUploadNow = {},
                onSkip = {},
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}
