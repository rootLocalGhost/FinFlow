package com.rootlocalghost.finflow.domain.ai

import com.rootlocalghost.finflow.domain.model.DebtDirection
import com.rootlocalghost.finflow.domain.model.DebtOwed
import com.rootlocalghost.finflow.domain.model.DebtPayment
import com.rootlocalghost.finflow.domain.model.IncomeSourcePayment
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.model.TransactionWithCategory

enum class ClassifiedFlowKind(val label: String) {
    RECURRING_INCOME("Recurring Income"),
    ONE_TIME_INFLOW("One-Time Inflow"),
    DEBT_RECOVERY("Debt Recovery (Not Income)"),
    LIVING_EXPENSE("Living Expense"),
    DEBT_REPAYMENT_OUT("Debt Paid (Not Living Expense)"),
    REFUND("Refund"),
    SAVINGS_TRANSFER("Savings Transfer")
}

data class ClassifiedTransaction(
    val item: TransactionWithCategory,
    val kind: ClassifiedFlowKind
)

data class MonthlyFinancialBreakdown(
    val trueRecurringIncome: Double,
    val oneTimeInflows: Double,
    val debtRecoveries: Double,
    val grossInflows: Double,
    val trueLivingExpense: Double,
    val debtRepaymentsOut: Double,
    val refundsReceived: Double,
    val savingsTransfers: Double,
    val netLivingCashFlow: Double
)

/**
 * Classifies transactions accurately so AI tools never confuse debt repayments,
 * refunds, or one-time inflows with predictable monthly recurring income.
 */
object FinancialFactClassifier {

    private val oneTimeInflowKeywords = listOf(
        "gift", "bonus", "eid", "salami", "sell", "sold", "resale", "refund",
        "cashback", "prize", "lottery", "loan", "borrowed", "lent", "repay",
        "collected", "back from", "return from", "recovery", "transfer"
    )

    private val debtNoteKeywords = listOf(
        "debt", "loan", "borrow", "owed", "repay", "payback", "paid back",
        "collected from", "return money", "returned money"
    )

    private val oneTimeCategoryKeywords = listOf(
        "gift", "bonus", "refund", "other income", "misc"
    )

    fun classifyAll(
        transactions: List<TransactionWithCategory>,
        debts: List<DebtOwed>,
        debtPayments: List<DebtPayment>,
        incomePayments: List<IncomeSourcePayment>
    ): List<ClassifiedTransaction> {
        val debtDirectionById = debts.associate { it.id to it.direction }
        val debtDirectionByLinkedTxId = debtPayments.mapNotNull { payment ->
            val txId = payment.linkedTransactionId ?: return@mapNotNull null
            val dir = debtDirectionById[payment.debtId] ?: return@mapNotNull null
            txId to dir
        }.toMap()
        val incomeLinkedTxIds = incomePayments.mapNotNull { it.linkedTransactionId }.toSet()

        return transactions.map { item ->
            val tx = item.transaction
            val catLower = item.category.name.lowercase()
            val noteLower = tx.note.lowercase()
            val linkedDebtDir = debtDirectionByLinkedTxId[tx.id]

            val kind = when {
                tx.refundOfTransactionId != null -> ClassifiedFlowKind.REFUND

                linkedDebtDir == DebtDirection.OWED_BY_OTHERS ->
                    ClassifiedFlowKind.DEBT_RECOVERY

                linkedDebtDir == DebtDirection.OWED_TO_OTHERS ->
                    ClassifiedFlowKind.DEBT_REPAYMENT_OUT

                tx.type == TransactionType.SAVINGS ->
                    ClassifiedFlowKind.SAVINGS_TRANSFER

                tx.id in incomeLinkedTxIds && tx.type == TransactionType.INCOME ->
                    ClassifiedFlowKind.RECURRING_INCOME

                tx.type == TransactionType.INCOME -> when {
                    debtNoteKeywords.any { noteLower.contains(it) || catLower.contains(it) } ->
                        ClassifiedFlowKind.DEBT_RECOVERY
                    oneTimeCategoryKeywords.any { catLower.contains(it) } ||
                        oneTimeInflowKeywords.any { noteLower.contains(it) } ->
                        ClassifiedFlowKind.ONE_TIME_INFLOW
                    else ->
                        ClassifiedFlowKind.RECURRING_INCOME
                }

                tx.type == TransactionType.EXPENSE -> when {
                    debtNoteKeywords.any { noteLower.contains(it) } ->
                        ClassifiedFlowKind.DEBT_REPAYMENT_OUT
                    else ->
                        ClassifiedFlowKind.LIVING_EXPENSE
                }

                else -> ClassifiedFlowKind.LIVING_EXPENSE
            }
            ClassifiedTransaction(item = item, kind = kind)
        }
    }

    fun summarize(classified: List<ClassifiedTransaction>): MonthlyFinancialBreakdown {
        val recurringInc = classified
            .filter { it.kind == ClassifiedFlowKind.RECURRING_INCOME }
            .sumOf { it.item.transaction.amount }
        val oneTimeInc = classified
            .filter { it.kind == ClassifiedFlowKind.ONE_TIME_INFLOW }
            .sumOf { it.item.transaction.amount }
        val debtRec = classified
            .filter { it.kind == ClassifiedFlowKind.DEBT_RECOVERY }
            .sumOf { it.item.transaction.amount }
        val livingExp = classified
            .filter { it.kind == ClassifiedFlowKind.LIVING_EXPENSE }
            .sumOf { it.item.transaction.amount }
        val debtOut = classified
            .filter { it.kind == ClassifiedFlowKind.DEBT_REPAYMENT_OUT }
            .sumOf { it.item.transaction.amount }
        val refunds = classified
            .filter { it.kind == ClassifiedFlowKind.REFUND }
            .sumOf { it.item.transaction.amount }
        val savings = classified
            .filter { it.kind == ClassifiedFlowKind.SAVINGS_TRANSFER }
            .sumOf { it.item.transaction.amount }

        val effectiveLivingExpense = (livingExp - refunds).coerceAtLeast(0.0)
        return MonthlyFinancialBreakdown(
            trueRecurringIncome = recurringInc,
            oneTimeInflows = oneTimeInc,
            debtRecoveries = debtRec,
            grossInflows = recurringInc + oneTimeInc + debtRec,
            trueLivingExpense = effectiveLivingExpense,
            debtRepaymentsOut = debtOut,
            refundsReceived = refunds,
            savingsTransfers = savings,
            netLivingCashFlow = recurringInc - effectiveLivingExpense
        )
    }

    fun buildCompactProfileBlock(
        profile: com.rootlocalghost.finflow.domain.model.UserFinancialProfile,
        facts: List<com.rootlocalghost.finflow.domain.model.AiMemoryFact>
    ): String {
        val lines = mutableListOf<String>()
        val parts = mutableListOf<String>()
        profile.role?.let { parts.add("Role=${it.label}") }
        profile.livingSituation?.let { parts.add("Living=${it.label}") }
        profile.incomeStability?.let { parts.add("IncomeType=${it.label}") }
        if (parts.isNotEmpty()) lines.add(parts.joinToString(" | "))
        if (profile.typicalMonthlyIncomeNote.isNotBlank()) {
            lines.add("TypicalIncome: ${profile.typicalMonthlyIncomeNote.trim()}")
        }
        if (profile.fixedObligationsNote.isNotBlank()) {
            lines.add("FixedCosts: ${profile.fixedObligationsNote.trim()}")
        }
        if (profile.primaryFinancialGoal.isNotBlank()) {
            lines.add("Goal: ${profile.primaryFinancialGoal.trim()}")
        }
        if (profile.customInstructions.isNotBlank()) {
            lines.add("UserRules: ${profile.customInstructions.trim()}")
        }
        if (facts.isNotEmpty()) {
            lines.add("Memories: " + facts.takeLast(12).joinToString(" ; ") { "[${it.category}] ${it.text}" })
        }
        if (lines.isEmpty()) return ""
        return "[User Financial Profile & Approved Memory]\n" + lines.joinToString("\n")
    }
}
