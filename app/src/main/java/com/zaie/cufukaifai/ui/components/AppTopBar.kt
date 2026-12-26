package com.zaie.cufukaifai.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R.string.common_kembali
import com.zaie.cufukaifai.ui.icons.FeatherChevronLeft
import com.zaie.cufukaifai.ui.icons.FeatherEdit2
import com.zaie.cufukaifai.ui.icons.FeatherTrash2
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme

private val LocalAppTopBarActionFillFraction = compositionLocalOf { 0f }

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
    transparentOnScroll: Boolean = true,
    alwaysFilledNavIcon: Boolean = false,
) {
    val scrollFraction = scrollBehavior?.state?.overlappedFraction?.coerceIn(0f, 1f) ?: 0f
    val buttonFillFraction = when {
        alwaysFilledNavIcon -> 1f
        transparentOnScroll -> scrollFraction
        else -> 0f
    }
    val titleAlpha = if (transparentOnScroll) 1f - scrollFraction else 1f
    val useFloatingButtons = transparentOnScroll || alwaysFilledNavIcon

    val iconTint = lerp(
        start = MaterialTheme.colorScheme.onSurface,
        stop = MaterialTheme.colorScheme.onSecondaryContainer,
        fraction = buttonFillFraction,
    )

    Column {
        TopAppBar(
            scrollBehavior = scrollBehavior,
            navigationIcon = {
                if (onPressNavIcon != null) {
                    val navModifier = if (useFloatingButtons) {
                        Modifier
                            .padding(start = 4.dp)
                            .minimumInteractiveComponentSize()
                            .size(
                                IconButtonDefaults.smallContainerSize(
                                    widthOption = IconButtonDefaults.IconButtonWidthOption.Narrow,
                                )
                            )
                    } else {
                        Modifier
                    }

                    IconButton(
                        onClick = onPressNavIcon,
                        modifier = navModifier,
                        shapes = IconButtonDefaults.shapes(),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(
                                alpha = buttonFillFraction,
                            ),
                            contentColor = iconTint,
                        ),
                    ) {
                        Icon(
                            imageVector = FeatherChevronLeft,
                            contentDescription = common_kembali(),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            },
            title = {
                Box(
                    modifier = Modifier
                        .alpha(titleAlpha)
                        .padding(start = if (onPressNavIcon == null) 4.dp else 0.dp),
                ) {
                    if (titleComponent != null) titleComponent()
                    else titleText?.let {
                        Text(
                            text = it,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            },
            actions = {
                CompositionLocalProvider(
                    LocalAppTopBarActionFillFraction provides buttonFillFraction,
                ) {
                    actions()
                    if (useFloatingButtons) {
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = if (transparentOnScroll) {
                    Color.Transparent
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
            ),
        )

        AppLinearWavyProgressIndicator(isLoading = isLoading)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppTopBarActionButton(
    onPress: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false,
    isDestructive: Boolean = false,
    widthOption: IconButtonDefaults.IconButtonWidthOption = IconButtonDefaults.IconButtonWidthOption.Uniform,
) {
    val fillFraction = LocalAppTopBarActionFillFraction.current

    val containerColor = when {
        isPrimary -> MaterialTheme.colorScheme.secondaryContainer
        isDestructive -> MaterialTheme.colorScheme.errorContainer.copy(alpha = fillFraction)
        else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = fillFraction)
    }

    val contentColor = when {
        isPrimary -> MaterialTheme.colorScheme.onSecondaryContainer
        isDestructive -> lerp(
            start = MaterialTheme.colorScheme.onSurfaceVariant,
            stop = MaterialTheme.colorScheme.onErrorContainer,
            fraction = fillFraction,
        )
        else -> lerp(
            start = MaterialTheme.colorScheme.onSurfaceVariant,
            stop = MaterialTheme.colorScheme.onSecondaryContainer,
            fraction = fillFraction,
        )
    }

    IconButton(
        onClick = onPress,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(IconButtonDefaults.smallContainerSize(widthOption = widthOption)),
        shapes = IconButtonDefaults.shapes(),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Preview(name = "Standard - Light", showBackground = true)
@Preview(name = "Standard - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppTopBarStandardPreview() {
    CufukaifaiTheme {
        Surface {
            AppTopBar(
                titleText = "Individu Dan Saudara Tanggungan Yang Sangat Panjang",
                onPressNavIcon = {},
                isLoading = false,
                transparentOnScroll = false,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Preview(name = "Transparent Scrolled - Light", showBackground = true)
@Preview(name = "Transparent Scrolled - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppTopBarScrolledPreview() {
    CufukaifaiTheme {
        Surface {
            val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(
                rememberTopAppBarState(initialContentOffset = -200f),
            )
            AppTopBar(
                titleText = null,
                onPressNavIcon = {},
                scrollBehavior = scrollBehavior,
                transparentOnScroll = true,
                actions = {
                    AppTopBarActionButton(
                        onPress = {},
                        icon = FeatherEdit2,
                        contentDescription = "Edit",
                        isPrimary = true,
                    )
                    AppTopBarActionButton(
                        onPress = {},
                        icon = FeatherTrash2,
                        contentDescription = "Padam",
                        isDestructive = true,
                    )
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Preview(name = "Detail At Rest - Light", showBackground = true)
@Preview(name = "Detail At Rest - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppTopBarDetailAtRestPreview() {
    CufukaifaiTheme {
        Surface {
            AppTopBar(
                titleText = null,
                onPressNavIcon = {},
                actions = {
                    AppTopBarActionButton(
                        onPress = {},
                        icon = FeatherEdit2,
                        contentDescription = "Edit",
                        isPrimary = true,
                    )
                    AppTopBarActionButton(
                        onPress = {},
                        icon = FeatherTrash2,
                        contentDescription = "Padam",
                        isDestructive = true,
                    )
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Loading - Light", showBackground = true)
@Composable
private fun AppTopBarLoadingPreview() {
    CufukaifaiTheme {
        Surface {
            AppTopBar(
                titleText = "Butiran Acara",
                onPressNavIcon = {},
                isLoading = true,
                transparentOnScroll = true,
            )
        }
    }
}
