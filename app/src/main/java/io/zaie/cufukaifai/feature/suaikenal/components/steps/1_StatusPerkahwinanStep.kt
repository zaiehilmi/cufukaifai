package io.zaie.cufukaifai.feature.suaikenal.components.steps

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.feature.suaikenal.components.SuaiKenalOption
import io.zaie.cufukaifai.feature.suaikenal.components.SuaiKenalStepContent
import io.zaie.cufukaifai.feature.suaikenal.model.MaritalStatus

@Composable
fun StatusPerkahwinanStep(
    selected: MaritalStatus,
    onSelect: (MaritalStatus) -> Unit,
) {
    SuaiKenalStepContent(
        title = "Apa status perkahwinan anda?",
        subtitle = "Ini menentukan pelepasan cukai yang layak untuk anda.",
    ) {
        SuaiKenalOption(
            label = "Bujang",
            isSelected = selected == MaritalStatus.SINGLE,
            onClick = { onSelect(MaritalStatus.SINGLE) },
        )
        Spacer(modifier = Modifier.height(10.dp))
        SuaiKenalOption(
            label = "Berkahwin",
            isSelected = selected == MaritalStatus.MARRIED,
            onClick = { onSelect(MaritalStatus.MARRIED) },
        )
    }
}
