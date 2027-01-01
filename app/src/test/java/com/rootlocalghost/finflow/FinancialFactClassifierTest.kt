package com.rootlocalghost.finflow

import com.rootlocalghost.finflow.domain.ai.ClassifiedFlowKind
import com.rootlocalghost.finflow.domain.ai.FinancialFactClassifier
import com.rootlocalghost.finflow.domain.model.AiMemoryFact
import com.rootlocalghost.finflow.domain.model.Category
import com.rootlocalghost.finflow.domain.model.DebtDirection
import com.rootlocalghost.finflow.domain.model.DebtOwed
import com.rootlocalghost.finflow.domain.model.DebtPayment
import com.rootlocalghost.finflow.domain.model.IncomeSourcePayment
import com.rootlocalghost.finflow.domain.model.LivingSituation
import com.rootlocalghost.finflow.domain.model.Transaction
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.model.TransactionWithCategory
import com.rootlocalghost.finflow.domain.model.UserFinancialProfile
import com.rootlocalghost.finflow.domain.model.UserFinancialRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FinancialFactClassifierTest {

    private val salaryCat = Category(id = 1L, name = "Salary", iconKey = "work", colorHex = 0xFF0E8A5FL, type = TransactionType.INCOME, isDefault = true)
    private val foodCat = Category(id = 2L, name = "Food", iconKey = "restaurant", colorHex = 0xFFE06D53L, type = TransactionType.EXPENSE, isDefault = true)
    private val savCat = Category(id = 3L, name = "Emergency Fund", iconKey = "shield", colorHex = 0xFF0B5D8EL, type = TransactionType.SAVINGS, isDefault = true)

    @Test
    fun separatesDebtRecoveryFromRecurringIncome() {
        val salaryTx = TransactionWithCategory(
            transaction = Transaction(id = 10L, amount = 7000.0, type = TransactionType.INCOME, categoryId = 1L, note = "Monthly salary", timestamp = 1L),
            category = salaryCat
        )
        val debtRecoveryTx = TransactionWithCategory(
            transaction = Transaction(id = 11L, amount = 12000.0, type = TransactionType.INCOME, categoryId = 1L, note = "From Sajib sir", timestamp = 2L),
            category = salaryCat
        )
        val foodTx = TransactionWithCategory(
            transaction = Transaction(id = 12L, amount = 3000.0, type = TransactionType.EXPENSE, categoryId = 2L, note = "Groceries", timestamp = 3L),
            category = foodCat
        )
        val refundTx = TransactionWithCategory(
            transaction = Transaction(id = 13L, amount = 500.0, type = TransactionType.EXPENSE, categoryId = 2L, note = "Refund", timestamp = 4L, refundOfTransactionId = 12L),
            category = foodCat
        )
        val savingsTx = TransactionWithCategory(
            transaction = Transaction(id = 14L, amount = 1000.0, type = TransactionType.SAVINGS, categoryId = 3L, note = "Save", timestamp = 5L),
            category = savCat
        )

        val debts = listOf(
            DebtOwed(id = 50L, personName = "Sajib sir", totalAmount = 12000.0, paidAmount = 12000.0, direction = DebtDirection.OWED_BY_OTHERS, isSettled = true)
        )
        val debtPayments = listOf(
            DebtPayment(id = 60L, debtId = 50L, amount = 12000.0, linkedTransactionId = 11L)
        )
        val incomePayments = listOf(
            IncomeSourcePayment(id = 70L, sourceId = 1L, amount = 7000.0, receivedAt = 1L, linkedTransactionId = 10L)
        )

        val classified = FinancialFactClassifier.classifyAll(
            transactions = listOf(salaryTx, debtRecoveryTx, foodTx, refundTx, savingsTx),
            debts = debts,
            debtPayments = debtPayments,
            incomePayments = incomePayments
        )
        val summary = FinancialFactClassifier.summarize(classified)

        assertEquals(ClassifiedFlowKind.RECURRING_INCOME, classified[0].kind)
        assertEquals(ClassifiedFlowKind.DEBT_RECOVERY, classified[1].kind)
        assertEquals(ClassifiedFlowKind.LIVING_EXPENSE, classified[2].kind)
        assertEquals(ClassifiedFlowKind.REFUND, classified[3].kind)
        assertEquals(ClassifiedFlowKind.SAVINGS_TRANSFER, classified[4].kind)

        assertEquals(7000.0, summary.trueRecurringIncome, 0.001)
        assertEquals(12000.0, summary.debtRecoveries, 0.001)
        assertEquals(19000.0, summary.grossInflows, 0.001)
        assertEquals(2500.0, summary.trueLivingExpense, 0.001)
        assertEquals(500.0, summary.refundsReceived, 0.001)
        assertEquals(1000.0, summary.savingsTransfers, 0.001)
    }

    @Test
    fun buildsCompactProfileBlockWithMemories() {
        val block = FinancialFactClassifier.buildCompactProfileBlock(
            profile = UserFinancialProfile(
                role = UserFinancialRole.STUDENT,
                livingSituation = LivingSituation.WITH_FAMILY,
                typicalMonthlyIncomeNote = "7k freelance"
            ),
            facts = listOf(AiMemoryFact(text = "12k from Sajib sir was a loan return", category = "debt"))
        )
        assertTrue(block.contains("Role=Student"))
        assertTrue(block.contains("Living=With Family"))
        assertTrue(block.contains("7k freelance"))
        assertTrue(block.contains("loan return"))
    }
}
