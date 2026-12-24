package com.zaie.cufukaifai.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.zaie.cufukaifai.R

val ManropeFamily = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
    Font(R.font.manrope_extrabold, FontWeight.ExtraBold),
)

private val BaseDisplayLarge = TextStyle(
    fontFamily = ManropeFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 57.sp,
    lineHeight = 64.sp,
    letterSpacing = (-1.0).sp,
)
private val BaseDisplayMedium = TextStyle(
    fontFamily = ManropeFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 45.sp,
    lineHeight = 52.sp,
    letterSpacing = (-0.5).sp,
)
private val BaseDisplaySmall = TextStyle(
    fontFamily = ManropeFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 36.sp,
    lineHeight = 44.sp,
    letterSpacing = (-0.5).sp,
)
private val BaseHeadlineLarge = TextStyle(
    fontFamily = ManropeFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 32.sp,
    lineHeight = 40.sp,
    letterSpacing = (-0.5).sp,
)
private val BaseHeadlineMedium = TextStyle(
    fontFamily = ManropeFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 28.sp,
    lineHeight = 36.sp,
    letterSpacing = (-0.5).sp,
)
private val BaseHeadlineSmall = TextStyle(
    fontFamily = ManropeFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 24.sp,
    lineHeight = 32.sp,
    letterSpacing = 0.sp,
)
private val BaseTitleLarge = TextStyle(
    fontFamily = ManropeFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 22.sp,
    lineHeight = 28.sp,
    letterSpacing = 0.sp,
)
private val BaseTitleMedium = TextStyle(
    fontFamily = ManropeFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 16.sp,
    lineHeight = 24.sp,
    letterSpacing = 0.1.sp,
)
private val BaseTitleSmall = TextStyle(
    fontFamily = ManropeFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.1.sp,
)
private val BaseBodyLarge = TextStyle(
    fontFamily = ManropeFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 16.sp,
    lineHeight = 24.sp,
    letterSpacing = 0.1.sp,
)
private val BaseBodyMedium = TextStyle(
    fontFamily = ManropeFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.1.sp,
)
private val BaseBodySmall = TextStyle(
    fontFamily = ManropeFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.sp,
)
private val BaseLabelLarge = TextStyle(
    fontFamily = ManropeFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.1.sp,
)
private val BaseLabelMedium = TextStyle(
    fontFamily = ManropeFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.1.sp,
)
private val BaseLabelSmall = TextStyle(
    fontFamily = ManropeFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 11.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.1.sp,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val CufukaifaiTypography = Typography(
    displayLarge = BaseDisplayLarge,
    displayMedium = BaseDisplayMedium,
    displaySmall = BaseDisplaySmall,
    headlineLarge = BaseHeadlineLarge,
    headlineMedium = BaseHeadlineMedium,
    headlineSmall = BaseHeadlineSmall,
    titleLarge = BaseTitleLarge,
    titleMedium = BaseTitleMedium,
    titleSmall = BaseTitleSmall,
    bodyLarge = BaseBodyLarge,
    bodyMedium = BaseBodyMedium,
    bodySmall = BaseBodySmall,
    labelLarge = BaseLabelLarge,
    labelMedium = BaseLabelMedium,
    labelSmall = BaseLabelSmall,
    displayLargeEmphasized = BaseDisplayLarge.copy(fontWeight = FontWeight.ExtraBold),
    displayMediumEmphasized = BaseDisplayMedium.copy(fontWeight = FontWeight.ExtraBold),
    displaySmallEmphasized = BaseDisplaySmall.copy(fontWeight = FontWeight.ExtraBold),
    headlineLargeEmphasized = BaseHeadlineLarge.copy(fontWeight = FontWeight.ExtraBold),
    headlineMediumEmphasized = BaseHeadlineMedium.copy(fontWeight = FontWeight.ExtraBold),
    headlineSmallEmphasized = BaseHeadlineSmall.copy(fontWeight = FontWeight.ExtraBold),
    titleLargeEmphasized = BaseTitleLarge.copy(fontWeight = FontWeight.ExtraBold),
    titleMediumEmphasized = BaseTitleMedium.copy(fontWeight = FontWeight.Bold),
    titleSmallEmphasized = BaseTitleSmall.copy(fontWeight = FontWeight.Bold),
    bodyLargeEmphasized = BaseBodyLarge.copy(fontWeight = FontWeight.SemiBold),
    bodyMediumEmphasized = BaseBodyMedium.copy(fontWeight = FontWeight.SemiBold),
    bodySmallEmphasized = BaseBodySmall.copy(fontWeight = FontWeight.SemiBold),
    labelLargeEmphasized = BaseLabelLarge.copy(fontWeight = FontWeight.ExtraBold),
    labelMediumEmphasized = BaseLabelMedium.copy(fontWeight = FontWeight.ExtraBold),
    labelSmallEmphasized = BaseLabelSmall.copy(fontWeight = FontWeight.Bold),
)
