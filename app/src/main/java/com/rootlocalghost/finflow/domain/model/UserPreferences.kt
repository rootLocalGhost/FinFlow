package com.rootlocalghost.finflow.domain.model

import kotlinx.serialization.Serializable
import java.util.Calendar

@Serializable
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

@Serializable
enum class PaletteStyle(val label: String) {
    TONAL_SPOT("Tonal spot"),
    EXPRESSIVE("Expressive"),
    VIBRANT("Vibrant"),
    FIDELITY("Fidelity"),
    MONOCHROME("Monochrome")
}

@Serializable
enum class NavTabId(val label: String) {
    DASHBOARD("Home"),
    TRANSACTIONS("Ledger"),
    INCOME("Income"),
    OWED("Debts")
}

@Serializable
enum class GeminiModelTier(
    val modelId: String,
    val label: String,
    val tagline: String
) {
    FLASH(
        modelId = "gemini-flash-lite-latest",
        label = "Gemini Flash-Lite Latest",
        tagline = "Ultra-fast responses & efficient receipt scanning"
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
        modelId = "gemini-flash-lite-latest",
        displayName = "Gemini Flash-Lite Latest",
        description = "Ultra-lightweight low-latency default model"
    ),
    GeminiModelOption(
        modelId = "gemini-2.5-flash",
        displayName = "Gemini 2.5 Flash",
        description = "Fast multimodal responses & tool calling"
    ),
    GeminiModelOption(
        modelId = "gemini-2.5-pro",
        displayName = "Gemini 2.5 Pro",
        description = "Deep financial reasoning & complex statement parsing"
    )
)

@Serializable
enum class BalanceCardAnimation(
    val label: String,
    val subtitle: String
) {
    COOKIE_9("9-Sided Cookie", "Playful scalloped silhouette"),
    SOFT_BURST("Soft Burst", "Radiant expressive burst"),
    CLOVER_4("4-Leaf Clover", "Organic rounded clover"),
    FLOWER("Flower", "Symmetrical floral bloom"),
    SUNNY("Sunny", "Warm multi-ray sunburst"),
    PUFFY("Puffy", "Soft billowing cloud"),
    GEM("Gem", "Faceted expressive jewel"),
    COOKIE_6("6-Sided Cookie", "Bold hexagonal scallop")
}

enum class HomeSection(val title: String, val subtitle: String) {
    BALANCE_CARD("Hero Balance Card", "Net balance wallet card and Add Balance shortcut"),
    MONEY_STUDIO("Money Studio", "Interactive AI expense plans, pie, bars & table"),
    PINNED_STUDIO("Pinned Studio Cards", "Plans and insights pinned from Money Studio"),
    QUICK_ACTIONS("Quick Action Buttons", "Expense, Income & Savings shortcut buttons"),
    QUICK_METRICS("Income, Expense & Savings", "Monthly summary tiles at a glance"),
    SAFE_TO_SPEND("Safe-to-Spend Pulse", "Daily safe spending allowance card"),
    SAVINGS_GOALS("Savings Goals", "Targeted milestone progress cards"),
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
        label = "Signature Lime",
        color1Hex = 0xFF1F2918,
        color2Hex = 0xFF2C3B22,
        color3Hex = 0xFF3B6300,
        useThreeStops = true,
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
    SIGNATURE_LIME(
        label = "Signature Lime",
        subtitle = "Electric lime, botanical forest & pure obsidian",
        seedHex = 0xFFB8F229,
        secondaryHex = 0xFF3B6300,
        tertiaryHex = 0xFF1E7E34
    ),
    EMERALD_MINT(
        label = "Aurora Jade",
        subtitle = "Luminous jade, seafoam & cerulean",
        seedHex = 0xFF059669,
        secondaryHex = 0xFF0D9488,
        tertiaryHex = 0xFF0284C7
    ),
    OCEAN_SLATE(
        label = "Electric Cobalt",
        subtitle = "Deep sapphire, indigo & cyan glow",
        seedHex = 0xFF2563EB,
        secondaryHex = 0xFF4F46E5,
        tertiaryHex = 0xFF06B6D4
    ),
    WARM_TERRACOTTA(
        label = "Sunset Vermilion",
        subtitle = "Crimson coral, tangerine & plum",
        seedHex = 0xFFE11D48,
        secondaryHex = 0xFFF97316,
        tertiaryHex = 0xFF9333EA
    ),
    ROYAL_PLUM(
        label = "Velvet Amethyst",
        subtitle = "Royal violet, orchid & rose",
        seedHex = 0xFF7C3AED,
        secondaryHex = 0xFFA855F7,
        tertiaryHex = 0xFFEC4899
    ),
    NEON_CYBERPUNK(
        label = "Cyber Lagoon",
        subtitle = "Teal prism, emerald & electric indigo",
        seedHex = 0xFF0891B2,
        secondaryHex = 0xFF10B981,
        tertiaryHex = 0xFF6366F1
    ),
    SUNSET_GOLD(
        label = "Saffron Dusk",
        subtitle = "Warm saffron, terracotta & deep pine",
        seedHex = 0xFFD97706,
        secondaryHex = 0xFFDC2626,
        tertiaryHex = 0xFF0F766E
    ),
    ROSE_QUARTZ(
        label = "Blossom Berry",
        subtitle = "Vibrant magenta, amethyst & coral",
        seedHex = 0xFFDB2777,
        secondaryHex = 0xFF9333EA,
        tertiaryHex = 0xFFF43F5E
    ),
    FOREST_SAGE(
        label = "Midnight Graphite",
        subtitle = "Architectural slate, sky & mint",
        seedHex = 0xFF1E293B,
        secondaryHex = 0xFF0EA5E9,
        tertiaryHex = 0xFF14B8A6
    )
}

@Serializable
enum class AppFontStyle(
    val label: String,
    val tagline: String,
    val specimen: String
) {
    GOOGLE_SANS_FLEX(
        label = "Google Sans Rounded",
        tagline = "Default rounded expressive typeface",
        specimen = "৳ 48,250.00"
    ),
    MODERN_SANS(
        label = "Jakarta + Inter + Mono",
        tagline = "Signature Lime pairing · Headings, body & tabular numbers",
        specimen = "৳ 48,250.00"
    ),
    INTER(
        label = "Inter",
        tagline = "Clean, neutral sans-serif for crisp readability",
        specimen = "৳ 48,250.00"
    ),
    JETBRAINS_MONO(
        label = "JetBrains Mono",
        tagline = "Technical monospace with crisp tabular alignment",
        specimen = "৳ 48,250.00"
    ),
    SYSTEM_DEFAULT(
        label = "System Default",
        tagline = "Native OS system font family",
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

@Serializable
data class SavingsGoal(
    val id: Long,
    val title: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val iconKey: String = "savings",
    val targetDateLabel: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val progress: Float
        get() = if (targetAmount > 0.0) (currentAmount / targetAmount).toFloat().coerceIn(0f, 1f) else 0f
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val amoledBlack: Boolean = false,
    val useDynamicColor: Boolean = false,
    val paletteStyle: PaletteStyle = PaletteStyle.TONAL_SPOT,
    val accentPalette: AccentPalette = AccentPalette.SIGNATURE_LIME,
    val useCustomPalette: Boolean = false,
    val customPrimaryHex: Long = 0xFFB8F229,
    val customSecondaryHex: Long = 0xFF3B6300,
    val customTertiaryHex: Long = 0xFF1E7E34,
    val harmonizeCategoryColors: Boolean = true,
    val geminiModelTier: GeminiModelTier = GeminiModelTier.FLASH,
    val selectedGeminiModelId: String = GeminiModelTier.FLASH.modelId,
    val cachedGeminiModels: List<GeminiModelOption> = DefaultGeminiModels,
    val fontStyle: AppFontStyle = AppFontStyle.GOOGLE_SANS_FLEX,
    val fontWeightOffset: Int = 0,
    val unlockHighRefreshRate: Boolean = true,
    val aiAutoExecuteTools: Boolean = false,
    val aiExplicitCachingEnabled: Boolean = false,
    val aiShowTokenUsageBadge: Boolean = true,
    val aiLocalFastPathEnabled: Boolean = true,
    val aiProactivePromptsEnabled: Boolean = true,
    val voiceAutoSend: Boolean = false,
    val showFloatingGeminiPill: Boolean = true,
    val floatingGeminiPillTransparent: Boolean = true,
    val confirmBeforeDelete: Boolean = true,
    val navTabOrder: List<NavTabId> = NavTabId.entries,
    val hiddenNavTabs: Set<NavTabId> = emptySet(),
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
    val balanceCardAnimation: BalanceCardAnimation = BalanceCardAnimation.COOKIE_9,
    val balanceCardGradientPreset: BalanceCardGradientPreset = BalanceCardGradientPreset.THEME_PRIMARY,
    val balanceCardColor1Hex: Long = 0xFF0B6E4F,
    val balanceCardColor2Hex: Long = 0xFF0B5D8E,
    val balanceCardColor3Hex: Long = 0xFF6B3FA0,
    val balanceCardUseThreeStops: Boolean = false,
    val balanceCardAngleDeg: Float = 135f,
    val homeShowBalanceCard: Boolean = true,
    val homeShowMoneyStudio: Boolean = true,
    val homeShowPinnedStudio: Boolean = true,
    val homeShowQuickActions: Boolean = true,
    val homeShowQuickMetrics: Boolean = true,
    val homeShowSafeToSpend: Boolean = true,
    val homeShowSavingsGoals: Boolean = true,
    val homeShowSmartAdvisory: Boolean = false,
    val homeShowRecurringBills: Boolean = true,
    val homeShowDebtsSummary: Boolean = true,
    val homeShowSpendingChart: Boolean = true,
    val homeShowCashFlowTrend: Boolean = true,
    val homeShowRecentActivity: Boolean = true,
    val homeSectionOrder: List<HomeSection> = HomeSection.entries,
    val savingsGoals: List<SavingsGoal> = emptyList()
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
