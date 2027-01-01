package com.rootlocalghost.finflow.domain.model

import com.rootlocalghost.finflow.data.local.PersistedAiState
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

internal val backupJson = Json {
    prettyPrint = true
    ignoreUnknownKeys = true
    encodeDefaults = true
    coerceInputValues = true
}

@Serializable
data class BackupPayload(
    val schemaVersion: Int = 8,
    val exportedAt: Long = System.currentTimeMillis(),
    val categories: List<BackupCategoryDto>,
    val transactions: List<BackupTransactionDto>,
    val preferences: BackupPreferencesDto? = null,
    val budgets: List<BackupBudgetDto> = emptyList(),
    val debtsOwed: List<BackupDebtOwedDto> = emptyList(),
    val balanceAdjustments: List<BackupBalanceAdjustmentDto> = emptyList(),
    val debtPayments: List<BackupDebtPaymentDto> = emptyList(),
    val incomeSources: List<BackupIncomeSourceDto> = emptyList(),
    val incomeSourcePayments: List<BackupIncomeSourcePaymentDto> = emptyList(),
    val recurringBills: List<BackupRecurringBillDto> = emptyList(),
    val expensePlans: List<BackupExpensePlanDto> = emptyList(),
    val wallets: List<BackupWalletDto> = emptyList(),
    val walletTransfers: List<BackupWalletTransferDto> = emptyList(),
    val aiState: PersistedAiState? = null
)

@Serializable
data class BackupWalletDto(
    val id: Long = 0L,
    val name: String,
    val type: String = WalletType.CASH.name,
    val initialBalance: Double = 0.0,
    val colorHex: Long = 0xFFB8F229L,
    val iconKey: String = "account_balance_wallet",
    val isDefault: Boolean = false,
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class BackupWalletTransferDto(
    val id: Long = 0L,
    val fromWalletId: Long,
    val toWalletId: Long,
    val amount: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
data class BackupExpensePlanItemDto(
    val id: Long = 0L,
    val planId: Long = 0L,
    val label: String,
    val bucket: String = PlanBucket.NEEDS.name,
    val plannedAmount: Double,
    val categoryId: Long? = null,
    val colorHex: Long = 0xFFB8F229L,
    val sortOrder: Int = 0
)

@Serializable
data class BackupExpensePlanDto(
    val id: Long = 0L,
    val title: String,
    val yearMonth: String,
    val totalBudgetAmount: Double,
    val sourceNote: String = "",
    val aiRationale: String = "",
    val visualMode: String = PlanVisualMode.PIE.name,
    val isApplied: Boolean = false,
    val isActive: Boolean = false,
    val refinementCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val items: List<BackupExpensePlanItemDto> = emptyList()
)

@Serializable
data class BackupRecurringBillDto(
    val id: Long,
    val title: String,
    val amount: Double,
    val categoryId: Long,
    val dueDayOfMonth: Int = 1,
    val note: String = "",
    val autoLogEnabled: Boolean = true,
    val isActive: Boolean = true,
    val lastLoggedYearMonth: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class BackupBalanceAdjustmentDto(
    val id: Long,
    val deltaAmount: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
data class BackupDebtPaymentDto(
    val id: Long,
    val debtId: Long,
    val amount: Double,
    val note: String = "",
    val paidAt: Long = System.currentTimeMillis(),
    val linkedTransactionId: Long? = null
)

@Serializable
data class BackupIncomeSourceDto(
    val id: Long,
    val name: String,
    val expectedAmount: Double,
    val expectedStartDay: Int,
    val expectedEndDay: Int,
    val frequency: IncomeFrequency = IncomeFrequency.MONTHLY,
    val note: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class BackupIncomeSourcePaymentDto(
    val id: Long,
    val sourceId: Long,
    val amount: Double,
    val receivedAt: Long,
    val note: String = "",
    val linkedTransactionId: Long? = null
)

@Serializable
data class BackupBudgetDto(
    val categoryId: Long,
    val monthlyLimit: Double,
    val warningThresholdPercent: Int = 80,
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class BackupDebtOwedDto(
    val id: Long,
    val personName: String,
    val totalAmount: Double,
    val paidAmount: Double = 0.0,
    val direction: DebtDirection = DebtDirection.OWED_BY_OTHERS,
    val note: String = "",
    val dueDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isSettled: Boolean = false
)

@Serializable
data class BackupCategoryDto(
    val id: Long,
    val name: String,
    val iconKey: String,
    val colorHex: Long,
    val type: TransactionType,
    val isDefault: Boolean
)

@Serializable
data class BackupTransactionDto(
    val id: Long,
    val amount: Double,
    val type: TransactionType,
    val categoryId: Long,
    val note: String,
    val timestamp: Long,
    val createdAt: Long,
    val refundOfTransactionId: Long? = null,
    val originalCurrencyCode: String? = null,
    val originalAmount: Double? = null,
    val exchangeRate: Double? = null
)

@Serializable
data class BackupPreferencesDto(
    val themeMode: ThemeMode,
    val amoledBlack: Boolean,
    val useDynamicColor: Boolean,
    val accentPalette: AccentPalette,
    val fontStyle: AppFontStyle,
    val currencySymbol: String,
    val currencyCode: String,
    val remindersEnabled: Boolean,
    val reminderFrequencyPerDay: Int,
    val quietHoursStartHour: Int,
    val quietHoursStartMinute: Int,
    val quietHoursEndHour: Int,
    val quietHoursEndMinute: Int,
    val monthlyBudgetsEnabled: Boolean = true,
    val useCustomPalette: Boolean = false,
    val customPrimaryHex: Long = 0xFFB8F229,
    val customSecondaryHex: Long = 0xFF3B6300,
    val customTertiaryHex: Long = 0xFF1E7E34,
    val harmonizeCategoryColors: Boolean = true,
    val paletteStyle: PaletteStyle = PaletteStyle.TONAL_SPOT,
    val fontWeightOffset: Int = 0,
    val unlockHighRefreshRate: Boolean = true,
    val geminiModelTier: GeminiModelTier = GeminiModelTier.FLASH,
    val selectedGeminiModelId: String = GeminiModelTier.FLASH.modelId,
    val customNotificationConfig: CustomNotificationConfig? = null,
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
    val homeSectionOrder: List<String> = HomeSection.entries.map { it.name },
    val navTabOrder: List<String> = NavTabId.entries.map { it.name },
    val hiddenNavTabs: Set<String> = emptySet(),
    val savingsGoals: List<SavingsGoal> = emptyList(),
    val biometricLockEnabled: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val aiAutoExecuteTools: Boolean = false,
    val aiExplicitCachingEnabled: Boolean = false,
    val aiShowTokenUsageBadge: Boolean = true,
    val aiLocalFastPathEnabled: Boolean = true,
    val aiProactivePromptsEnabled: Boolean = true,
    val voiceAutoSend: Boolean = false,
    val showFloatingGeminiPill: Boolean = true,
    val floatingGeminiPillTransparent: Boolean = true,
    val confirmBeforeDelete: Boolean = true,
    val lastSeenVersionCode: Int = 0
)

fun UserPreferences.toBackupDto(): BackupPreferencesDto = BackupPreferencesDto(
    themeMode = themeMode,
    amoledBlack = amoledBlack,
    useDynamicColor = useDynamicColor,
    accentPalette = accentPalette,
    fontStyle = fontStyle,
    currencySymbol = currencySymbol,
    currencyCode = currencyCode,
    remindersEnabled = remindersEnabled,
    reminderFrequencyPerDay = reminderFrequencyPerDay,
    quietHoursStartHour = quietHoursStartHour,
    quietHoursStartMinute = quietHoursStartMinute,
    quietHoursEndHour = quietHoursEndHour,
    quietHoursEndMinute = quietHoursEndMinute,
    monthlyBudgetsEnabled = monthlyBudgetsEnabled,
    useCustomPalette = useCustomPalette,
    customPrimaryHex = customPrimaryHex,
    customSecondaryHex = customSecondaryHex,
    customTertiaryHex = customTertiaryHex,
    harmonizeCategoryColors = harmonizeCategoryColors,
    paletteStyle = paletteStyle,
    fontWeightOffset = fontWeightOffset,
    unlockHighRefreshRate = unlockHighRefreshRate,
    geminiModelTier = geminiModelTier,
    selectedGeminiModelId = effectiveGeminiModelId,
    customNotificationConfig = customNotificationConfig,
    balanceCardAnimation = balanceCardAnimation,
    balanceCardGradientPreset = balanceCardGradientPreset,
    balanceCardColor1Hex = balanceCardColor1Hex,
    balanceCardColor2Hex = balanceCardColor2Hex,
    balanceCardColor3Hex = balanceCardColor3Hex,
    balanceCardUseThreeStops = balanceCardUseThreeStops,
    balanceCardAngleDeg = balanceCardAngleDeg,
    homeShowBalanceCard = homeShowBalanceCard,
    homeShowMoneyStudio = homeShowMoneyStudio,
    homeShowPinnedStudio = homeShowPinnedStudio,
    homeShowQuickActions = homeShowQuickActions,
    homeShowQuickMetrics = homeShowQuickMetrics,
    homeShowSafeToSpend = homeShowSafeToSpend,
    homeShowSavingsGoals = homeShowSavingsGoals,
    homeShowSmartAdvisory = homeShowSmartAdvisory,
    homeShowRecurringBills = homeShowRecurringBills,
    homeShowDebtsSummary = homeShowDebtsSummary,
    homeShowSpendingChart = homeShowSpendingChart,
    homeShowCashFlowTrend = homeShowCashFlowTrend,
    homeShowRecentActivity = homeShowRecentActivity,
    homeSectionOrder = homeSectionOrder.map { it.name },
    navTabOrder = navTabOrder.map { it.name },
    hiddenNavTabs = hiddenNavTabs.map { it.name }.toSet(),
    savingsGoals = savingsGoals,
    biometricLockEnabled = biometricLockEnabled,
    onboardingCompleted = onboardingCompleted,
    aiAutoExecuteTools = aiAutoExecuteTools,
    aiExplicitCachingEnabled = aiExplicitCachingEnabled,
    aiShowTokenUsageBadge = aiShowTokenUsageBadge,
    aiLocalFastPathEnabled = aiLocalFastPathEnabled,
    aiProactivePromptsEnabled = aiProactivePromptsEnabled,
    voiceAutoSend = voiceAutoSend,
    showFloatingGeminiPill = showFloatingGeminiPill,
    floatingGeminiPillTransparent = floatingGeminiPillTransparent,
    confirmBeforeDelete = confirmBeforeDelete,
    lastSeenVersionCode = lastSeenVersionCode
)
