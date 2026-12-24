package com.zaie.cufukaifai.feature.suaikenal.components.steps

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.feature.suaikenal.components.SuaiKenalOption
import com.zaie.cufukaifai.feature.suaikenal.components.SuaiKenalStepContent

@Composable
fun StatusPerkahwinanStep(
    selected: StatusPerkahwinan,
    onSelect: (StatusPerkahwinan) -> Unit,
) {
    SuaiKenalStepContent(
        title = "Apa status perkahwinan anda?",
        subtitle = "Ini menentukan pelepasan cukai yang layak untuk anda.",
    ) {
        SuaiKenalOption(
            label = "Bujang",
            isSelected = selected == StatusPerkahwinan.BUJANG,
            onClick = { onSelect(StatusPerkahwinan.BUJANG) },
        )
        Spacer(modifier = Modifier.height(10.dp))
        SuaiKenalOption(
            label = "Berkahwin",
            isSelected = selected == StatusPerkahwinan.BERKAHWIN,
            onClick = { onSelect(StatusPerkahwinan.BERKAHWIN) },
        )
    }
}
