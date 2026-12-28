package com.rootlocalghost.finflow.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.rootlocalghost.finflow.domain.model.AccentPalette
import com.rootlocalghost.finflow.domain.model.Category
import com.rootlocalghost.finflow.domain.model.PaletteStyle
import com.rootlocalghost.finflow.domain.model.TransactionType
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

@Immutable
data class FinanceSemanticColors(
    val income: Color,
    val onIncome: Color,
    val incomeContainer: Color,
    val onIncomeContainer: Color,
    val expense: Color,
    val onExpense: Color,
    val expenseContainer: Color,
    val onExpenseContainer: Color,
    val savings: Color,
    val onSavings: Color,
    val savingsContainer: Color,
    val onSavingsContainer: Color,
    val warning: Color
)

val LightFinanceColors = FinanceSemanticColors(
    income = Color(0xFF1E7E34),
    onIncome = Color.White,
    incomeContainer = Color(0xFFE9F9C6),
    onIncomeContainer = Color(0xFF141F0D),
    expense = Color(0xFFC62828),
    onExpense = Color.White,
    expenseContainer = Color(0xFFFFE0DA),
    onExpenseContainer = Color(0xFF4A1208),
    savings = Color(0xFF3B6300),
    onSavings = Color.White,
    savingsContainer = Color(0xFFE9F9C6),
    onSavingsContainer = Color(0xFF141F0D),
    warning = Color(0xFFB45309)
)

val DarkFinanceColors = FinanceSemanticColors(
    income = Color(0xFF5CE07B),
    onIncome = Color(0xFF0D110A),
    incomeContainer = Color(0xFF253614),
    onIncomeContainer = Color(0xFFC3FF38),
    expense = Color(0xFFFF6B6B),
    onExpense = Color(0xFF0D110A),
    expenseContainer = Color(0xFF4D1A12),
    onExpenseContainer = Color(0xFFFFD8D0),
    savings = Color(0xFFC3FF38),
    onSavings = Color(0xFF0D110A),
    savingsContainer = Color(0xFF253614),
    onSavingsContainer = Color(0xFFF1F6EA),
    warning = Color(0xFFFBBF24)
)

val BlackFinanceColors = DarkFinanceColors.copy(
    onIncome = Color(0xFF000000),
    incomeContainer = Color(0xFF1A240E),
    onExpense = Color(0xFF000000),
    onSavings = Color(0xFF000000),
    savingsContainer = Color(0xFF1A240E),
    onSavingsContainer = Color(0xFFF5F5F5)
)

val LocalFinanceColors = staticCompositionLocalOf { LightFinanceColors }
val LocalHarmonizeCategoryColors = staticCompositionLocalOf { false }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

fun FinanceSemanticColors.ensureReadableOnSurface(colorScheme: ColorScheme): FinanceSemanticColors {
    val safeIncome = ensureContrast(ensureContrast(income, colorScheme.surface, 4.5), colorScheme.surfaceContainerLow, 4.5)
    val safeExpense = ensureContrast(ensureContrast(expense, colorScheme.surface, 4.5), colorScheme.surfaceContainerLow, 4.5)
    val safeSavings = ensureContrast(ensureContrast(savings, colorScheme.surface, 4.5), colorScheme.surfaceContainerLow, 4.5)
    val safeWarning = ensureContrast(ensureContrast(warning, colorScheme.surface, 4.5), colorScheme.surfaceContainerLow, 4.5)
    return copy(
        income = safeIncome,
        onIncome = ensureContrast(onIncome, safeIncome, 4.5),
        onIncomeContainer = ensureContrast(onIncomeContainer, incomeContainer, 4.5),
        expense = safeExpense,
        onExpense = ensureContrast(onExpense, safeExpense, 4.5),
        onExpenseContainer = ensureContrast(onExpenseContainer, expenseContainer, 4.5),
        savings = safeSavings,
        onSavings = ensureContrast(onSavings, safeSavings, 4.5),
        onSavingsContainer = ensureContrast(onSavingsContainer, savingsContainer, 4.5),
        warning = safeWarning
    )
}

fun readableOnWhite(color: Color): Color = ensureContrast(color, Color.White, 4.5)

fun harmonizedFinanceColors(colorScheme: ColorScheme): FinanceSemanticColors =
    FinanceSemanticColors(
        income = colorScheme.primary,
        onIncome = ensureContrast(colorScheme.onPrimary, colorScheme.primary, 4.5),
        incomeContainer = colorScheme.primaryContainer,
        onIncomeContainer = ensureContrast(colorScheme.onPrimaryContainer, colorScheme.primaryContainer, 4.5),
        expense = colorScheme.tertiary,
        onExpense = ensureContrast(colorScheme.onTertiary, colorScheme.tertiary, 4.5),
        expenseContainer = colorScheme.tertiaryContainer,
        onExpenseContainer = ensureContrast(colorScheme.onTertiaryContainer, colorScheme.tertiaryContainer, 4.5),
        savings = colorScheme.secondary,
        onSavings = ensureContrast(colorScheme.onSecondary, colorScheme.secondary, 4.5),
        savingsContainer = colorScheme.secondaryContainer,
        onSavingsContainer = ensureContrast(colorScheme.onSecondaryContainer, colorScheme.secondaryContainer, 4.5),
        warning = colorScheme.secondary
    ).ensureReadableOnSurface(colorScheme)

private fun blendArgb(colorA: Int, colorB: Int, ratio: Float): Int {
    val t = ratio.coerceIn(0f, 1f)
    val inv = 1f - t
    val r = (((colorA ushr 16) and 0xFF) * inv + ((colorB ushr 16) and 0xFF) * t).toInt().coerceIn(0, 255)
    val g = (((colorA ushr 8) and 0xFF) * inv + ((colorB ushr 8) and 0xFF) * t).toInt().coerceIn(0, 255)
    val b = ((colorA and 0xFF) * inv + (colorB and 0xFF) * t).toInt().coerceIn(0, 255)
    return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
}

fun resolveCategoryColorArgb(
    categoryColorHex: Long,
    categoryId: Long,
    categoryType: TransactionType,
    harmonize: Boolean,
    primaryArgb: Int,
    secondaryArgb: Int,
    tertiaryArgb: Int,
    isDarkTheme: Boolean,
    slotIndex: Int = -1
): Int {
    if (!harmonize) {
        return categoryColorHex.toInt()
    }

    val rawSlot = if (slotIndex >= 0) slotIndex else (abs(categoryId) % 8L).toInt()
    val roleOrdered = when (categoryType) {
        TransactionType.INCOME -> listOf(
            primaryArgb,
            secondaryArgb,
            tertiaryArgb,
            blendArgb(primaryArgb, secondaryArgb, 0.45f),
            blendArgb(primaryArgb, tertiaryArgb, 0.45f),
            blendArgb(secondaryArgb, tertiaryArgb, 0.50f)
        )
        TransactionType.EXPENSE -> listOf(
            primaryArgb,
            tertiaryArgb,
            secondaryArgb,
            blendArgb(primaryArgb, tertiaryArgb, 0.45f),
            blendArgb(primaryArgb, secondaryArgb, 0.50f),
            blendArgb(tertiaryArgb, secondaryArgb, 0.50f)
        )
        TransactionType.SAVINGS -> listOf(
            secondaryArgb,
            primaryArgb,
            tertiaryArgb,
            blendArgb(secondaryArgb, primaryArgb, 0.45f),
            blendArgb(secondaryArgb, tertiaryArgb, 0.50f),
            blendArgb(primaryArgb, tertiaryArgb, 0.50f)
        )
    }

    val base = roleOrdered[rawSlot % roleOrdered.size]
    val hsl = FloatArray(3)
    rgbToHsl(base, hsl)

    val tonalStep = (rawSlot / roleOrdered.size) % 3
    val targetLightness = if (isDarkTheme) {
        when (tonalStep) {
            0 -> hsl[2].coerceIn(0.62f, 0.78f)
            1 -> (hsl[2] + 0.08f).coerceIn(0.68f, 0.84f)
            else -> (hsl[2] - 0.08f).coerceIn(0.54f, 0.72f)
        }
    } else {
        when (tonalStep) {
            0 -> hsl[2].coerceIn(0.32f, 0.48f)
            1 -> (hsl[2] + 0.09f).coerceIn(0.38f, 0.55f)
            else -> (hsl[2] - 0.07f).coerceIn(0.25f, 0.42f)
        }
    }
    hsl[2] = targetLightness
    return hslToRgb(hsl)
}

@Composable
fun Category.resolvedAccentColor(slotIndex: Int = -1): Color {
    val harmonize = LocalHarmonizeCategoryColors.current
    if (!harmonize) return Color(colorHex)
    val scheme = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val argb = resolveCategoryColorArgb(
        categoryColorHex = colorHex,
        categoryId = id,
        categoryType = type,
        harmonize = true,
        primaryArgb = scheme.primary.toArgb(),
        secondaryArgb = scheme.secondary.toArgb(),
        tertiaryArgb = scheme.tertiary.toArgb(),
        isDarkTheme = isDark,
        slotIndex = slotIndex
    )
    return Color(argb)
}

private fun rgbToHsl(argb: Int, outHsl: FloatArray) {
    val rf = ((argb ushr 16) and 0xFF) / 255f
    val gf = ((argb ushr 8) and 0xFF) / 255f
    val bf = (argb and 0xFF) / 255f

    val max = maxOf(rf, gf, bf)
    val min = minOf(rf, gf, bf)
    val d = max - min
    val l = (max + min) / 2f

    val h: Float
    val s: Float
    if (d == 0f) {
        h = 0f
        s = 0f
    } else {
        s = d / (1f - abs(2f * l - 1f))
        h = when (max) {
            rf -> ((gf - bf) / d) % 6f
            gf -> ((bf - rf) / d) + 2f
            else -> ((rf - gf) / d) + 4f
        }
    }
    var hueDeg = (h * 60f) % 360f
    if (hueDeg < 0f) hueDeg += 360f
    outHsl[0] = hueDeg
    outHsl[1] = s.coerceIn(0f, 1f)
    outHsl[2] = l.coerceIn(0f, 1f)
}

private fun hslToRgb(hsl: FloatArray): Int {
    val h = hsl[0]
    val s = hsl[1].coerceIn(0f, 1f)
    val l = hsl[2].coerceIn(0f, 1f)
    val c = (1f - abs(2f * l - 1f)) * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = l - c / 2f

    val (r1, g1, b1) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    val r = ((r1 + m) * 255f).toInt().coerceIn(0, 255)
    val g = ((g1 + m) * 255f).toInt().coerceIn(0, 255)
    val b = ((b1 + m) * 255f).toInt().coerceIn(0, 255)
    return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
}

private fun linearizeChannel(channel: Float): Double {
    val c = channel.toDouble().coerceIn(0.0, 1.0)
    return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
}

internal fun relativeLuminance(color: Color): Double =
    0.2126 * linearizeChannel(color.red) +
        0.7152 * linearizeChannel(color.green) +
        0.0722 * linearizeChannel(color.blue)

internal fun contrastRatio(foreground: Color, background: Color): Double {
    val l1 = relativeLuminance(foreground)
    val l2 = relativeLuminance(background)
    val lighter = max(l1, l2)
    val darker = min(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)
}

/**
 * Ensures [foreground] meets [minRatio] WCAG 2.1 contrast against [background] by adjusting
 * HSL lightness while preserving hue and saturation. Returns [foreground] untouched if it
 * already satisfies [minRatio].
 */
internal fun ensureContrast(
    foreground: Color,
    background: Color,
    minRatio: Double = 4.5
): Color {
    if (contrastRatio(foreground, background) >= minRatio) return foreground

    val hsl = FloatArray(3)
    rgbToHsl(foreground.toArgbCompat(), hsl)
    val bgLum = relativeLuminance(background)
    val moveDarker = bgLum > 0.179

    var low = if (moveDarker) 0f else hsl[2]
    var high = if (moveDarker) hsl[2] else 1f
    var best = if (moveDarker) Color.Black else Color.White

    if (contrastRatio(best, background) < minRatio) {
        return best
    }

    for (i in 0 until 16) {
        val mid = (low + high) / 2f
        val candidate = Color(hslToRgb(floatArrayOf(hsl[0], hsl[1], mid)))
        if (contrastRatio(candidate, background) >= minRatio) {
            best = candidate
            if (moveDarker) low = mid else high = mid
        } else {
            if (moveDarker) high = mid else low = mid
        }
    }
    return best
}

/**
 * Enforces WCAG 2.1 contrast across all foreground/background semantic pairs in a [ColorScheme].
 */
fun ColorScheme.ensureAccessibleContrast(darkTheme: Boolean): ColorScheme {
    var safeOnSurface = ensureContrast(onSurface, surface, 4.5)
    safeOnSurface = ensureContrast(safeOnSurface, surfaceContainerLow, 4.5)
    safeOnSurface = ensureContrast(safeOnSurface, surfaceContainer, 4.5)
    safeOnSurface = ensureContrast(safeOnSurface, surfaceContainerHigh, 4.5)
    safeOnSurface = ensureContrast(safeOnSurface, surfaceContainerHighest, 4.5)

    var safeOnSurfaceVariant = ensureContrast(onSurfaceVariant, surface, 4.5)
    safeOnSurfaceVariant = ensureContrast(safeOnSurfaceVariant, surfaceContainerLow, 4.5)
    safeOnSurfaceVariant = ensureContrast(safeOnSurfaceVariant, surfaceContainer, 4.5)
    safeOnSurfaceVariant = ensureContrast(safeOnSurfaceVariant, surfaceContainerHigh, 4.5)
    safeOnSurfaceVariant = ensureContrast(safeOnSurfaceVariant, surfaceContainerHighest, 4.5)
    safeOnSurfaceVariant = ensureContrast(safeOnSurfaceVariant, surfaceVariant, 4.5)

    return copy(
        onPrimary = ensureContrast(onPrimary, primary, 4.5),
        onPrimaryContainer = ensureContrast(onPrimaryContainer, primaryContainer, 4.5),
        onSecondary = ensureContrast(onSecondary, secondary, 4.5),
        onSecondaryContainer = ensureContrast(onSecondaryContainer, secondaryContainer, 4.5),
        onTertiary = ensureContrast(onTertiary, tertiary, 4.5),
        onTertiaryContainer = ensureContrast(onTertiaryContainer, tertiaryContainer, 4.5),
        onError = ensureContrast(onError, error, 4.5),
        onErrorContainer = ensureContrast(onErrorContainer, errorContainer, 4.5),
        onBackground = ensureContrast(onBackground, background, 4.5),
        onSurface = safeOnSurface,
        onSurfaceVariant = safeOnSurfaceVariant,
        inverseOnSurface = ensureContrast(inverseOnSurface, inverseSurface, 4.5),
        inversePrimary = ensureContrast(inversePrimary, inverseSurface, 4.5),
        outline = ensureContrast(outline, surface, if (darkTheme) 3.0 else 3.0)
    )
}

private val LightErrorColor = Color(0xFFBA1A1A)
private val LightOnErrorColor = Color(0xFFFFFFFF)
private val LightErrorContainerColor = Color(0xFFFFDAD6)
private val LightOnErrorContainerColor = Color(0xFF410002)

private val DarkErrorColor = Color(0xFFFFB4AB)
private val DarkOnErrorColor = Color(0xFF690005)
private val DarkErrorContainerColor = Color(0xFF93000A)
private val DarkOnErrorContainerColor = Color(0xFFFFDAD6)

// 0. Signature Lime (Default)
private val SignatureLimeLightScheme = lightColorScheme(
    primary = Color(0xFFB8F229),
    onPrimary = Color(0xFF141F0D),
    primaryContainer = Color(0xFFE9F9C6),
    onPrimaryContainer = Color(0xFF141F0D),
    secondary = Color(0xFF3B6300),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEFF4E8),
    onSecondaryContainer = Color(0xFF141F0D),
    tertiary = Color(0xFF1E7E34),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD8E2CA),
    onTertiaryContainer = Color(0xFF141F0D),
    background = Color(0xFFF7F9F4),
    onBackground = Color(0xFF141F0D),
    surface = Color(0xFFF7F9F4),
    onSurface = Color(0xFF141F0D),
    surfaceVariant = Color(0xFFEFF4E8),
    onSurfaceVariant = Color(0xFF4A5A3E),
    surfaceDim = Color(0xFFD8E2CA),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F6EE),
    surfaceContainer = Color(0xFFEFF4E8),
    surfaceContainerHigh = Color(0xFFE6ECDD),
    surfaceContainerHighest = Color(0xFFD8E2CA),
    outline = Color(0xFF4A5A3E),
    outlineVariant = Color(0xFFD8E2CA),
    inverseSurface = Color(0xFF151C10),
    inverseOnSurface = Color(0xFFF1F6EA),
    inversePrimary = Color(0xFFC3FF38),
    scrim = Color(0xFF000000),
    error = Color(0xFFC62828),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val SignatureLimeDarkScheme = darkColorScheme(
    primary = Color(0xFFC3FF38),
    onPrimary = Color(0xFF0D110A),
    primaryContainer = Color(0xFF253614),
    onPrimaryContainer = Color(0xFFC3FF38),
    secondary = Color(0xFFD2FF66),
    onSecondary = Color(0xFF0D110A),
    secondaryContainer = Color(0xFF1F2918),
    onSecondaryContainer = Color(0xFFF1F6EA),
    tertiary = Color(0xFF5CE07B),
    onTertiary = Color(0xFF0D110A),
    tertiaryContainer = Color(0xFF1F2918),
    onTertiaryContainer = Color(0xFF5CE07B),
    background = Color(0xFF0D110A),
    onBackground = Color(0xFFF1F6EA),
    surface = Color(0xFF0D110A),
    onSurface = Color(0xFFF1F6EA),
    surfaceVariant = Color(0xFF1F2918),
    onSurfaceVariant = Color(0xFF9DB08E),
    surfaceDim = Color(0xFF0D110A),
    surfaceBright = Color(0xFF2C3B22),
    surfaceContainerLowest = Color(0xFF0D110A),
    surfaceContainerLow = Color(0xFF151C10),
    surfaceContainer = Color(0xFF151C10),
    surfaceContainerHigh = Color(0xFF1F2918),
    surfaceContainerHighest = Color(0xFF2C3B22),
    outline = Color(0xFF9DB08E),
    outlineVariant = Color(0xFF2C3B22),
    inverseSurface = Color(0xFFF7F9F4),
    inverseOnSurface = Color(0xFF141F0D),
    inversePrimary = Color(0xFF3B6300),
    scrim = Color(0xFF000000),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF0D110A),
    errorContainer = Color(0xFF4D1A12),
    onErrorContainer = Color(0xFFFFDAD6)
)

internal val SignatureLimeBlackScheme = darkColorScheme(
    primary = Color(0xFFC3FF38),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF1A240E),
    onPrimaryContainer = Color(0xFFC3FF38),
    secondary = Color(0xFFD2FF66),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFF141414),
    onSecondaryContainer = Color(0xFFF5F5F5),
    tertiary = Color(0xFF5CE07B),
    onTertiary = Color(0xFF000000),
    tertiaryContainer = Color(0xFF141414),
    onTertiaryContainer = Color(0xFF5CE07B),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF5F5F5),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF5F5F5),
    surfaceVariant = Color(0xFF141414),
    onSurfaceVariant = Color(0xFFA3A3A3),
    surfaceDim = Color(0xFF000000),
    surfaceBright = Color(0xFF262626),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0A0A0A),
    surfaceContainer = Color(0xFF0A0A0A),
    surfaceContainerHigh = Color(0xFF141414),
    surfaceContainerHighest = Color(0xFF262626),
    outline = Color(0xFFA3A3A3),
    outlineVariant = Color(0xFF262626),
    inverseSurface = Color(0xFFF5F5F5),
    inverseOnSurface = Color(0xFF000000),
    inversePrimary = Color(0xFF3B6300),
    scrim = Color(0xFF000000),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF000000),
    errorContainer = Color(0xFF4D1A12),
    onErrorContainer = Color(0xFFFFDAD6)
)

// 1. Emerald Mint
private val EmeraldLightScheme = lightColorScheme(
    primary = Color(0xFF0B6E4F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA7F3D0),
    onPrimaryContainer = Color(0xFF002116),
    secondary = Color(0xFF436457),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFC5EADB),
    onSecondaryContainer = Color(0xFF002017),
    tertiary = Color(0xFF396374),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBCE8FC),
    onTertiaryContainer = Color(0xFF001F2A),
    background = Color(0xFFF6FAF7),
    onBackground = Color(0xFF171D1A),
    surface = Color(0xFFF6FAF7),
    onSurface = Color(0xFF171D1A),
    surfaceVariant = Color(0xFFDAE5DF),
    onSurfaceVariant = Color(0xFF3F4944),
    surfaceDim = Color(0xFFD6DBD7),
    surfaceBright = Color(0xFFF6FAF7),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F5F2),
    surfaceContainer = Color(0xFFEAEFEC),
    surfaceContainerHigh = Color(0xFFE4EAE6),
    surfaceContainerHighest = Color(0xFFDFE4E0),
    outline = Color(0xFF6F7974),
    outlineVariant = Color(0xFFBEC9C3),
    inverseSurface = Color(0xFF2C322E),
    inverseOnSurface = Color(0xFFEDF2EE),
    inversePrimary = Color(0xFF7BE0B8),
    scrim = Color(0xFF000000),
    error = LightErrorColor,
    onError = LightOnErrorColor,
    errorContainer = LightErrorContainerColor,
    onErrorContainer = LightOnErrorContainerColor
)

private val EmeraldDarkScheme = darkColorScheme(
    primary = Color(0xFF7BE0B8),
    onPrimary = Color(0xFF003826),
    primaryContainer = Color(0xFF005139),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = Color(0xFFAACEBF),
    onSecondary = Color(0xFF14362A),
    secondaryContainer = Color(0xFF2B4D40),
    onSecondaryContainer = Color(0xFFC5EADB),
    tertiary = Color(0xFFA1CCE0),
    onTertiary = Color(0xFF003544),
    tertiaryContainer = Color(0xFF1F4B5C),
    onTertiaryContainer = Color(0xFFBCE8FC),
    background = Color(0xFF0F1512),
    onBackground = Color(0xFFDFE4E0),
    surface = Color(0xFF0F1512),
    onSurface = Color(0xFFDFE4E0),
    surfaceVariant = Color(0xFF3F4944),
    onSurfaceVariant = Color(0xFFBEC9C3),
    surfaceDim = Color(0xFF0F1512),
    surfaceBright = Color(0xFF343B37),
    surfaceContainerLowest = Color(0xFF0A0F0D),
    surfaceContainerLow = Color(0xFF171D1A),
    surfaceContainer = Color(0xFF1B211E),
    surfaceContainerHigh = Color(0xFF252C28),
    surfaceContainerHighest = Color(0xFF303733),
    outline = Color(0xFF89938D),
    outlineVariant = Color(0xFF3F4944),
    inverseSurface = Color(0xFFDFE4E0),
    inverseOnSurface = Color(0xFF2C322E),
    inversePrimary = Color(0xFF0B6E4F),
    scrim = Color(0xFF000000),
    error = DarkErrorColor,
    onError = DarkOnErrorColor,
    errorContainer = DarkErrorContainerColor,
    onErrorContainer = DarkOnErrorContainerColor
)

// 2. Ocean Slate
private val OceanLightScheme = lightColorScheme(
    primary = Color(0xFF0B5D8E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC6E7FF),
    onPrimaryContainer = Color(0xFF001E30),
    secondary = Color(0xFF4F606E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD2E5F5),
    onSecondaryContainer = Color(0xFF0B1D29),
    tertiary = Color(0xFF63597C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE9DDFF),
    onTertiaryContainer = Color(0xFF1F1635),
    background = Color(0xFFF5F9FC),
    onBackground = Color(0xFF171C20),
    surface = Color(0xFFF5F9FC),
    onSurface = Color(0xFF171C20),
    surfaceVariant = Color(0xFFDDE3EA),
    onSurfaceVariant = Color(0xFF41484D),
    surfaceDim = Color(0xFFD6DAE0),
    surfaceBright = Color(0xFFF5F9FC),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFF4F8),
    surfaceContainer = Color(0xFFE9EEF2),
    surfaceContainerHigh = Color(0xFFE3E8ED),
    surfaceContainerHighest = Color(0xFFDEE3E7),
    outline = Color(0xFF71787E),
    outlineVariant = Color(0xFFC1C7CE),
    inverseSurface = Color(0xFF2C3135),
    inverseOnSurface = Color(0xFFEDF1F5),
    inversePrimary = Color(0xFF88CEFF),
    scrim = Color(0xFF000000),
    error = LightErrorColor,
    onError = LightOnErrorColor,
    errorContainer = LightErrorContainerColor,
    onErrorContainer = LightOnErrorContainerColor
)

private val OceanDarkScheme = darkColorScheme(
    primary = Color(0xFF88CEFF),
    onPrimary = Color(0xFF003450),
    primaryContainer = Color(0xFF004B72),
    onPrimaryContainer = Color(0xFFC6E7FF),
    secondary = Color(0xFFB6C9D8),
    onSecondary = Color(0xFF21323F),
    secondaryContainer = Color(0xFF384956),
    onSecondaryContainer = Color(0xFFD2E5F5),
    tertiary = Color(0xFFCDC0E9),
    onTertiary = Color(0xFF342B4B),
    tertiaryContainer = Color(0xFF4B4263),
    onTertiaryContainer = Color(0xFFE9DDFF),
    background = Color(0xFF0F1418),
    onBackground = Color(0xFFDEE3E7),
    surface = Color(0xFF0F1418),
    onSurface = Color(0xFFDEE3E7),
    surfaceVariant = Color(0xFF41484D),
    onSurfaceVariant = Color(0xFFC1C7CE),
    surfaceDim = Color(0xFF0F1418),
    surfaceBright = Color(0xFF353A3E),
    surfaceContainerLowest = Color(0xFF0A0F13),
    surfaceContainerLow = Color(0xFF171C20),
    surfaceContainer = Color(0xFF1B2025),
    surfaceContainerHigh = Color(0xFF262B2F),
    surfaceContainerHighest = Color(0xFF31363A),
    outline = Color(0xFF8B9198),
    outlineVariant = Color(0xFF41484D),
    inverseSurface = Color(0xFFDEE3E7),
    inverseOnSurface = Color(0xFF2C3135),
    inversePrimary = Color(0xFF0B5D8E),
    scrim = Color(0xFF000000),
    error = DarkErrorColor,
    onError = DarkOnErrorColor,
    errorContainer = DarkErrorContainerColor,
    onErrorContainer = DarkOnErrorContainerColor
)

// 3. Warm Terracotta
private val TerracottaLightScheme = lightColorScheme(
    primary = Color(0xFFB44B27),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBCE),
    onPrimaryContainer = Color(0xFF3B0E00),
    secondary = Color(0xFF77574B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDBCE),
    onSecondaryContainer = Color(0xFF2C160C),
    tertiary = Color(0xFF6A5E2F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF3E2A7),
    onTertiaryContainer = Color(0xFF221B00),
    background = Color(0xFFFFF8F5),
    onBackground = Color(0xFF231916),
    surface = Color(0xFFFFF8F5),
    onSurface = Color(0xFF231916),
    surfaceVariant = Color(0xFFF4DDD5),
    onSurfaceVariant = Color(0xFF53433E),
    surfaceDim = Color(0xFFE8D7D1),
    surfaceBright = Color(0xFFFFF8F5),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCF1EC),
    surfaceContainer = Color(0xFFF6EBE6),
    surfaceContainerHigh = Color(0xFFF0E5E0),
    surfaceContainerHighest = Color(0xFFEADFD9),
    outline = Color(0xFF85736D),
    outlineVariant = Color(0xFFD8C2BA),
    inverseSurface = Color(0xFF392E2A),
    inverseOnSurface = Color(0xFFFFEDE7),
    inversePrimary = Color(0xFFFFB59A),
    scrim = Color(0xFF000000),
    error = LightErrorColor,
    onError = LightOnErrorColor,
    errorContainer = LightErrorContainerColor,
    onErrorContainer = LightOnErrorContainerColor
)

private val TerracottaDarkScheme = darkColorScheme(
    primary = Color(0xFFFFB59A),
    onPrimary = Color(0xFF601B02),
    primaryContainer = Color(0xFF8C3213),
    onPrimaryContainer = Color(0xFFFFDBCE),
    secondary = Color(0xFFE7BDB0),
    onSecondary = Color(0xFF442A20),
    secondaryContainer = Color(0xFF5D4035),
    onSecondaryContainer = Color(0xFFFFDBCE),
    tertiary = Color(0xFFD6C68D),
    onTertiary = Color(0xFF393005),
    tertiaryContainer = Color(0xFF51461A),
    onTertiaryContainer = Color(0xFFF3E2A7),
    background = Color(0xFF1A110E),
    onBackground = Color(0xFFF0DFD9),
    surface = Color(0xFF1A110E),
    onSurface = Color(0xFFF0DFD9),
    surfaceVariant = Color(0xFF53433E),
    onSurfaceVariant = Color(0xFFD8C2BA),
    surfaceDim = Color(0xFF1A110E),
    surfaceBright = Color(0xFF423733),
    surfaceContainerLowest = Color(0xFF140C0A),
    surfaceContainerLow = Color(0xFF231916),
    surfaceContainer = Color(0xFF271D1A),
    surfaceContainerHigh = Color(0xFF322824),
    surfaceContainerHighest = Color(0xFF3D322E),
    outline = Color(0xFFA08C85),
    outlineVariant = Color(0xFF53433E),
    inverseSurface = Color(0xFFF0DFD9),
    inverseOnSurface = Color(0xFF392E2A),
    inversePrimary = Color(0xFFB44B27),
    scrim = Color(0xFF000000),
    error = DarkErrorColor,
    onError = DarkOnErrorColor,
    errorContainer = DarkErrorContainerColor,
    onErrorContainer = DarkOnErrorContainerColor
)

// 4. Royal Plum
private val PlumLightScheme = lightColorScheme(
    primary = Color(0xFF6B3FA0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEBD9FF),
    onPrimaryContainer = Color(0xFF260058),
    secondary = Color(0xFF645B70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEBDDF8),
    onSecondaryContainer = Color(0xFF20182B),
    tertiary = Color(0xFF7F525D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9E1),
    onTertiaryContainer = Color(0xFF32101B),
    background = Color(0xFFFCF8FF),
    onBackground = Color(0xFF1D1B20),
    surface = Color(0xFFFCF8FF),
    onSurface = Color(0xFF1D1B20),
    surfaceVariant = Color(0xFFE8E0EB),
    onSurfaceVariant = Color(0xFF4A454E),
    surfaceDim = Color(0xFFDCD6E0),
    surfaceBright = Color(0xFFFCF8FF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F1FA),
    surfaceContainer = Color(0xFFF0EBF4),
    surfaceContainerHigh = Color(0xFFEBE5EF),
    surfaceContainerHighest = Color(0xFFE5E0E9),
    outline = Color(0xFF7B757F),
    outlineVariant = Color(0xFFCCC4CF),
    inverseSurface = Color(0xFF322F35),
    inverseOnSurface = Color(0xFFF5EFF7),
    inversePrimary = Color(0xFFD4B5FF),
    scrim = Color(0xFF000000),
    error = LightErrorColor,
    onError = LightOnErrorColor,
    errorContainer = LightErrorContainerColor,
    onErrorContainer = LightOnErrorContainerColor
)

private val PlumDarkScheme = darkColorScheme(
    primary = Color(0xFFD4B5FF),
    onPrimary = Color(0xFF3E1072),
    primaryContainer = Color(0xFF552789),
    onPrimaryContainer = Color(0xFFEBD9FF),
    secondary = Color(0xFFCFC2DC),
    onSecondary = Color(0xFF352D41),
    secondaryContainer = Color(0xFF4C4358),
    onSecondaryContainer = Color(0xFFEBDDF8),
    tertiary = Color(0xFFF2B7C5),
    onTertiary = Color(0xFF4B252F),
    tertiaryContainer = Color(0xFF653B46),
    onTertiaryContainer = Color(0xFFFFD9E1),
    background = Color(0xFF141218),
    onBackground = Color(0xFFE6E1E9),
    surface = Color(0xFF141218),
    onSurface = Color(0xFFE6E1E9),
    surfaceVariant = Color(0xFF4A454E),
    onSurfaceVariant = Color(0xFFCCC4CF),
    surfaceDim = Color(0xFF141218),
    surfaceBright = Color(0xFF3B383E),
    surfaceContainerLowest = Color(0xFF0F0D13),
    surfaceContainerLow = Color(0xFF1D1B20),
    surfaceContainer = Color(0xFF211F26),
    surfaceContainerHigh = Color(0xFF2B2930),
    surfaceContainerHighest = Color(0xFF36343B),
    outline = Color(0xFF958E99),
    outlineVariant = Color(0xFF4A454E),
    inverseSurface = Color(0xFFE6E1E9),
    inverseOnSurface = Color(0xFF322F35),
    inversePrimary = Color(0xFF6B3FA0),
    scrim = Color(0xFF000000),
    error = DarkErrorColor,
    onError = DarkOnErrorColor,
    errorContainer = DarkErrorContainerColor,
    onErrorContainer = DarkOnErrorContainerColor
)

fun paletteColorScheme(palette: AccentPalette, darkTheme: Boolean): ColorScheme {
    if (palette == AccentPalette.SIGNATURE_LIME) {
        return if (darkTheme) SignatureLimeDarkScheme else SignatureLimeLightScheme
    }
    return customSeedColorScheme(
        primarySeedHex = palette.seedHex,
        secondarySeedHex = palette.secondaryHex,
        tertiarySeedHex = palette.tertiaryHex,
        darkTheme = darkTheme
    )
}

fun customSeedColorScheme(
    primarySeedHex: Long,
    secondarySeedHex: Long,
    tertiarySeedHex: Long,
    darkTheme: Boolean
): ColorScheme {
    fun hslShift(argb: Int, targetLightness: Float, saturationScale: Float = 1f): Color {
        val hsl = FloatArray(3)
        androidx.core.graphics.ColorUtils.colorToHSL(argb, hsl)
        hsl[1] = (hsl[1] * saturationScale).coerceIn(0f, 1f)
        hsl[2] = targetLightness.coerceIn(0.03f, 0.98f)
        return Color(androidx.core.graphics.ColorUtils.HSLToColor(hsl))
    }

    val pInt = Color(primarySeedHex).toArgbCompat()
    val sInt = Color(secondarySeedHex).toArgbCompat()
    val tInt = Color(tertiarySeedHex).toArgbCompat()

    val raw = if (darkTheme) {
        darkColorScheme(
            primary = hslShift(pInt, 0.72f, 0.92f),
            onPrimary = hslShift(pInt, 0.16f, 0.95f),
            primaryContainer = hslShift(pInt, 0.27f, 0.90f),
            onPrimaryContainer = hslShift(pInt, 0.91f, 0.85f),
            secondary = hslShift(sInt, 0.74f, 0.70f),
            onSecondary = hslShift(sInt, 0.18f, 0.75f),
            secondaryContainer = hslShift(sInt, 0.28f, 0.65f),
            onSecondaryContainer = hslShift(sInt, 0.91f, 0.65f),
            tertiary = hslShift(tInt, 0.75f, 0.78f),
            onTertiary = hslShift(tInt, 0.18f, 0.80f),
            tertiaryContainer = hslShift(tInt, 0.28f, 0.72f),
            onTertiaryContainer = hslShift(tInt, 0.91f, 0.72f),
            background = hslShift(pInt, 0.08f, 0.18f),
            onBackground = Color(0xFFE3E5E3),
            surface = hslShift(pInt, 0.08f, 0.18f),
            onSurface = Color(0xFFE3E5E3),
            surfaceVariant = hslShift(sInt, 0.26f, 0.22f),
            onSurfaceVariant = Color(0xFFC2C9C4),
            surfaceDim = hslShift(pInt, 0.08f, 0.18f),
            surfaceBright = hslShift(pInt, 0.24f, 0.18f),
            surfaceContainerLowest = hslShift(pInt, 0.05f, 0.15f),
            surfaceContainerLow = hslShift(pInt, 0.11f, 0.18f),
            surfaceContainer = hslShift(pInt, 0.14f, 0.18f),
            surfaceContainerHigh = hslShift(pInt, 0.18f, 0.18f),
            surfaceContainerHighest = hslShift(pInt, 0.22f, 0.18f),
            outline = Color(0xFF8C938E),
            outlineVariant = hslShift(sInt, 0.28f, 0.22f),
            inverseSurface = Color(0xFFE3E5E3),
            inverseOnSurface = hslShift(pInt, 0.18f, 0.16f),
            inversePrimary = hslShift(pInt, 0.36f, 0.95f),
            scrim = Color(0xFF000000),
            error = DarkErrorColor,
            onError = DarkOnErrorColor,
            errorContainer = DarkErrorContainerColor,
            onErrorContainer = DarkOnErrorContainerColor
        )
    } else {
        lightColorScheme(
            primary = hslShift(pInt, 0.36f, 1.0f),
            onPrimary = Color.White,
            primaryContainer = hslShift(pInt, 0.87f, 0.85f),
            onPrimaryContainer = hslShift(pInt, 0.12f, 0.95f),
            secondary = hslShift(sInt, 0.38f, 0.75f),
            onSecondary = Color.White,
            secondaryContainer = hslShift(sInt, 0.88f, 0.68f),
            onSecondaryContainer = hslShift(sInt, 0.14f, 0.78f),
            tertiary = hslShift(tInt, 0.38f, 0.80f),
            onTertiary = Color.White,
            tertiaryContainer = hslShift(tInt, 0.88f, 0.75f),
            onTertiaryContainer = hslShift(tInt, 0.14f, 0.82f),
            background = hslShift(pInt, 0.975f, 0.25f),
            onBackground = Color(0xFF171C19),
            surface = hslShift(pInt, 0.975f, 0.25f),
            onSurface = Color(0xFF171C19),
            surfaceVariant = hslShift(sInt, 0.88f, 0.22f),
            onSurfaceVariant = Color(0xFF404944),
            surfaceDim = hslShift(pInt, 0.86f, 0.22f),
            surfaceBright = hslShift(pInt, 0.975f, 0.25f),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = hslShift(pInt, 0.955f, 0.22f),
            surfaceContainer = hslShift(pInt, 0.935f, 0.22f),
            surfaceContainerHigh = hslShift(pInt, 0.915f, 0.22f),
            surfaceContainerHighest = hslShift(pInt, 0.895f, 0.22f),
            outline = Color(0xFF6F7974),
            outlineVariant = hslShift(sInt, 0.78f, 0.22f),
            inverseSurface = hslShift(pInt, 0.18f, 0.16f),
            inverseOnSurface = Color(0xFFF0F2F0),
            inversePrimary = hslShift(pInt, 0.72f, 0.92f),
            scrim = Color(0xFF000000),
            error = LightErrorColor,
            onError = LightOnErrorColor,
            errorContainer = LightErrorContainerColor,
            onErrorContainer = LightOnErrorContainerColor
        )
    }
    return raw.ensureAccessibleContrast(darkTheme)
}

private fun Color.toArgbCompat(): Int {
    val a = (alpha * 255f).toInt().coerceIn(0, 255)
    val r = (red * 255f).toInt().coerceIn(0, 255)
    val g = (green * 255f).toInt().coerceIn(0, 255)
    val b = (blue * 255f).toInt().coerceIn(0, 255)
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}

fun ColorScheme.withAmoledBlack(): ColorScheme = copy(
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    surfaceDim = Color(0xFF000000),
    surfaceBright = Color(0xFF262626),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0A0A0A),
    surfaceContainer = Color(0xFF0A0A0A),
    surfaceContainerHigh = Color(0xFF141414),
    surfaceContainerHighest = Color(0xFF262626),
    outlineVariant = Color(0xFF262626),
    onBackground = Color(0xFFF5F5F5),
    onSurface = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFFA3A3A3),
    onPrimary = Color(0xFF000000)
).ensureAccessibleContrast(darkTheme = true)

private fun Color.transformHsl(
    hueOffsetDeg: Float = 0f,
    satMultiplier: Float = 1f,
    lightnessOffset: Float = 0f
): Color {
    val hsl = FloatArray(3)
    rgbToHsl(toArgbCompat(), hsl)
    hsl[0] = ((hsl[0] + hueOffsetDeg) % 360f + 360f) % 360f
    hsl[1] = (hsl[1] * satMultiplier).coerceIn(0f, 1f)
    hsl[2] = (hsl[2] + lightnessOffset).coerceIn(0.03f, 0.98f)
    return Color(hslToRgb(hsl))
}

/**
 * Generates Material You tonal palette variations from any base ColorScheme
 * (dynamic wallpaper scheme or seed palette) while keeping wallpaper sync intact
 * and guaranteeing WCAG 2.1 contrast across all roles.
 */
fun ColorScheme.applyPaletteStyle(style: PaletteStyle, darkTheme: Boolean): ColorScheme {
    val transformed = when (style) {
        PaletteStyle.TONAL_SPOT -> this
        PaletteStyle.EXPRESSIVE -> copy(
            primary = primary.transformHsl(satMultiplier = 1.18f),
            primaryContainer = primaryContainer.transformHsl(satMultiplier = 1.25f),
            secondary = secondary.transformHsl(hueOffsetDeg = 20f, satMultiplier = 1.25f),
            secondaryContainer = secondaryContainer.transformHsl(hueOffsetDeg = 20f, satMultiplier = 1.3f),
            tertiary = tertiary.transformHsl(hueOffsetDeg = 55f, satMultiplier = 1.35f),
            tertiaryContainer = tertiaryContainer.transformHsl(hueOffsetDeg = 55f, satMultiplier = 1.35f),
            surfaceContainerLow = surfaceContainerLow.transformHsl(hueOffsetDeg = 12f, satMultiplier = 1.15f),
            surfaceContainer = surfaceContainer.transformHsl(hueOffsetDeg = 12f, satMultiplier = 1.15f),
            surfaceContainerHigh = surfaceContainerHigh.transformHsl(hueOffsetDeg = 12f, satMultiplier = 1.2f),
            inversePrimary = inversePrimary.transformHsl(satMultiplier = 1.18f)
        )
        PaletteStyle.VIBRANT -> copy(
            primary = primary.transformHsl(satMultiplier = 1.45f),
            primaryContainer = primaryContainer.transformHsl(satMultiplier = 1.45f),
            secondary = secondary.transformHsl(satMultiplier = 1.45f),
            secondaryContainer = secondaryContainer.transformHsl(satMultiplier = 1.45f),
            tertiary = tertiary.transformHsl(satMultiplier = 1.45f),
            tertiaryContainer = tertiaryContainer.transformHsl(satMultiplier = 1.45f),
            surfaceContainerLow = surfaceContainerLow.transformHsl(satMultiplier = 1.3f),
            surfaceContainer = surfaceContainer.transformHsl(satMultiplier = 1.35f),
            surfaceContainerHigh = surfaceContainerHigh.transformHsl(satMultiplier = 1.35f),
            inversePrimary = inversePrimary.transformHsl(satMultiplier = 1.45f)
        )
        PaletteStyle.FIDELITY -> copy(
            primary = primary.transformHsl(satMultiplier = 1.28f, lightnessOffset = if (darkTheme) 0.04f else -0.06f),
            primaryContainer = primaryContainer.transformHsl(satMultiplier = 1.3f, lightnessOffset = if (darkTheme) -0.03f else -0.04f),
            secondary = secondary.transformHsl(satMultiplier = 1.15f),
            tertiary = tertiary.transformHsl(satMultiplier = 1.2f),
            background = background.transformHsl(satMultiplier = 0.5f),
            surface = surface.transformHsl(satMultiplier = 0.5f),
            inversePrimary = inversePrimary.transformHsl(satMultiplier = 1.28f)
        )
        PaletteStyle.MONOCHROME -> copy(
            primary = primary.transformHsl(satMultiplier = 0f),
            onPrimary = onPrimary.transformHsl(satMultiplier = 0f),
            primaryContainer = primaryContainer.transformHsl(satMultiplier = 0f),
            onPrimaryContainer = onPrimaryContainer.transformHsl(satMultiplier = 0f),
            secondary = secondary.transformHsl(satMultiplier = 0f),
            onSecondary = onSecondary.transformHsl(satMultiplier = 0f),
            secondaryContainer = secondaryContainer.transformHsl(satMultiplier = 0f),
            onSecondaryContainer = onSecondaryContainer.transformHsl(satMultiplier = 0f),
            tertiary = tertiary.transformHsl(satMultiplier = 0f),
            onTertiary = onTertiary.transformHsl(satMultiplier = 0f),
            tertiaryContainer = tertiaryContainer.transformHsl(satMultiplier = 0f),
            onTertiaryContainer = onTertiaryContainer.transformHsl(satMultiplier = 0f),
            background = background.transformHsl(satMultiplier = 0f),
            onBackground = onBackground.transformHsl(satMultiplier = 0f),
            surface = surface.transformHsl(satMultiplier = 0f),
            onSurface = onSurface.transformHsl(satMultiplier = 0f),
            surfaceVariant = surfaceVariant.transformHsl(satMultiplier = 0f),
            onSurfaceVariant = onSurfaceVariant.transformHsl(satMultiplier = 0f),
            surfaceDim = surfaceDim.transformHsl(satMultiplier = 0f),
            surfaceBright = surfaceBright.transformHsl(satMultiplier = 0f),
            surfaceContainerLowest = surfaceContainerLowest.transformHsl(satMultiplier = 0f),
            surfaceContainerLow = surfaceContainerLow.transformHsl(satMultiplier = 0f),
            surfaceContainer = surfaceContainer.transformHsl(satMultiplier = 0f),
            surfaceContainerHigh = surfaceContainerHigh.transformHsl(satMultiplier = 0f),
            surfaceContainerHighest = surfaceContainerHighest.transformHsl(satMultiplier = 0f),
            outline = outline.transformHsl(satMultiplier = 0f),
            outlineVariant = outlineVariant.transformHsl(satMultiplier = 0f),
            inverseSurface = inverseSurface.transformHsl(satMultiplier = 0f),
            inverseOnSurface = inverseOnSurface.transformHsl(satMultiplier = 0f),
            inversePrimary = inversePrimary.transformHsl(satMultiplier = 0f)
        )
    }
    return transformed.ensureAccessibleContrast(darkTheme)
}
