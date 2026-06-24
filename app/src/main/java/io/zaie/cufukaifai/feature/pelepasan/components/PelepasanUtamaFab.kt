package io.zaie.cufukaifai.feature.pelepasan.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import io.zaie.cufukaifai.ui.icons.FeatherPlus
import io.zaie.cufukaifai.ui.icons.FeatherX

data class FabItem(
    val icon: ImageVector,
    val text: String,
    val onPress: () -> Unit = {}
)

@Preview(showSystemUi = true, showBackground = true)
@Composable
private fun PreviewComponent() {
    PelepasanUtamaFab(listState = rememberLazyListState())
}

@Deprecated("memang tak pakai untuk skrin pelepasan")
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PelepasanUtamaFab(
    modifier: Modifier = Modifier,
    items: List<FabItem> = emptyList(),
    listState: LazyListState
) {
    val isFabExtended by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 || !listState.canScrollForward } }
    var isMenuExpanded by rememberSaveable { mutableStateOf(false) }

    FloatingActionButtonMenu(
        expanded = isMenuExpanded,
        button = {
            ToggleFloatingActionButton(
                checked = isMenuExpanded,
                onCheckedChange = { isMenuExpanded = !isMenuExpanded },
                modifier = modifier
                    .animateFloatingActionButton(
                        visible = isFabExtended || isMenuExpanded,
                        alignment = Alignment.BottomEnd,
                    ),
                containerColor = ToggleFloatingActionButtonDefaults.containerColor(
                    initialColor = MaterialTheme.colorScheme.tertiaryContainer,
                    finalColor = MaterialTheme.colorScheme.tertiary
                ),
                content = {
                    val color = ToggleFloatingActionButtonDefaults.iconColor(
                        initialColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        finalColor = MaterialTheme.colorScheme.onTertiary
                    )
                    Icon(
                        imageVector = if (checkedProgress < 0.5f) FeatherPlus else FeatherX,
                        contentDescription = if (isMenuExpanded) "Tutup" else "Lagi",
                        modifier = Modifier
                            .graphicsLayer {
                                rotationZ = checkedProgress * 90f
                            }
                            .animateIcon({ checkedProgress }, color = color)
                    )
                }
            )
        },
    ) {
        items.forEach { item ->
            val tintColor = MaterialTheme.colorScheme.onTertiaryContainer

            FloatingActionButtonMenuItem(
                modifier = Modifier,
                onClick = {
                    isMenuExpanded = false
                    item.onPress()
                },
                icon = {
                    Icon(
                        item.icon,
                        contentDescription = null,
                        tint = tintColor
                    )
                },
                text = {
                    Text(
                        item.text,
                        color = tintColor
                    )
                },
                containerColor = MaterialTheme.colorScheme.tertiaryContainer
            )
        }
    }
}
