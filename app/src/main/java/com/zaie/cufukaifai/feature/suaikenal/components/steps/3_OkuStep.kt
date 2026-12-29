package com.zaie.cufukaifai.feature.suaikenal.components.steps

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.feature.suaikenal.components.SuaiKenalOption
import com.zaie.cufukaifai.feature.suaikenal.components.SuaiKenalStepContent
import com.zaie.cufukaifai.ui.invoke

@Composable
fun OkuStep(
    isOku: Boolean,
    onSelect: (Boolean) -> Unit,
) {
    SuaiKenalStepContent(
        title = R.string.suaikenal_oku_tajuk(),
        subtitle = R.string.suaikenal_oku_subtajuk(),
    ) {
        SuaiKenalOption(
            label = R.string.suaikenal_oku_tidak(),
            isSelected = !isOku,
            onClick = { onSelect(false) },
        )
        Spacer(modifier = Modifier.height(10.dp))
        SuaiKenalOption(
            label = R.string.suaikenal_oku_ya(),
            isSelected = isOku,
            onClick = { onSelect(true) },
        )
    }
}
