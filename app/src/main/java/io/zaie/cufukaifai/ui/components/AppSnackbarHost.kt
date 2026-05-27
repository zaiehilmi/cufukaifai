package io.zaie.cufukaifai.ui.components

import androidx.compose.animation.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable

@Composable
fun AppSnackbarHost(
    hostState: SnackbarHostState
) {
    val motionScheme = MaterialTheme.motionScheme
    
    SnackbarHost(hostState) { data ->
        AnimatedContent(
            targetState = data,
            transitionSpec = {
                // Animasi mengembang (Scale + Expand) dari bawah
                (fadeIn(motionScheme.defaultEffectsSpec()) +
                        scaleIn(
                            initialScale = 0.8f,
                            animationSpec = motionScheme.defaultSpatialSpec()
                        ) +
                        expandVertically(
                            expandFrom = androidx.compose.ui.Alignment.Bottom,
                            animationSpec = motionScheme.defaultSpatialSpec()
                        ))
                    .togetherWith(
                        fadeOut(motionScheme.defaultEffectsSpec()) +
                                shrinkVertically(
                                    shrinkTowards = androidx.compose.ui.Alignment.Bottom,
                                    animationSpec = motionScheme.defaultSpatialSpec()
                                )
                    )
            }
        ) { localizedData ->
            Snackbar(
                snackbarData = localizedData,
                shape = MaterialTheme.shapes.medium, // M3 Expressive biasanya lebih bulat
                containerColor = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface
            )
        }
    }
}
