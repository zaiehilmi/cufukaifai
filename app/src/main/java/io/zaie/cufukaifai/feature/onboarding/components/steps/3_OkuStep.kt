package io.zaie.cufukaifai.feature.onboarding.components.steps

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.feature.onboarding.components.OnboardingOption
import io.zaie.cufukaifai.feature.onboarding.components.OnboardingStepContent

@Composable
fun OkuStep(
    isOku: Boolean,
    onSelect: (Boolean) -> Unit,
) {
    OnboardingStepContent(
        title = "Adakah kamu seorang OKU?",
        subtitle = "OKU layak mendapat pelepasan tambahan sehingga RM6,000.",
    ) {
        OnboardingOption(
            label = "Bukan OKU",
            isSelected = !isOku,
            onClick = { onSelect(false) },
        )
        Spacer(modifier = Modifier.height(10.dp))
        OnboardingOption(
            label = "Saya OKU",
            isSelected = isOku,
            onClick = { onSelect(true) },
        )
    }
}