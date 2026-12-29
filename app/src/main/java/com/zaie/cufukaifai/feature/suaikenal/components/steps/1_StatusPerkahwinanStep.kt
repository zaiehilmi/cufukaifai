package com.zaie.cufukaifai.feature.suaikenal.components.steps

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.feature.suaikenal.components.SuaiKenalOption
import com.zaie.cufukaifai.feature.suaikenal.components.SuaiKenalStepContent
import com.zaie.cufukaifai.ui.invoke

@Composable
fun StatusPerkahwinanStep(
    selected: StatusPerkahwinan,
    onSelect: (StatusPerkahwinan) -> Unit,
) {
    SuaiKenalStepContent(
        title = R.string.suaikenal_kahwin_tajuk(),
        subtitle = R.string.suaikenal_kahwin_subtajuk(),
    ) {
        SuaiKenalOption(
            label = R.string.suaikenal_kahwin_bujang(),
            isSelected = selected == StatusPerkahwinan.BUJANG,
            onClick = { onSelect(StatusPerkahwinan.BUJANG) },
        )
        Spacer(modifier = Modifier.height(10.dp))
        SuaiKenalOption(
            label = R.string.suaikenal_kahwin_berkahwin(),
            isSelected = selected == StatusPerkahwinan.BERKAHWIN,
            onClick = { onSelect(StatusPerkahwinan.BERKAHWIN) },
        )
    }
}
