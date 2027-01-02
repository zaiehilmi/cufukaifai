package com.zaie.cufukaifai.feature.suaikenal

import android.content.res.Configuration
import androidx.annotation.RawRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.core.model.enum.ModTema
import com.zaie.cufukaifai.core.model.enum.SumberWarnaTema
import com.zaie.cufukaifai.feature.suaikenal.components.SlipGajiSheet
import com.zaie.cufukaifai.feature.suaikenal.components.steps.OkuStep
import com.zaie.cufukaifai.feature.suaikenal.components.steps.StatusPerkahwinanStep
import com.zaie.cufukaifai.feature.suaikenal.components.steps.TanggunganAnakStep
import com.zaie.cufukaifai.ui.icons.FeatherChevronLeft
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import org.koin.androidx.compose.koinViewModel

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

    SuaiKenalContent(
        uiState = uiState,
        onPressBack = viewModel::previousStep,
        onSelectMaritalStatus = viewModel::setMaritalStatus,
        onChildCountChange = viewModel::setChildCount,
        onSelectOku = viewModel::setOku,
        onPressNext = viewModel::nextStep,
        onUploadSlip = {
            viewModel.simpanProfilOnboarding()
            viewModel.dismissSalarySlipSheet()
            onNavigateToUploadSlip()
        },
        onSkipSlip = viewModel::skipSalarySlip,
        onDismissSlipSheet = viewModel::dismissSalarySlipSheet,
    )
}

@Composable
internal fun SuaiKenalContent(
    uiState: OnboardingUiState,
    onPressBack: () -> Unit,
    onSelectMaritalStatus: (StatusPerkahwinan) -> Unit,
    onChildCountChange: (Int) -> Unit,
    onSelectOku: (Boolean) -> Unit,
    onPressNext: () -> Unit,
    onUploadSlip: () -> Unit,
    onSkipSlip: () -> Unit,
    onDismissSlipSheet: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme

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

    @RawRes val stepLottieRes = when (uiState.step) {
        OnboardingStep.MARITAL_STATUS -> R.raw.lottie_suaikenal_kahwin
        OnboardingStep.CHILDREN -> R.raw.lottie_suaikenal_anak
        OnboardingStep.OKU -> R.raw.lottie_suaikenal_oku
        OnboardingStep.SALARY_SLIP -> null
    }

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
                            onClick = onPressBack,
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
                        onSelect = onSelectMaritalStatus,
                    )

                    OnboardingStep.CHILDREN -> TanggunganAnakStep(
                        childCount = uiState.profile.bilanganAnak,
                        onCountChange = onChildCountChange,
                    )

                    OnboardingStep.OKU -> OkuStep(
                        isOku = uiState.profile.isOku,
                        onSelect = onSelectOku,
                    )

                    OnboardingStep.SALARY_SLIP -> {
                        // kosong — bottom sheet akan handle
                    }
                }

                // Clay-3D step illustration
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = stepLottieRes,
                        transitionSpec = {
                            (fadeIn(motionScheme.defaultEffectsSpec()) +
                                scaleIn(initialScale = 0.9f, animationSpec = motionScheme.defaultSpatialSpec()))
                                .togetherWith(fadeOut(motionScheme.fastEffectsSpec()))
                        },
                        label = "stepLottieAnim",
                    ) { animRes ->
                        if (animRes != null) {
                            StepLottieHero(animationRes = animRes)
                        }
                    }
                }

                // Next button
                if (uiState.step != OnboardingStep.SALARY_SLIP) {
                    Button(
                        onClick = onPressNext,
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
                    onUploadNow = onUploadSlip,
                    onSkip = onSkipSlip,
                    onDismiss = onDismissSlipSheet,
                )
            }
        }
    }
}

@Composable
private fun StepLottieHero(
    @RawRes animationRes: Int,
    modifier: Modifier = Modifier,
) {
    val isInspectionMode = LocalInspectionMode.current
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(animationRes)
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = !isInspectionMode,
        iterations = LottieConstants.IterateForever,
    )

    LottieAnimation(
        composition = composition,
        progress = { if (isInspectionMode) 0f else progress },
        contentScale = ContentScale.Fit,
        modifier = modifier
            .sizeIn(maxWidth = 176.dp, maxHeight = 176.dp)
            .fillMaxSize(),
    )
}

@Preview(name = "Langkah 1 Kahwin - Light", showBackground = true, heightDp = 760)
@Preview(name = "Langkah 1 Kahwin - Dark", showBackground = true, heightDp = 760, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SuaiKenalKahwinPreview() {
    CufukaifaiTheme(
        modTema = ModTema.IKUT_SISTEM,
        sumberWarna = SumberWarnaTema.JENAMA,
    ) {
        SuaiKenalContent(
            uiState = OnboardingUiState(step = OnboardingStep.MARITAL_STATUS),
            onPressBack = {},
            onSelectMaritalStatus = {},
            onChildCountChange = {},
            onSelectOku = {},
            onPressNext = {},
            onUploadSlip = {},
            onSkipSlip = {},
            onDismissSlipSheet = {},
        )
    }
}

@Preview(name = "Langkah 2 Anak - Light", showBackground = true, heightDp = 760)
@Composable
private fun SuaiKenalAnakPreview() {
    CufukaifaiTheme(
        modTema = ModTema.CERAH,
        sumberWarna = SumberWarnaTema.JENAMA,
    ) {
        SuaiKenalContent(
            uiState = OnboardingUiState(
                step = OnboardingStep.CHILDREN,
                profile = ProfilPengguna(bilanganAnak = 2),
            ),
            onPressBack = {},
            onSelectMaritalStatus = {},
            onChildCountChange = {},
            onSelectOku = {},
            onPressNext = {},
            onUploadSlip = {},
            onSkipSlip = {},
            onDismissSlipSheet = {},
        )
    }
}

@Preview(name = "Langkah 3 OKU - Light", showBackground = true, heightDp = 760)
@Composable
private fun SuaiKenalOkuPreview() {
    CufukaifaiTheme(
        modTema = ModTema.CERAH,
        sumberWarna = SumberWarnaTema.JENAMA,
    ) {
        SuaiKenalContent(
            uiState = OnboardingUiState(step = OnboardingStep.OKU),
            onPressBack = {},
            onSelectMaritalStatus = {},
            onChildCountChange = {},
            onSelectOku = {},
            onPressNext = {},
            onUploadSlip = {},
            onSkipSlip = {},
            onDismissSlipSheet = {},
        )
    }
}
