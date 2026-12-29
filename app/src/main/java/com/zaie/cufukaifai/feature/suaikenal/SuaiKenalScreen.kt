package com.zaie.cufukaifai.feature.suaikenal

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.feature.suaikenal.components.SlipGajiSheet
import com.zaie.cufukaifai.feature.suaikenal.components.steps.OkuStep
import com.zaie.cufukaifai.feature.suaikenal.components.steps.StatusPerkahwinanStep
import com.zaie.cufukaifai.feature.suaikenal.components.steps.TanggunganAnakStep
import com.zaie.cufukaifai.ui.icons.FeatherChevronLeft
import com.zaie.cufukaifai.ui.invoke
import org.koin.androidx.compose.koinViewModel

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
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme

    LaunchedEffect(uiState.isComplete) {
        if (uiState.isComplete) onOnboardingComplete()
    }

    val [targetBg, targetContent] = when (uiState.step) {
        OnboardingStep.MARITAL_STATUS -> colorScheme.primary to colorScheme.onPrimary
        OnboardingStep.CHILDREN -> colorScheme.secondary to colorScheme.onSecondary
        OnboardingStep.OKU -> colorScheme.tertiary to colorScheme.onTertiary
        OnboardingStep.SALARY_SLIP -> colorScheme.primaryContainer to colorScheme.onPrimaryContainer
    }

    val backgroundColor by animateColorAsState(
        targetValue = targetBg,
        animationSpec = motionScheme.slowEffectsSpec(),
        label = "backgroundColorAnim",
    )
    val contentColor by animateColorAsState(
        targetValue = targetContent,
        animationSpec = motionScheme.slowEffectsSpec(),
        label = "contentColorAnim",
    )

    CompositionLocalProvider(LocalContentColor provides contentColor) {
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
                        IconButton(
                            onClick = viewModel::previousStep,
                            shapes = IconButtonDefaults.shapes(),
                        ) {
                            Icon(
                                imageVector = FeatherChevronLeft,
                                contentDescription = R.string.common_kembali(),
                                tint = contentColor.copy(alpha = 0.85f),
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
                                    .clip(CircleShape)
                                    .background(
                                        if (isActive) contentColor.copy(alpha = 0.9f)
                                        else contentColor.copy(alpha = 0.3f)
                                    ),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.size(48.dp))
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Step label
                Text(
                    text = R.string.suaikenal_langkah(uiState.step.index, uiState.step.total),
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.7f),
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Step content
                when (uiState.step) {
                    OnboardingStep.MARITAL_STATUS -> StatusPerkahwinanStep(
                        selected = uiState.profile.statusPerkahwinan,
                        onSelect = viewModel::setMaritalStatus,
                    )

                    OnboardingStep.CHILDREN -> TanggunganAnakStep(
                        childCount = uiState.profile.bilanganAnak,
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
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = contentColor,
                            contentColor = backgroundColor,
                        ),
                    ) {
                        Text(
                            text = R.string.suaikenal_btn_seterusnya(),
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
}
