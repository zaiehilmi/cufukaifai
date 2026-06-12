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
    postitionedAtBottom: Boolean = false,
    component: @Composable (() -> Unit)
) {
    val bottomModifier = if (postitionedAtBottom) modifier
        .padding(bottom = 24.dp)
        .navigationBarsPadding()
    else modifier

    val loadingIndicatorColor =
        if (enabled) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.primary

    Button(
        onClick = onPress,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .then(bottomModifier),
        shapes = ButtonDefaults.shapes(),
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
