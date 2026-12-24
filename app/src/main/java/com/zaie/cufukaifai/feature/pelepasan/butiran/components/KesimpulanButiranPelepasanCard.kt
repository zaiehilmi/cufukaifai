package com.zaie.cufukaifai.feature.pelepasan.butiran.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaie.cufukaifai.core.util.formatRM

@Composable
fun KesimpulanButiranPelepasanCard(
    modifier: Modifier = Modifier,
    peratusan: Float = 0.0f,
    jumlahTelahDigunakan: Double = 0.0,
    baki: Double = 0.0,
    hadMaksimum: Double = 0.0,
    isAutoClaim: Boolean = false,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = peratusan,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "progressSpring",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.secondaryContainer,
                    )
                )
            )
            .padding(24.dp),
    ) {
        // Peratusan besar — expressive typography
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${(peratusan * 100).toInt()}%",
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                color = if (peratusan >= 0.8f)
                    MaterialTheme.colorScheme.tertiary
                else
                    MaterialTheme.colorScheme.onPrimaryContainer,
                lineHeight = 56.sp,
            )

            if (isAutoClaim) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = "Auto-Claim",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Text(
            text = if (isAutoClaim) "Telah dituntut sepenuhnya secara automatik" else "daripada had digunakan",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f),
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Custom thick progress bar — expressive
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f)
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        if (peratusan >= 0.8f) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.primary
                    ),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // RM breakdown
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            AmountLabel(
                label = "Digunakan",
                amount = jumlahTelahDigunakan.formatRM(),
            )
            AmountLabel(
                label = "Baki",
                amount = baki.formatRM(),
                align = Alignment.End,
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Had Maksimum: ${hadMaksimum.formatRM()}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f),
        )
    }
}

@Composable
private fun AmountLabel(
    label: String,
    amount: String,
    align: Alignment.Horizontal = Alignment.Start,
) {
    Column(horizontalAlignment = align) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f),
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}
