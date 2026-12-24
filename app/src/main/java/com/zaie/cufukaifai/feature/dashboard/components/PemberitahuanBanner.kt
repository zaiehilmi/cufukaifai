package com.zaie.cufukaifai.feature.dashboard.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.zaie.cufukaifai.ui.components.Banner

@Composable
fun PemberitahuanBanner(
    title: String,
    subTitle: String,
    modifier: Modifier = Modifier,
    onPress: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    Banner(
        modifier = modifier,
        title = title,
        subTitle = subTitle,
        onPressBanner = onPress,
        onDismiss = onDismiss
    )
}
