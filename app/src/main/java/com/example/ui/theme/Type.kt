package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.AppFontStyle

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
            val flex = googleSansFlexFamily(fontWeightOffset)
            Triple(flex, flex, flex)
        }
        AppFontStyle.SPACE_GROTESK -> Triple(
            SpaceGroteskFamily,
            SpaceGroteskFamily,
            SpaceGroteskFamily
        )
        AppFontStyle.MODERN_SANS -> Triple(
            PlusJakartaSansFamily,
            PlusJakartaSansFamily,
            PlusJakartaSansFamily
        )
        AppFontStyle.ROUNDED_EXPRESSIVE -> Triple(
            NunitoFamily,
            NunitoFamily,
            NunitoFamily
        )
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
