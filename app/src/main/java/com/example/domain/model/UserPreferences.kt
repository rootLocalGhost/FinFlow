package com.example.domain.model

import kotlinx.serialization.Serializable
import java.util.Calendar

@Serializable
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

@Serializable
enum class GeminiModelTier(
    val modelId: String,
    val label: String,
    val tagline: String
) {
    FLASH(
        modelId = "gemini-2.5-flash",
        label = "Gemini 2.5 Flash",
        tagline = "Fast responses & efficient receipt scanning"
    ),
    PRO(
        modelId = "gemini-2.5-pro",
        label = "Gemini 2.5 Pro",
        tagline = "Deep financial reasoning & complex prompts"
    )
}

@Serializable
data class GeminiModelOption(
    val modelId: String,
    val displayName: String,
    val description: String = ""
)

val DefaultGeminiModels: List<GeminiModelOption> = listOf(
    GeminiModelOption(
        modelId = "gemini-2.5-flash",
        displayName = "Gemini 2.5 Flash",
        description = "Fast multimodal responses & tool calling"
    ),
    GeminiModelOption(
        modelId = "gemini-2.5-pro",
        displayName = "Gemini 2.5 Pro",
        description = "Deep financial reasoning & complex statement parsing"
    ),
    GeminiModelOption(
        modelId = "gemini-2.5-flash-lite",
        displayName = "Gemini 2.5 Flash-Lite",
        description = "Ultra-lightweight low-latency model"
    )
)

@Serializable
enum class BalanceCardAnimation(
    val label: String,
    val subtitle: String
) {
    NONE("Clean Satin", "Crisp satin gradient finish"),
    MESH_AURORA("Aurora Mesh", "Flowing silk ribbons & color aurora"),
    BREATHING_GLOW("Prism Wave", "Expanding luminous ripples & prism sweep"),
    INTERACTIVE_PARALLAX("3D Holo Tilt", "Depth contours & holographic sheen"),
    COUNTER_ROLL("Kinetic Flow", "Rolling balance counter & light beams")
}

enum class HomeSection(val title: String, val subtitle: String) {
    BALANCE_CARD("Hero Balance Card", "Net balance wallet card and Add Balance shortcut"),
    QUICK_METRICS("Income, Expense & Savings", "Monthly summary tiles at a glance"),
    SMART_ADVISORY("Smart Advisory & Payoff Plan", "Spending guidance and debt payoff cues"),
    MONTHLY_BUDGETS("Monthly Category Budgets", "Progress bars and limit alerts"),
    RECURRING_BILLS("Recurring Bills Card", "Monthly subscriptions and auto-log status"),
    DEBTS_SUMMARY("Debts & Balances", "Money owed to you and by you"),
    SPENDING_CHART("Spending Breakdown Chart", "Interactive category donut chart"),
    CASH_FLOW_TREND("6-Month Cash-Flow Trends", "Multi-month income, expense & savings chart"),
    RECENT_ACTIVITY("Recent Activity Feed", "Latest transactions for the selected month")
}

@Serializable
enum class BalanceCardGradientPreset(
    val label: String,
    val color1Hex: Long,
    val color2Hex: Long,
    val color3Hex: Long,
    val useThreeStops: Boolean,
    val angleDeg: Float
) {
    THEME_PRIMARY(
        label = "Material You",
        color1Hex = 0xFF0B6E4F,
        color2Hex = 0xFF2E6173,
        color3Hex = 0xFF3E6355,
        useThreeStops = false,
        angleDeg = 135f
    ),
    EMERALD_OCEAN(
        label = "Emerald Tide",
        color1Hex = 0xFF065F46,
        color2Hex = 0xFF0E7490,
        color3Hex = 0xFF1E3A8A,
        useThreeStops = true,
        angleDeg = 135f
    ),
    SUNSET_EMBER(
        label = "Sunset Ember",
        color1Hex = 0xFFB44B27,
        color2Hex = 0xFFC2410C,
        color3Hex = 0xFF7C2D12,
        useThreeStops = true,
        angleDeg = 120f
    ),
    MIDNIGHT_VIOLET(
        label = "Midnight Plum",
        color1Hex = 0xFF3B0764,
        color2Hex = 0xFF6B21A8,
        color3Hex = 0xFF1D4ED8,
        useThreeStops = true,
        angleDeg = 150f
    ),
    AURORA_TEAL(
        label = "Aurora Mint",
        color1Hex = 0xFF0F766E,
        color2Hex = 0xFF0284C7,
        color3Hex = 0xFF4F46E5,
        useThreeStops = true,
        angleDeg = 45f
    ),
    CUSTOM(
        label = "Custom Studio",
        color1Hex = 0xFF0B6E4F,
        color2Hex = 0xFF0B5D8E,
        color3Hex = 0xFF6B3FA0,
        useThreeStops = true,
        angleDeg = 135f
    )
}

@Serializable
enum class AccentPalette(
    val label: String,
    val subtitle: String,
    val seedHex: Long,
    val secondaryHex: Long,
    val tertiaryHex: Long
) {
    EMERALD_MINT(
        label = "Midnight Emerald",
        subtitle = "Crisp deep emerald finance",
        seedHex = 0xFF0B6E4F,
        secondaryHex = 0xFF3E6355,
        tertiaryHex = 0xFF2E6173
    ),
    OCEAN_SLATE(
        label = "Cobalt Slate",
        subtitle = "Sharp modern cobalt blue",
        seedHex = 0xFF0B5D8E,
        secondaryHex = 0xFF4B5E71,
        tertiaryHex = 0xFF5D547D
    ),
    WARM_TERRACOTTA(
        label = "Warm Terracotta",
        subtitle = "Sunlit clay & ember",
        seedHex = 0xFFB44B27,
        secondaryHex = 0xFF77574B,
        tertiaryHex = 0xFF6A5E2F
    ),
    ROYAL_PLUM(
        label = "Royal Plum",
        subtitle = "Velvet amethyst dusk",
        seedHex = 0xFF6B3FA0,
        secondaryHex = 0xFF645B70,
        tertiaryHex = 0xFF7F525D
    )
}

@Serializable
enum class AppFontStyle(
    val label: String,
    val tagline: String,
    val specimen: String
) {
    SPACE_GROTESK(
        label = "Space Grotesk",
        tagline = "Geometric precision · Default universal typeface",
        specimen = "৳ 48,250.00"
    ),
    MODERN_SANS(
        label = "Plus Jakarta Sans",
        tagline = "Clean modern humanist sans",
        specimen = "৳ 48,250.00"
    ),
    ROUNDED_EXPRESSIVE(
        label = "Nunito Rounded",
        tagline = "Soft friendly M3 Expressive feel",
        specimen = "৳ 48,250.00"
    )
}

@Serializable
enum class NotificationQuickAction(val label: String) {
    LOG_EXPENSE("Log Expense"),
    OPEN_CHAT("FinFlow Coach"),
    OPEN_DEBTS("Open Debts"),
    SNOOZE_30M("Snooze 30m")
}

@Serializable
data class CustomReminderSchedule(
    val id: String,
    val hour: Int,
    val minute: Int,
    val daysOfWeek: Set<Int> = setOf(
        Calendar.SUNDAY,
        Calendar.MONDAY,
        Calendar.TUESDAY,
        Calendar.WEDNESDAY,
        Calendar.THURSDAY,
        Calendar.FRIDAY,
        Calendar.SATURDAY
    ),
    val enabled: Boolean = true
)

@Serializable
data class CustomNotificationConfig(
    val customSchedulesEnabled: Boolean = false,
    val schedules: List<CustomReminderSchedule> = listOf(
        CustomReminderSchedule(id = "morning", hour = 9, minute = 30),
        CustomReminderSchedule(id = "afternoon", hour = 14, minute = 30),
        CustomReminderSchedule(id = "evening", hour = 20, minute = 30)
    ),
    val customTitle: String = "Check in with FinFlow",
    val customBody: String = "Did you spend or save anything recently? Tap to log your transaction.",
    val enabledActions: Set<NotificationQuickAction> = setOf(
        NotificationQuickAction.LOG_EXPENSE,
        NotificationQuickAction.SNOOZE_30M
    )
)

data class CurrencyOption(
    val symbol: String,
    val code: String,
    val name: String
)

val DefaultCurrencyOptions = listOf(
    CurrencyOption(symbol = "৳", code = "BDT", name = "Bangladeshi Taka"),
    CurrencyOption(symbol = "$", code = "USD", name = "US Dollar"),
    CurrencyOption(symbol = "€", code = "EUR", name = "Euro"),
    CurrencyOption(symbol = "£", code = "GBP", name = "British Pound"),
    CurrencyOption(symbol = "₹", code = "INR", name = "Indian Rupee"),
    CurrencyOption(symbol = "¥", code = "JPY", name = "Japanese Yen"),
    CurrencyOption(symbol = "A$", code = "AUD", name = "Australian Dollar"),
    CurrencyOption(symbol = "C$", code = "CAD", name = "Canadian Dollar")
)

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val amoledBlack: Boolean = false,
    val useDynamicColor: Boolean = true,
    val accentPalette: AccentPalette = AccentPalette.EMERALD_MINT,
    val useCustomPalette: Boolean = false,
    val customPrimaryHex: Long = 0xFF0B6E4F,
    val customSecondaryHex: Long = 0xFF3E6355,
    val customTertiaryHex: Long = 0xFF2E6173,
    val harmonizeCategoryColors: Boolean = false,
    val geminiModelTier: GeminiModelTier = GeminiModelTier.FLASH,
    val selectedGeminiModelId: String = GeminiModelTier.FLASH.modelId,
    val cachedGeminiModels: List<GeminiModelOption> = DefaultGeminiModels,
    val fontStyle: AppFontStyle = AppFontStyle.SPACE_GROTESK,
    val currencySymbol: String = "৳",
    val currencyCode: String = "BDT",
    val onboardingCompleted: Boolean = false,
    val biometricLockEnabled: Boolean = false,
    val monthlyBudgetsEnabled: Boolean = true,
    val remindersEnabled: Boolean = true,
    val reminderFrequencyPerDay: Int = 3,
    val quietHoursStartHour: Int = 23,
    val quietHoursStartMinute: Int = 0,
    val quietHoursEndHour: Int = 8,
    val quietHoursEndMinute: Int = 0,
    val customNotificationConfig: CustomNotificationConfig = CustomNotificationConfig(),
    val alertedBudgetMilestones: Set<String> = emptySet(),
    val lastSeenVersionCode: Int = 0,
    val balanceCardAnimation: BalanceCardAnimation = BalanceCardAnimation.MESH_AURORA,
    val balanceCardGradientPreset: BalanceCardGradientPreset = BalanceCardGradientPreset.THEME_PRIMARY,
    val balanceCardColor1Hex: Long = 0xFF0B6E4F,
    val balanceCardColor2Hex: Long = 0xFF0B5D8E,
    val balanceCardColor3Hex: Long = 0xFF6B3FA0,
    val balanceCardUseThreeStops: Boolean = false,
    val balanceCardAngleDeg: Float = 135f,
    val homeShowBalanceCard: Boolean = true,
    val homeShowQuickMetrics: Boolean = true,
    val homeShowSmartAdvisory: Boolean = true,
    val homeShowRecurringBills: Boolean = true,
    val homeShowDebtsSummary: Boolean = true,
    val homeShowSpendingChart: Boolean = true,
    val homeShowCashFlowTrend: Boolean = true,
    val homeShowRecentActivity: Boolean = true
) {
    val effectiveGeminiModelId: String
        get() = selectedGeminiModelId.trim().ifEmpty { geminiModelTier.modelId }

    fun isWithinQuietHours(hourOfDay: Int, minute: Int): Boolean {
        val currentMinutes = hourOfDay * 60 + minute
        val startMinutes = quietHoursStartHour * 60 + quietHoursStartMinute
        val endMinutes = quietHoursEndHour * 60 + quietHoursEndMinute
        return if (startMinutes == endMinutes) {
            false
        } else if (startMinutes < endMinutes) {
            currentMinutes in startMinutes until endMinutes
        } else {
            currentMinutes >= startMinutes || currentMinutes < endMinutes
        }
    }

    companion object {
        fun budgetMilestoneKey(yearMonth: String, categoryId: Long, thresholdPercent: Int): String =
            "$yearMonth:$categoryId:$thresholdPercent"
    }
}
