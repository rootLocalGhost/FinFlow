package com.rootlocalghost.finflow.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.rootlocalghost.finflow.domain.model.AccentPalette
import com.rootlocalghost.finflow.domain.model.ThemeMode
import com.rootlocalghost.finflow.domain.model.UserPreferences

val LocalUserPreferences = staticCompositionLocalOf { UserPreferences() }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FinFlowTheme(
    preferences: UserPreferences,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (preferences.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val context = LocalContext.current
    val baseColorScheme = when {
        preferences.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        preferences.useCustomPalette -> {
            customSeedColorScheme(
                primarySeedHex = preferences.customPrimaryHex,
                secondarySeedHex = preferences.customSecondaryHex,
                tertiarySeedHex = preferences.customTertiaryHex,
                darkTheme = darkTheme
            )
        }
        else -> paletteColorScheme(preferences.accentPalette, darkTheme)
    }

    val styledColorScheme = baseColorScheme.applyPaletteStyle(preferences.paletteStyle, darkTheme)

    val isSignatureBlack = darkTheme &&
        preferences.amoledBlack &&
        !preferences.useDynamicColor &&
        !preferences.useCustomPalette &&
        preferences.accentPalette == AccentPalette.SIGNATURE_LIME

    val finalColorScheme = when {
        isSignatureBlack -> SignatureLimeBlackScheme.applyPaletteStyle(preferences.paletteStyle, true)
        darkTheme && preferences.amoledBlack -> styledColorScheme.withAmoledBlack()
        else -> styledColorScheme
    }.ensureAccessibleContrast(darkTheme)

    val financeColors = when {
        preferences.harmonizeCategoryColors -> harmonizedFinanceColors(finalColorScheme)
        isSignatureBlack -> BlackFinanceColors.ensureReadableOnSurface(finalColorScheme)
        darkTheme -> DarkFinanceColors.ensureReadableOnSurface(finalColorScheme)
        else -> LightFinanceColors.ensureReadableOnSurface(finalColorScheme)
    }
    val typography = buildFinFlowTypography(preferences.fontStyle, preferences.fontWeightOffset)
    val emphasizedTypography = typography.toEmphasizedTypography(preferences.fontWeightOffset)
    val (_, _, numericFont) = fontFamilyForStyle(preferences.fontStyle, preferences.fontWeightOffset)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalFinanceColors provides financeColors,
        LocalHarmonizeCategoryColors provides preferences.harmonizeCategoryColors,
        LocalIsDarkTheme provides darkTheme,
        LocalNumericFontFamily provides numericFont,
        LocalFinFlowEmphasizedTypography provides emphasizedTypography,
        LocalUserPreferences provides preferences
    ) {
        MaterialExpressiveTheme(
            colorScheme = finalColorScheme,
            motionScheme = MotionScheme.expressive(),
            typography = typography,
            shapes = ExpressiveShapes,
            content = content
        )
    }
}
