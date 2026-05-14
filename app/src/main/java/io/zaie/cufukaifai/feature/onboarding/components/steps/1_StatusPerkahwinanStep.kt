package io.zaie.cufukaifai.feature.onboarding.components.steps

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.feature.onboarding.components.OnboardingOption
import io.zaie.cufukaifai.feature.onboarding.components.OnboardingStepContent
import io.zaie.cufukaifai.feature.onboarding.model.MaritalStatus

@Composable
fun StatusPerkahwinanStep(
    selected: MaritalStatus,
    onSelect: (MaritalStatus) -> Unit,
) {
    OnboardingStepContent(
        title = "Apa status perkahwinan kamu?",
        subtitle = "Ini menentukan pelepasan cukai yang layak untuk kamu.",
    ) {
        OnboardingOption(
            label = "Bujang",
            isSelected = selected == MaritalStatus.SINGLE,
            onClick = { onSelect(MaritalStatus.SINGLE) },
        )
        Spacer(modifier = Modifier.height(10.dp))
        OnboardingOption(
            label = "Berkahwin",
            isSelected = selected == MaritalStatus.MARRIED,
            onClick = { onSelect(MaritalStatus.MARRIED) },
        )
    }
}