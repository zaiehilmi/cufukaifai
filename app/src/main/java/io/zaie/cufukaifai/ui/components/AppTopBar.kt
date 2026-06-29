package io.zaie.cufukaifai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import io.zaie.cufukaifai.R.string.common_kembali
import io.zaie.cufukaifai.ui.icons.FeatherChevronLeft
import io.zaie.cufukaifai.ui.invoke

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
@OptIn(ExperimentalMaterial3Api::class)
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

    // Transition warna ikon untuk rupa Expressive
    val iconTint = lerp(
        start = MaterialTheme.colorScheme.onSurface,
        stop = MaterialTheme.colorScheme.onSecondaryContainer,
        fraction = scrollFraction
    )

    // Kedudukan horizontal icon navigation
    // 8.dp (rapat ke kiri) -> 16.dp (kedudukan standard bila ada box)
    val navIconPaddingStart = lerp(8.dp, 16.dp, scrollFraction)

    Column {
        TopAppBar(
            scrollBehavior = scrollBehavior,
            navigationIcon = {
                if (onPressNavIcon != null) {
                    Box(
                        modifier = Modifier
                            .padding(start = navIconPaddingStart)
                            .background(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = scrollFraction),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onPressNavIcon)
                            .size(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = FeatherChevronLeft,
                            contentDescription = common_kembali(),
                            tint = iconTint,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            },
            title = {
                Box(
                    modifier = Modifier
                        .alpha(1f - scrollFraction)
                        // Jika tiada icon, tambah 4dp supaya selaras dengan gutter 20dp (16dp internal + 4dp)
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
                scrolledContainerColor = Color.Transparent,
            ),
        )

        AppLinearWavyProgressIndicator(isLoading = isLoading)
    }
}
