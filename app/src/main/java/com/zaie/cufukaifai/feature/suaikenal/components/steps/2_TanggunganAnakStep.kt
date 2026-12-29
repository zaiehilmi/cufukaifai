package com.zaie.cufukaifai.feature.suaikenal.components.steps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.feature.suaikenal.components.SuaiKenalOption
import com.zaie.cufukaifai.feature.suaikenal.components.SuaiKenalStepContent
import com.zaie.cufukaifai.ui.invoke

@Composable
fun TanggunganAnakStep(
    childCount: Int,
    onCountChange: (Int) -> Unit,
) {
    val contentColor = LocalContentColor.current

    SuaiKenalStepContent(
        title = R.string.suaikenal_anak_tajuk(),
        subtitle = R.string.suaikenal_anak_subtajuk(),
    ) {
        SuaiKenalOption(
            label = R.string.suaikenal_anak_tiada(),
            isSelected = childCount == 0,
            onClick = { onCountChange(0) },
        )
        Spacer(modifier = Modifier.height(10.dp))
        SuaiKenalOption(
            label = R.string.suaikenal_anak_ada(),
            isSelected = childCount > 0,
            onClick = { if (childCount == 0) onCountChange(1) },
        )

        if (childCount > 0) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(contentColor.copy(alpha = 0.1f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = R.string.suaikenal_anak_bilangan(),
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.75f),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CounterButton(label = "−") { onCountChange(childCount - 1) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$childCount",
                        style = MaterialTheme.typography.titleMedium,
                        color = contentColor,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    CounterButton(label = "+") { onCountChange(childCount + 1) }
                }
            }
        }
    }
}

@Composable
private fun CounterButton(
    label: String,
    onClick: () -> Unit,
) {
    val contentColor = LocalContentColor.current

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(32.dp)
            .clip(MaterialTheme.shapes.small)
            .background(contentColor.copy(alpha = 0.2f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = contentColor,
        )
    }
}