package com.zaie.cufukaifai.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.ui.icons.FeatherX

@Preview
@Composable
private fun PreviewComponent() {
    Banner(
        title = "meoww",
        subTitle = "meow have a lot to do"
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Banner(
    modifier: Modifier = Modifier,
    title: String? = null,
    subTitle: String? = null,
    onPressBanner: () -> Unit = {},
    onDismiss: () -> Unit = {},
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        ),
        onClick = onPressBanner,
        shape = MaterialTheme.shapes.large,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (title != null)
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )

                Spacer(modifier = Modifier.height(2.dp))

                if (subTitle != null)
                    Text(
                        text = subTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                    )
            }

            IconButton(
                onClick = onDismiss,
                shapes = IconButtonDefaults.shapes(),
            ) {
                Icon(
                    imageVector = FeatherX,
                    contentDescription = "Tutup",
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
