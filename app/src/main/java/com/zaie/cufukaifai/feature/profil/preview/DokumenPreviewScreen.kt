package com.zaie.cufukaifai.feature.profil.preview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
                titleText = title,
                onPressNavIcon = onBack
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest // Gelapkan sikit untuk preview
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            ZoomableImage(
                model = url,
                contentDescription = title,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
