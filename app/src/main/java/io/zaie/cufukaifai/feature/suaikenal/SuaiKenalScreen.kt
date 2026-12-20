package io.zaie.cufukaifai.feature.suaikenal

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.feature.suaikenal.components.SlipGajiSheet
import io.zaie.cufukaifai.feature.suaikenal.components.steps.OkuStep
import io.zaie.cufukaifai.feature.suaikenal.components.steps.StatusPerkahwinanStep
import io.zaie.cufukaifai.feature.suaikenal.components.steps.TanggunganAnakStep
import io.zaie.cufukaifai.ui.icons.FeatherChevronLeft
import org.koin.androidx.compose.koinViewModel

// Warna background untuk setiap step — makin dalam makin gelap
private val stepBackgrounds = mapOf(
    OnboardingStep.MARITAL_STATUS to Color(0xFF00696B),
    OnboardingStep.CHILDREN to Color(0xFF004F51),
    OnboardingStep.OKU to Color(0xFF003738),
    OnboardingStep.SALARY_SLIP to Color(0xFF002021),
)

@Preview
@Composable
private fun Lala() {
    SuaiKenalScreen(
        onOnboardingComplete = {},
        onNavigateToUploadSlip = {}
    )
}


@Composable
fun SuaiKenalScreen(
    onOnboardingComplete: () -> Unit,
    onNavigateToUploadSlip: () -> Unit,
    viewModel: SuaiKenalViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isComplete) {
        if (uiState.isComplete) onOnboardingComplete()
    }

    val backgroundColor by animateColorAsState(
        targetValue = stepBackgrounds[uiState.step] ?: Color(0xFF00696B),
        animationSpec = tween(durationMillis = 400),
        label = "backgroundColorAnim",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(top = 16.dp, bottom = 24.dp),
        ) {
            // Back button + Progress pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (uiState.step != OnboardingStep.MARITAL_STATUS) {
                    IconButton(onClick = viewModel::previousStep) {
                        Icon(
                            imageVector = FeatherChevronLeft,
                            contentDescription = "Kembali",
                            tint = Color.White.copy(alpha = 0.8f),
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    repeat(4) { index ->
                        val isActive = index < uiState.step.index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (isActive) Color.White.copy(alpha = 0.9f)
                                    else Color.White.copy(alpha = 0.3f)
                                ),
                        )
                    }
                }

                Spacer(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Step label
            Text(
                text = "LANGKAH ${uiState.step.index} DARIPADA ${uiState.step.total}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.6f),
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Step content
            when (uiState.step) {
                OnboardingStep.MARITAL_STATUS -> StatusPerkahwinanStep(
                    selected = uiState.profile.maritalStatus,
                    onSelect = viewModel::setMaritalStatus,
                )

                OnboardingStep.CHILDREN -> TanggunganAnakStep(
                    childCount = uiState.profile.childCount,
                    onCountChange = viewModel::setChildCount,
                )

                OnboardingStep.OKU -> OkuStep(
                    isOku = uiState.profile.isOku,
                    onSelect = viewModel::setOku,
                )

                OnboardingStep.SALARY_SLIP -> {
                    // kosong — bottom sheet akan handle
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Next button
            if (uiState.step != OnboardingStep.SALARY_SLIP) {
                Button(
                    onClick = viewModel::nextStep,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = backgroundColor,
                    ),
                    shape = MaterialTheme.shapes.extraLarge,
                ) {
                    Text(
                        text = "Seterusnya",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
            }
        }

        // Bottom sheet
        if (uiState.showSalarySlipSheet) {
            SlipGajiSheet(
                onUploadNow = {
                    viewModel.simpanProfilOnboarding()
                    viewModel.dismissSalarySlipSheet()
                    onNavigateToUploadSlip()
                },
                onSkip = viewModel::skipSalarySlip,
                onDismiss = viewModel::dismissSalarySlipSheet,
            )
        }
    }
}
