package io.zaie.cufukaifai.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.ui.icons.FeatherChevronLeft

@Composable
@Preview(backgroundColor = 0xffffff, showBackground = true)
private fun PreviewComponent() {
    AppTopBar(titleText = "meowy")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    titleText: String? = null,
    onPressNavIcon: (() -> Unit)? = null,
    titleComponent: @Composable (() -> Unit)? = null,
) {
    TopAppBar(
        navigationIcon = {
            if (onPressNavIcon != null) {
                IconButton(
                    onClick = onPressNavIcon,
                    modifier = Modifier.padding(vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = FeatherChevronLeft,
                        contentDescription = "Kembali",
                    )
                }
            }
        },
        title = {
            if (titleComponent != null) titleComponent()
            else titleText?.let {
                Text(
                    text = it,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
        ),
    )
}
