package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.AppFontStyle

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

fun fontFamilyForStyle(style: AppFontStyle): Triple<FontFamily, FontFamily, FontFamily> {
    return when (style) {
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
    }
}

fun buildFinFlowTypography(style: AppFontStyle = AppFontStyle.SPACE_GROTESK): Typography {
    val (displayFamily, bodyFamily, numericFamily) = fontFamilyForStyle(style)
    val baseLineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None
    )
    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 44.sp,
            lineHeight = 54.sp,
            letterSpacing = (-0.75).sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        displayMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp,
            lineHeight = 46.sp,
            letterSpacing = (-0.5).sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = 40.sp,
            letterSpacing = (-0.25).sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            lineHeight = 34.sp,
            letterSpacing = (-0.25).sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = 30.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 19.sp,
            lineHeight = 27.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 26.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 23.sp,
            letterSpacing = 0.1.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 23.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        labelLarge = TextStyle(
            fontFamily = numericFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            letterSpacing = 0.1.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        labelMedium = TextStyle(
            fontFamily = numericFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            letterSpacing = 0.25.sp,
            lineHeightStyle = baseLineHeightStyle
        ),
        labelSmall = TextStyle(
            fontFamily = numericFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            letterSpacing = 0.3.sp,
            lineHeightStyle = baseLineHeightStyle
        )
    )
}
