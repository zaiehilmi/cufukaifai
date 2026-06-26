package io.zaie.cufukaifai.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(backgroundColor = 0xffffff, showBackground = true)
@Composable
private fun PreviewComponent() {
    AppButton(
        onPress = {},
        enabled = false,
        isLoading = true,
    ) {
        Text("meow")
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppButton(
    modifier: Modifier = Modifier,
    onPress: () -> Unit,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    positionedAtBottom: Boolean = false,
    horizontalPadding: androidx.compose.ui.unit.Dp = 20.dp,
    component: @Composable (() -> Unit),
) {
    val bottomModifier = if (positionedAtBottom) modifier
        .padding(bottom = 24.dp)
        .navigationBarsPadding()
    else modifier

    val loadingIndicatorColor =
        if (enabled) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.primary

    Button(
        onClick = onPress,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = horizontalPadding)
            .then(bottomModifier),
        shape = ButtonDefaults.shape,
        colors = ButtonDefaults.buttonColors(
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp
        )
    ) {
        if (isLoading) {
            LoadingIndicator(
                modifier = Modifier
                    .size(28.dp)
                    .padding(end = 8.dp),
                color = loadingIndicatorColor
            )
        }

        component()
    }
}
