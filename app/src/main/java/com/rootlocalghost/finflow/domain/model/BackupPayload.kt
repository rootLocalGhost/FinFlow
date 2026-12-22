package com.rootlocalghost.finflow.domain.model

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
    val schemaVersion: Int = 6,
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
    val recurringBills: List<BackupRecurringBillDto> = emptyList()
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
    val customPrimaryHex: Long = 0xFF0B6E4F,
    val customSecondaryHex: Long = 0xFF3E6355,
    val customTertiaryHex: Long = 0xFF2E6173,
    val harmonizeCategoryColors: Boolean = false,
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
    val homeShowQuickMetrics: Boolean = true,
    val homeShowSmartAdvisory: Boolean = true,
    val homeShowRecurringBills: Boolean = true,
    val homeShowDebtsSummary: Boolean = true,
    val homeShowSpendingChart: Boolean = true,
    val homeShowCashFlowTrend: Boolean = true,
    val homeShowRecentActivity: Boolean = true,
    val savingsGoals: List<SavingsGoal> = emptyList(),
    val biometricLockEnabled: Boolean = false,
    val aiAutoExecuteTools: Boolean = false,
    val voiceAutoSend: Boolean = false
)
