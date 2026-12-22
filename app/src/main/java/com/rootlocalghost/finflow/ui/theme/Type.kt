package com.rootlocalghost.finflow.ui.theme

import android.os.Build
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.rootlocalghost.finflow.R
import com.rootlocalghost.finflow.domain.model.AppFontStyle

@OptIn(ExperimentalTextApi::class)
private fun variableFontFamily(resId: Int, weightOffset: Int = 0): FontFamily {
    val weights = listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        FontFamily(
            weights.map { base ->
                val adjusted = (base.weight + weightOffset).coerceIn(100, 900)
                Font(
                    resId = resId,
                    weight = base,
                    variationSettings = FontVariation.Settings(
                        FontVariation.weight(adjusted)
                    )
                )
            }
        )
    } else {
        FontFamily(
            weights.map { base -> Font(resId = resId, weight = base) }
        )
    }
}

@OptIn(ExperimentalTextApi::class)
fun googleSansFlexFamily(weightOffset: Int = 0): FontFamily {
    val weights = listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        FontFamily(
            weights.map { base ->
                val adjusted = (base.weight + weightOffset).coerceIn(100, 900)
                Font(
                    resId = R.font.nunito,
                    weight = base,
                    variationSettings = FontVariation.Settings(
                        FontVariation.Setting("ROND", 100f),
                        FontVariation.weight(adjusted)
                    )
                )
            }
        )
    } else {
        NunitoFamily
    }
}

val GoogleSansRoundedFamily = FontFamily(
    Font(R.font.google_sans_rounded)
)

val SpaceGroteskFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val NunitoFamily = FontFamily(
    Font(R.font.nunito, FontWeight.Normal),
    Font(R.font.nunito, FontWeight.Medium),
    Font(R.font.nunito, FontWeight.SemiBold),
    Font(R.font.nunito, FontWeight.Bold)
)

val LocalNumericFontFamily = staticCompositionLocalOf<FontFamily> { SpaceGroteskFamily }

fun fontFamilyForStyle(
    style: AppFontStyle,
    fontWeightOffset: Int = 0
): Triple<FontFamily, FontFamily, FontFamily> {
    return when (style) {
        AppFontStyle.GOOGLE_SANS_FLEX -> {
            Triple(GoogleSansRoundedFamily, GoogleSansRoundedFamily, GoogleSansRoundedFamily)
        }
        AppFontStyle.SPACE_GROTESK -> {
            val fam = variableFontFamily(R.font.space_grotesk, fontWeightOffset)
            Triple(fam, fam, fam)
        }
        AppFontStyle.MODERN_SANS -> {
            val fam = variableFontFamily(R.font.plus_jakarta_sans, fontWeightOffset)
            Triple(fam, fam, fam)
        }
        AppFontStyle.ROUNDED_EXPRESSIVE -> {
            val fam = variableFontFamily(R.font.nunito, fontWeightOffset)
            Triple(fam, fam, fam)
        }
        AppFontStyle.SYSTEM_DEFAULT -> Triple(
            FontFamily.Default,
            FontFamily.Default,
            FontFamily.Default
        )
    }
}

fun adjustWeight(base: FontWeight, offset: Int): FontWeight {
    if (offset == 0) return base
    val target = (base.weight + offset).coerceIn(100, 900)
    return FontWeight(target)
}

/**
 * Converts a baseline M3 [TextStyle] into its Material 3 Expressive emphasized counterpart.
 *
 * Follows the official M3 Expressive emphasized type tokens (size and line height unchanged):
 * - Display / Headline / TitleLarge: [FontWeight.Medium], tracking `0.sp`
 * - TitleMedium: [FontWeight.Bold], tracking `0.15.sp`
 * - TitleSmall / LabelLarge: [FontWeight.Bold], tracking `0.1.sp`
 * - BodyLarge: [FontWeight.Medium], tracking `0.15.sp`
 * - BodyMedium: [FontWeight.Medium], tracking `0.25.sp`
 * - BodySmall: [FontWeight.Medium], tracking `0.4.sp`
 * - LabelMedium / LabelSmall: [FontWeight.Bold], tracking `0.5.sp`
 */
fun TextStyle.emphasized(fontWeightOffset: Int = 0): TextStyle {
    val sizeSp = fontSize.value
    val baseWeight = fontWeight?.weight ?: FontWeight.Normal.weight
    val isWeightedRole = baseWeight >= FontWeight.Medium.weight

    val (targetWeight, targetTracking) = when {
        sizeSp >= 22f -> FontWeight.Medium to 0.sp
        sizeSp >= 15.5f -> if (isWeightedRole) FontWeight.Bold to 0.15.sp else FontWeight.Medium to 0.15.sp
        sizeSp >= 13.5f -> if (isWeightedRole) FontWeight.Bold to 0.1.sp else FontWeight.Medium to 0.25.sp
        sizeSp >= 11.5f -> if (isWeightedRole) FontWeight.Bold to 0.5.sp else FontWeight.Medium to 0.4.sp
        else -> FontWeight.Bold to 0.5.sp
    }

    return copy(
        fontWeight = adjustWeight(targetWeight, fontWeightOffset),
        letterSpacing = targetTracking
    )
}

/**
 * Full 15-style Material 3 Expressive emphasized typography scale.
 */
@Immutable
data class FinFlowEmphasizedTypography(
    val displayLarge: TextStyle,
    val displayMedium: TextStyle,
    val displaySmall: TextStyle,
    val headlineLarge: TextStyle,
    val headlineMedium: TextStyle,
    val headlineSmall: TextStyle,
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val titleSmall: TextStyle,
    val bodyLarge: TextStyle,
    val bodyMedium: TextStyle,
    val bodySmall: TextStyle,
    val labelLarge: TextStyle,
    val labelMedium: TextStyle,
    val labelSmall: TextStyle
)

fun buildFinFlowEmphasizedTypography(
    style: AppFontStyle = AppFontStyle.GOOGLE_SANS_FLEX,
    fontWeightOffset: Int = 0
): FinFlowEmphasizedTypography {
    val baseline = buildFinFlowTypography(style, fontWeightOffset)
    return baseline.toEmphasizedTypography(fontWeightOffset)
}

fun Typography.toEmphasizedTypography(fontWeightOffset: Int = 0): FinFlowEmphasizedTypography =
    FinFlowEmphasizedTypography(
        displayLarge = displayLarge.copy(
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            letterSpacing = 0.sp
        ),
        displayMedium = displayMedium.copy(
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            letterSpacing = 0.sp
        ),
        displaySmall = displaySmall.copy(
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            letterSpacing = 0.sp
        ),
        headlineLarge = headlineLarge.copy(
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            letterSpacing = 0.sp
        ),
        headlineMedium = headlineMedium.copy(
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            letterSpacing = 0.sp
        ),
        headlineSmall = headlineSmall.copy(
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            letterSpacing = 0.sp
        ),
        titleLarge = titleLarge.copy(
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            letterSpacing = 0.sp
        ),
        titleMedium = titleMedium.copy(
            fontWeight = adjustWeight(FontWeight.Bold, fontWeightOffset),
            letterSpacing = 0.15.sp
        ),
        titleSmall = titleSmall.copy(
            fontWeight = adjustWeight(FontWeight.Bold, fontWeightOffset),
            letterSpacing = 0.1.sp
        ),
        bodyLarge = bodyLarge.copy(
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            letterSpacing = 0.15.sp
        ),
        bodyMedium = bodyMedium.copy(
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            letterSpacing = 0.25.sp
        ),
        bodySmall = bodySmall.copy(
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            letterSpacing = 0.4.sp
        ),
        labelLarge = labelLarge.copy(
            fontWeight = adjustWeight(FontWeight.Bold, fontWeightOffset),
            letterSpacing = 0.1.sp
        ),
        labelMedium = labelMedium.copy(
            fontWeight = adjustWeight(FontWeight.Bold, fontWeightOffset),
            letterSpacing = 0.5.sp
        ),
        labelSmall = labelSmall.copy(
            fontWeight = adjustWeight(FontWeight.Bold, fontWeightOffset),
            letterSpacing = 0.5.sp
        )
    )

val LocalFinFlowEmphasizedTypography = staticCompositionLocalOf {
    buildFinFlowEmphasizedTypography()
}

/**
 * Convenience accessor for M3 Expressive emphasized typography tokens within [FinFlowTheme].
 */
object FinFlowEmphasizedType {
    val displayLarge: TextStyle
        @Composable @ReadOnlyComposable get() = LocalFinFlowEmphasizedTypography.current.displayLarge
    val displayMedium: TextStyle
        @Composable @ReadOnlyComposable get() = LocalFinFlowEmphasizedTypography.current.displayMedium
    val displaySmall: TextStyle
        @Composable @ReadOnlyComposable get() = LocalFinFlowEmphasizedTypography.current.displaySmall
    val headlineLarge: TextStyle
        @Composable @ReadOnlyComposable get() = LocalFinFlowEmphasizedTypography.current.headlineLarge
    val headlineMedium: TextStyle
        @Composable @ReadOnlyComposable get() = LocalFinFlowEmphasizedTypography.current.headlineMedium
    val headlineSmall: TextStyle
        @Composable @ReadOnlyComposable get() = LocalFinFlowEmphasizedTypography.current.headlineSmall
    val titleLarge: TextStyle
        @Composable @ReadOnlyComposable get() = LocalFinFlowEmphasizedTypography.current.titleLarge
    val titleMedium: TextStyle
        @Composable @ReadOnlyComposable get() = LocalFinFlowEmphasizedTypography.current.titleMedium
    val titleSmall: TextStyle
        @Composable @ReadOnlyComposable get() = LocalFinFlowEmphasizedTypography.current.titleSmall
    val bodyLarge: TextStyle
        @Composable @ReadOnlyComposable get() = LocalFinFlowEmphasizedTypography.current.bodyLarge
    val bodyMedium: TextStyle
        @Composable @ReadOnlyComposable get() = LocalFinFlowEmphasizedTypography.current.bodyMedium
    val bodySmall: TextStyle
        @Composable @ReadOnlyComposable get() = LocalFinFlowEmphasizedTypography.current.bodySmall
    val labelLarge: TextStyle
        @Composable @ReadOnlyComposable get() = LocalFinFlowEmphasizedTypography.current.labelLarge
    val labelMedium: TextStyle
        @Composable @ReadOnlyComposable get() = LocalFinFlowEmphasizedTypography.current.labelMedium
    val labelSmall: TextStyle
        @Composable @ReadOnlyComposable get() = LocalFinFlowEmphasizedTypography.current.labelSmall
}

fun buildFinFlowTypography(
    style: AppFontStyle = AppFontStyle.GOOGLE_SANS_FLEX,
    fontWeightOffset: Int = 0
): Typography {
    val (displayFamily, bodyFamily, numericFamily) = fontFamilyForStyle(style, fontWeightOffset)
    val baseLineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None
    )
    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            fontSize = 57.sp,
            lineHeight = 64.sp,
            letterSpacing = (-0.2).sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        displayMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            fontSize = 45.sp,
            lineHeight = 52.sp,
            letterSpacing = 0.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            fontSize = 36.sp,
            lineHeight = 44.sp,
            letterSpacing = 0.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            fontSize = 32.sp,
            lineHeight = 40.sp,
            letterSpacing = 0.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            fontSize = 28.sp,
            lineHeight = 36.sp,
            letterSpacing = 0.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            fontSize = 24.sp,
            lineHeight = 32.sp,
            letterSpacing = 0.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            fontSize = 22.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = adjustWeight(FontWeight.SemiBold, fontWeightOffset),
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.15.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = adjustWeight(FontWeight.SemiBold, fontWeightOffset),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = adjustWeight(FontWeight.Normal, fontWeightOffset),
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.5.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = adjustWeight(FontWeight.Normal, fontWeightOffset),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.2.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = adjustWeight(FontWeight.Normal, fontWeightOffset),
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.4.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        labelLarge = TextStyle(
            fontFamily = numericFamily,
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        labelMedium = TextStyle(
            fontFamily = numericFamily,
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.5.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        labelSmall = TextStyle(
            fontFamily = numericFamily,
            fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset),
            fontSize = 11.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.5.sp,
            lineHeightStyle = baseLineHeightStyle
        )
    )
}
