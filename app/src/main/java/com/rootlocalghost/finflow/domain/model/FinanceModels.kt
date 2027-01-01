package com.rootlocalghost.finflow.domain.model

import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

@Serializable
enum class TransactionType(val label: String) {
    EXPENSE("Expense"),
    INCOME("Income"),
    SAVINGS("Savings")
}

data class Category(
    val id: Long = 0L,
    val name: String,
    val iconKey: String,
    val colorHex: Long,
    val type: TransactionType,
    val isDefault: Boolean = false
)

data class Transaction(
    val id: Long = 0L,
    val amount: Double,
    val type: TransactionType,
    val categoryId: Long,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val refundOfTransactionId: Long? = null,
    val originalCurrencyCode: String? = null,
    val originalAmount: Double? = null,
    val exchangeRate: Double? = null
)

data class TransactionWithCategory(
    val transaction: Transaction,
    val category: Category
)

data class BalanceAdjustment(
    val id: Long = 0L,
    val deltaAmount: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class CategoryBreakdown(
    val category: Category,
    val totalAmount: Double,
    val percentage: Float,
    val transactionCount: Int
)

data class MonthlyCashFlowPoint(
    val year: Int,
    val month: Int, // 0-indexed Calendar month
    val label: String,
    val income: Double,
    val expense: Double,
    val savings: Double
)

data class MonthSummary(
    val year: Int,
    val month: Int,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val totalSavings: Double = 0.0,
    val balanceAdjustments: Double = 0.0,
    val openingBalance: Double = 0.0,
    val cumulativeSavings: Double = totalSavings
) {
    val cashFlowNet: Double
        get() = totalIncome - totalExpense - totalSavings

    val netBalance: Double
        get() = openingBalance + cashFlowNet + balanceAdjustments

    val savingsRate: Float
        get() = if (totalIncome > 0.0) {
            ((totalSavings / totalIncome) * 100.0).toFloat().coerceIn(0f, 100f)
        } else {
            0f
        }
}

data class CategoryBudget(
    val categoryId: Long,
    val monthlyLimit: Double,
    val warningThresholdPercent: Int = 80,
    val updatedAt: Long = System.currentTimeMillis()
)

data class CategoryBudgetStatus(
    val category: Category,
    val monthlyLimit: Double,
    val spentAmount: Double,
    val warningThresholdPercent: Int = 80
) {
    val progressFraction: Float
        get() = if (monthlyLimit > 0.0) (spentAmount / monthlyLimit).toFloat().coerceAtLeast(0f) else 0f

    val percentUsed: Int
        get() = (progressFraction * 100f).roundToInt()

    val remainingAmount: Double
        get() = monthlyLimit - spentAmount

    val isNearingLimit: Boolean
        get() = monthlyLimit > 0.0 && percentUsed >= warningThresholdPercent

    val isOverLimit: Boolean
        get() = monthlyLimit > 0.0 && spentAmount > monthlyLimit
}

@Serializable
enum class DebtDirection(val label: String) {
    OWED_BY_OTHERS("Owed to Me"),
    OWED_TO_OTHERS("I Owe")
}

data class DebtOwed(
    val id: Long = 0L,
    val personName: String,
    val totalAmount: Double,
    val paidAmount: Double = 0.0,
    val direction: DebtDirection = DebtDirection.OWED_BY_OTHERS,
    val note: String = "",
    val dueDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isSettled: Boolean = false
) {
    val remainingAmount: Double
        get() = (totalAmount - paidAmount).coerceAtLeast(0.0)

    val repaidFraction: Float
        get() = if (totalAmount > 0.0) (paidAmount / totalAmount).toFloat().coerceIn(0f, 1f) else 0f

    fun daysUncollected(nowMillis: Long = System.currentTimeMillis()): Int {
        val elapsed = (nowMillis - createdAt).coerceAtLeast(0L)
        return (elapsed / (24L * 60L * 60L * 1000L)).toInt()
    }

    fun isOverdue(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (isSettled || remainingAmount <= 0.0) return false
        val pastDueDate = dueDate != null && dueDate < nowMillis
        val oneMonthUncollected = direction == DebtDirection.OWED_BY_OTHERS &&
            (nowMillis - createdAt) >= 30L * 24L * 60L * 60L * 1000L
        return pastDueDate || oneMonthUncollected
    }
}

data class DebtPayment(
    val id: Long = 0L,
    val debtId: Long,
    val amount: Double,
    val note: String = "",
    val paidAt: Long = System.currentTimeMillis(),
    val linkedTransactionId: Long? = null
)

@Serializable
enum class IncomeFrequency(val label: String) {
    MONTHLY("Monthly"),
    BIWEEKLY("Biweekly"),
    WEEKLY("Weekly"),
    CUSTOM("Flexible")
}

enum class IncomeCycleStatus(val label: String) {
    UPCOMING("Upcoming"),
    IN_WINDOW("In Payout Window"),
    RECEIVED_ON_TIME("Received On Time"),
    RECEIVED_EARLY("Received Early"),
    RECEIVED_LATE("Received Late"),
    OVERDUE("Past Window"),
    PAUSED("Paused")
}

data class IncomeSource(
    val id: Long = 0L,
    val name: String,
    val expectedAmount: Double,
    val expectedStartDay: Int = 1,
    val expectedEndDay: Int = 5,
    val frequency: IncomeFrequency = IncomeFrequency.MONTHLY,
    val note: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

data class IncomeSourcePayment(
    val id: Long = 0L,
    val sourceId: Long,
    val amount: Double,
    val receivedAt: Long = System.currentTimeMillis(),
    val note: String = "",
    val linkedTransactionId: Long? = null
)

data class IncomeSourceStatusSummary(
    val source: IncomeSource,
    val cyclePayments: List<IncomeSourcePayment>,
    val receivedThisMonth: Double,
    val varianceAmount: Double,
    val cycleStatus: IncomeCycleStatus,
    val windowLabel: String,
    val daysUntilNextWindow: Int
)

enum class PayoffTimingRecommendation(val badgeLabel: String) {
    PAY_NOW("Pay Now"),
    DEFER_TO_PAYOUT("Wait for Payout"),
    FOLLOW_UP_COLLECT("Follow Up & Collect")
}

data class DebtPayoffRecommendation(
    val debt: DebtOwed,
    val timing: PayoffTimingRecommendation,
    val fundingSourceName: String?,
    val headline: String,
    val rationale: String
)

data class FinancialAdvisorySummary(
    val spendingHeadline: String,
    val spendingGuidance: String,
    val safeDiscretionaryBudget: Double,
    val debtRecommendations: List<DebtPayoffRecommendation>,
    val aiEnhancedInsight: String? = null,
    val isAiLoading: Boolean = false
)

data class RecurringBill(
    val id: Long = 0L,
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

data class RecurringBillWithCategory(
    val bill: RecurringBill,
    val category: Category
)

enum class BudgetAlertLevel(val rank: Int) {
    NONE(0),
    WARNING_80(1),
    EXCEEDED_100(2);

    companion object {
        fun fromRank(rank: Int): BudgetAlertLevel =
            entries.firstOrNull { it.rank == rank } ?: NONE
    }
}

@Serializable
enum class PlanBucket(val label: String, val defaultColorHex: Long) {
    NEEDS("Needs", 0xFF3B6300L),
    BILLS("Bills", 0xFF1E7E34L),
    WANTS("Wants", 0xFFB45309L),
    SAVINGS("Savings", 0xFF0D639BL),
    DEBT("Debt", 0xFFC62828L)
}

@Serializable
enum class PlanVisualMode(val label: String) {
    PIE("Pie"),
    BAR("Bars"),
    TABLE("Table"),
    REPLY("Notes")
}

data class ExpensePlanItem(
    val id: Long = 0L,
    val planId: Long = 0L,
    val label: String,
    val bucket: PlanBucket = PlanBucket.NEEDS,
    val plannedAmount: Double,
    val categoryId: Long? = null,
    val colorHex: Long = bucket.defaultColorHex,
    val sortOrder: Int = 0
)

data class ExpensePlan(
    val id: Long = 0L,
    val title: String,
    val yearMonth: String,
    val totalBudgetAmount: Double,
    val sourceNote: String = "",
    val aiRationale: String = "",
    val visualMode: PlanVisualMode = PlanVisualMode.PIE,
    val isApplied: Boolean = false,
    val isActive: Boolean = true,
    val refinementCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val items: List<ExpensePlanItem> = emptyList()
) {
    val allocatedTotal: Double
        get() = items.sumOf { it.plannedAmount }

    val unallocatedAmount: Double
        get() = totalBudgetAmount - allocatedTotal
}

data class ExpensePlanItemWithActual(
    val item: ExpensePlanItem,
    val actualAmount: Double
) {
    val remainingAmount: Double
        get() = item.plannedAmount - actualAmount

    val progressFraction: Float
        get() = if (item.plannedAmount > 0.0) {
            (actualAmount / item.plannedAmount).toFloat().coerceAtLeast(0f)
        } else {
            0f
        }

    val isOverBudget: Boolean
        get() = item.plannedAmount > 0.0 && actualAmount > item.plannedAmount
}

data class ExpensePlanWithActuals(
    val plan: ExpensePlan,
    val items: List<ExpensePlanItemWithActual>
) {
    val totalPlanned: Double
        get() = items.sumOf { it.item.plannedAmount }

    val totalActual: Double
        get() = items.sumOf { it.actualAmount }

    val totalRemaining: Double
        get() = totalPlanned - totalActual

    val overallProgressFraction: Float
        get() = if (totalPlanned > 0.0) {
            (totalActual / totalPlanned).toFloat().coerceIn(0f, 1.5f)
        } else {
            0f
        }
}

