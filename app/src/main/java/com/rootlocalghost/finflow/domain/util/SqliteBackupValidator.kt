package com.rootlocalghost.finflow.domain.util

import com.rootlocalghost.finflow.domain.model.BudgetAlertLevel
import com.rootlocalghost.finflow.domain.model.CategoryBudgetStatus
import com.rootlocalghost.finflow.domain.model.RecurringBill

/**
 * Pure Kotlin helpers for validating SQLite backup headers, determining idempotent
 * recurring bill execution, and calculating budget threshold notification transitions.
 */
object SqliteBackupValidator {

    private val SQLITE_MAGIC_HEADER = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)

    val requiredTables: Set<String> = setOf("categories", "transactions")

    fun hasValidSqliteHeader(headerBytes: ByteArray): Boolean {
        if (headerBytes.size < SQLITE_MAGIC_HEADER.size) return false
        for (i in SQLITE_MAGIC_HEADER.indices) {
            if (headerBytes[i] != SQLITE_MAGIC_HEADER[i]) return false
        }
        return true
    }

    fun hasRequiredSchemaTables(tableNames: Set<String>): Boolean {
        return requiredTables.all { it in tableNames }
    }
}

object RecurringAndAlertEvaluator {

    fun isBillDueForAutoLog(
        bill: RecurringBill,
        currentDayOfMonth: Int,
        currentYearMonth: String
    ): Boolean {
        if (!bill.isActive || !bill.autoLogEnabled) return false
        if (bill.amount <= 0.0) return false
        if (bill.lastLoggedYearMonth == currentYearMonth) return false
        return currentDayOfMonth >= bill.dueDayOfMonth.coerceIn(1, 31)
    }

    fun evaluateBudgetAlertTransition(
        status: CategoryBudgetStatus,
        previousLevel: BudgetAlertLevel
    ): BudgetAlertLevel? {
        if (status.monthlyLimit <= 0.0) return null
        val targetLevel = when {
            status.spentAmount >= status.monthlyLimit -> BudgetAlertLevel.EXCEEDED_100
            status.percentUsed >= status.warningThresholdPercent -> BudgetAlertLevel.WARNING_80
            else -> BudgetAlertLevel.NONE
        }
        return if (targetLevel.rank > previousLevel.rank) targetLevel else null
    }
}
