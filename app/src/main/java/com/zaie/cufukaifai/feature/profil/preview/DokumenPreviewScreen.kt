package com.zaie.cufukaifai.feature.profil.preview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.components.ZoomableImage
import com.zaie.cufukaifai.ui.theme.bottomFade

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DokumenPreviewScreen(
    url: String,
    title: String,
    onBack: () -> Unit
) {
    Scaffold(
        modifier = Modifier.bottomFade(),
        topBar = {
            AppTopBar(
                onPressNavIcon = onBack,
                transparentOnScroll = true,
                alwaysFilledNavIcon = true,
                titleComponent = {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest // Gelapkan sikit untuk preview
    ) { _ ->
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            ZoomableImage(
                model = url,
                contentDescription = title,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
