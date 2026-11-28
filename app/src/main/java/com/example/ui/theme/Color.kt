package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.domain.model.AccentPalette
import com.example.domain.model.Category
import com.example.domain.model.PaletteStyle
import com.example.domain.model.TransactionType
import kotlin.math.abs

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
    income = Color(0xFF0C7C59),
    onIncome = Color.White,
    incomeContainer = Color(0xFFD5F5E7),
    onIncomeContainer = Color(0xFF043A28),
    expense = Color(0xFFC84630),
    onExpense = Color.White,
    expenseContainer = Color(0xFFFFE0DA),
    onExpenseContainer = Color(0xFF4A1208),
    savings = Color(0xFF0D639B),
    onSavings = Color.White,
    savingsContainer = Color(0xFFD6EEFF),
    onSavingsContainer = Color(0xFF052E4A),
    warning = Color(0xFFD97706)
)

val DarkFinanceColors = FinanceSemanticColors(
    income = Color(0xFF6CE5B6),
    onIncome = Color(0xFF003826),
    incomeContainer = Color(0xFF0A3D2C),
    onIncomeContainer = Color(0xFFBDF7DF),
    expense = Color(0xFFFF8F7A),
    onExpense = Color(0xFF4A1208),
    expenseContainer = Color(0xFF4D1A12),
    onExpenseContainer = Color(0xFFFFD8D0),
    savings = Color(0xFF7AC9FF),
    onSavings = Color(0xFF052E4A),
    savingsContainer = Color(0xFF0B3452),
    onSavingsContainer = Color(0xFFCDEAFF),
    warning = Color(0xFFFBBF24)
)

val LocalFinanceColors = staticCompositionLocalOf { LightFinanceColors }
val LocalHarmonizeCategoryColors = staticCompositionLocalOf { false }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

fun harmonizedFinanceColors(colorScheme: ColorScheme): FinanceSemanticColors =
    FinanceSemanticColors(
        income = colorScheme.primary,
        onIncome = colorScheme.onPrimary,
        incomeContainer = colorScheme.primaryContainer,
        onIncomeContainer = colorScheme.onPrimaryContainer,
        expense = colorScheme.tertiary,
        onExpense = colorScheme.onTertiary,
        expenseContainer = colorScheme.tertiaryContainer,
        onExpenseContainer = colorScheme.onTertiaryContainer,
        savings = colorScheme.secondary,
        onSavings = colorScheme.onSecondary,
        savingsContainer = colorScheme.secondaryContainer,
        onSavingsContainer = colorScheme.onSecondaryContainer,
        warning = colorScheme.secondary
    )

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

// 1. Emerald Mint (Default)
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
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F5F2),
    surfaceContainer = Color(0xFFEAEFEC),
    surfaceContainerHigh = Color(0xFFE4EAE6),
    surfaceContainerHighest = Color(0xFFDFE4E0),
    outline = Color(0xFF6F7974),
    outlineVariant = Color(0xFFBEC9C3),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF)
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
    surfaceContainerLowest = Color(0xFF0A0F0D),
    surfaceContainerLow = Color(0xFF171D1A),
    surfaceContainer = Color(0xFF1B211E),
    surfaceContainerHigh = Color(0xFF252C28),
    surfaceContainerHighest = Color(0xFF303733),
    outline = Color(0xFF89938D),
    outlineVariant = Color(0xFF3F4944),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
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
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFF4F8),
    surfaceContainer = Color(0xFFE9EEF2),
    surfaceContainerHigh = Color(0xFFE3E8ED),
    surfaceContainerHighest = Color(0xFFDEE3E7),
    outline = Color(0xFF71787E),
    outlineVariant = Color(0xFFC1C7CE)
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
    surfaceContainerLowest = Color(0xFF0A0F13),
    surfaceContainerLow = Color(0xFF171C20),
    surfaceContainer = Color(0xFF1B2025),
    surfaceContainerHigh = Color(0xFF262B2F),
    surfaceContainerHighest = Color(0xFF31363A),
    outline = Color(0xFF8B9198),
    outlineVariant = Color(0xFF41484D)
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
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCF1EC),
    surfaceContainer = Color(0xFFF6EBE6),
    surfaceContainerHigh = Color(0xFFF0E5E0),
    surfaceContainerHighest = Color(0xFFEADFD9),
    outline = Color(0xFF85736D),
    outlineVariant = Color(0xFFD8C2BA)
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
    surfaceContainerLowest = Color(0xFF140C0A),
    surfaceContainerLow = Color(0xFF231916),
    surfaceContainer = Color(0xFF271D1A),
    surfaceContainerHigh = Color(0xFF322824),
    surfaceContainerHighest = Color(0xFF3D322E),
    outline = Color(0xFFA08C85),
    outlineVariant = Color(0xFF53433E)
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
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F1FA),
    surfaceContainer = Color(0xFFF0EBF4),
    surfaceContainerHigh = Color(0xFFEBE5EF),
    surfaceContainerHighest = Color(0xFFE5E0E9),
    outline = Color(0xFF7B757F),
    outlineVariant = Color(0xFFCCC4CF)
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
    surfaceContainerLowest = Color(0xFF0F0D13),
    surfaceContainerLow = Color(0xFF1D1B20),
    surfaceContainer = Color(0xFF211F26),
    surfaceContainerHigh = Color(0xFF2B2930),
    surfaceContainerHighest = Color(0xFF36343B),
    outline = Color(0xFF958E99),
    outlineVariant = Color(0xFF4A454E)
)

fun paletteColorScheme(palette: AccentPalette, darkTheme: Boolean): ColorScheme {
    return when (palette) {
        AccentPalette.EMERALD_MINT -> if (darkTheme) EmeraldDarkScheme else EmeraldLightScheme
        AccentPalette.OCEAN_SLATE -> if (darkTheme) OceanDarkScheme else OceanLightScheme
        AccentPalette.WARM_TERRACOTTA -> if (darkTheme) TerracottaDarkScheme else TerracottaLightScheme
        AccentPalette.ROYAL_PLUM -> if (darkTheme) PlumDarkScheme else PlumLightScheme
        else -> customSeedColorScheme(
            primarySeedHex = palette.seedHex,
            secondarySeedHex = palette.secondaryHex,
            tertiarySeedHex = palette.tertiaryHex,
            darkTheme = darkTheme
        )
    }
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

    return if (darkTheme) {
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
            surfaceContainerLowest = hslShift(pInt, 0.05f, 0.15f),
            surfaceContainerLow = hslShift(pInt, 0.11f, 0.18f),
            surfaceContainer = hslShift(pInt, 0.14f, 0.18f),
            surfaceContainerHigh = hslShift(pInt, 0.18f, 0.18f),
            surfaceContainerHighest = hslShift(pInt, 0.22f, 0.18f),
            outline = Color(0xFF8C938E),
            outlineVariant = hslShift(sInt, 0.28f, 0.22f),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005)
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
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = hslShift(pInt, 0.955f, 0.22f),
            surfaceContainer = hslShift(pInt, 0.935f, 0.22f),
            surfaceContainerHigh = hslShift(pInt, 0.915f, 0.22f),
            surfaceContainerHighest = hslShift(pInt, 0.895f, 0.22f),
            outline = Color(0xFF6F7974),
            outlineVariant = hslShift(sInt, 0.78f, 0.22f),
            error = Color(0xFFBA1A1A),
            onError = Color.White
        )
    }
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
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0B0D0C),
    surfaceContainer = Color(0xFF121514),
    surfaceContainerHigh = Color(0xFF1A1E1C),
    surfaceContainerHighest = Color(0xFF232826)
)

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
 * (dynamic wallpaper scheme or seed palette) while keeping wallpaper sync intact.
 */
fun ColorScheme.applyPaletteStyle(style: PaletteStyle, darkTheme: Boolean): ColorScheme = when (style) {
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
        surfaceContainerHigh = surfaceContainerHigh.transformHsl(hueOffsetDeg = 12f, satMultiplier = 1.2f)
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
        surfaceContainerHigh = surfaceContainerHigh.transformHsl(satMultiplier = 1.35f)
    )
    PaletteStyle.FIDELITY -> copy(
        primary = primary.transformHsl(satMultiplier = 1.28f, lightnessOffset = if (darkTheme) 0.04f else -0.06f),
        primaryContainer = primaryContainer.transformHsl(satMultiplier = 1.3f, lightnessOffset = if (darkTheme) -0.03f else -0.04f),
        secondary = secondary.transformHsl(satMultiplier = 1.15f),
        tertiary = tertiary.transformHsl(satMultiplier = 1.2f),
        background = background.transformHsl(satMultiplier = 0.5f),
        surface = surface.transformHsl(satMultiplier = 0.5f)
    )
    PaletteStyle.MONOCHROME -> copy(
        primary = primary.transformHsl(satMultiplier = 0f),
        primaryContainer = primaryContainer.transformHsl(satMultiplier = 0f),
        secondary = secondary.transformHsl(satMultiplier = 0f),
        secondaryContainer = secondaryContainer.transformHsl(satMultiplier = 0f),
        tertiary = tertiary.transformHsl(satMultiplier = 0f),
        tertiaryContainer = tertiaryContainer.transformHsl(satMultiplier = 0f),
        background = background.transformHsl(satMultiplier = 0f),
        surface = surface.transformHsl(satMultiplier = 0f),
        surfaceVariant = surfaceVariant.transformHsl(satMultiplier = 0f),
        surfaceContainerLowest = surfaceContainerLowest.transformHsl(satMultiplier = 0f),
        surfaceContainerLow = surfaceContainerLow.transformHsl(satMultiplier = 0f),
        surfaceContainer = surfaceContainer.transformHsl(satMultiplier = 0f),
        surfaceContainerHigh = surfaceContainerHigh.transformHsl(satMultiplier = 0f),
        surfaceContainerHighest = surfaceContainerHighest.transformHsl(satMultiplier = 0f)
    )
}
