package com.zaie.cufukaifai.feature.suaikenal.components.steps

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.feature.suaikenal.components.SuaiKenalOption
import com.zaie.cufukaifai.feature.suaikenal.components.SuaiKenalStepContent

@Composable
fun OkuStep(
    isOku: Boolean,
    onSelect: (Boolean) -> Unit,
) {
    SuaiKenalStepContent(
        title = "Adakah anda seorang OKU?",
        subtitle = "OKU layak mendapat pelepasan tambahan sehingga RM6,000.",
    ) {
        SuaiKenalOption(
            label = "Bukan OKU",
            isSelected = !isOku,
            onClick = { onSelect(false) },
        )
        Spacer(modifier = Modifier.height(10.dp))
        SuaiKenalOption(
            label = "Saya OKU",
            isSelected = isOku,
            onClick = { onSelect(true) },
        )
    }
}
