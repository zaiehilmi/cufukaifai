package com.zaie.cufukaifai.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R.string.common_kembali
import com.zaie.cufukaifai.ui.icons.FeatherChevronLeft
import com.zaie.cufukaifai.ui.invoke

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview(backgroundColor = 0xffffff, showBackground = true)
private fun PreviewComponent() {
    AppTopBar(
        titleText = "meowy",
        onPressNavIcon = {}, isLoading = false
    )
}

/**
 * Pastikan gutter (horizontal padding) dengan nilai `16.dp`
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppTopBar(
    titleText: String? = null,
    onPressNavIcon: (() -> Unit)? = null,
    titleComponent: @Composable (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
    isLoading: Boolean = false,
) {
    val scrollFraction = scrollBehavior?.state?.overlappedFraction?.coerceIn(0f, 1f) ?: 0f

    val iconTint = lerp(
        start = MaterialTheme.colorScheme.onSurface,
        stop = MaterialTheme.colorScheme.onSecondaryContainer,
        fraction = scrollFraction
    )

    Column {
        TopAppBar(
            scrollBehavior = scrollBehavior,
            navigationIcon = {
                if (onPressNavIcon != null) {
                    IconButton(
                        onClick = onPressNavIcon,
                        shapes = IconButtonDefaults.shapes(),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = scrollFraction),
                            contentColor = iconTint,
                        ),
                    ) {
                        Icon(
                            imageVector = FeatherChevronLeft,
                            contentDescription = common_kembali(),
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            },
            title = {
                Box(
                    modifier = Modifier
                        .alpha(1f - scrollFraction)
                        .padding(start = if (onPressNavIcon == null) 4.dp else 0.dp)
                ) {
                    if (titleComponent != null) titleComponent()
                    else titleText?.let {
                        Text(
                            text = it,
                        )
                    }
                }
            },
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
        )

        AppLinearWavyProgressIndicator(isLoading = isLoading)
    }
}
