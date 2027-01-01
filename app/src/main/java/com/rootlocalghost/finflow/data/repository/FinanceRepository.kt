package com.rootlocalghost.finflow.data.repository

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.rootlocalghost.finflow.data.local.AiStateStore
import com.rootlocalghost.finflow.data.local.FinFlowDatabase
import com.rootlocalghost.finflow.data.local.LocalAutoBackupManager
import com.rootlocalghost.finflow.data.local.entity.BalanceAdjustmentEntity
import com.rootlocalghost.finflow.data.local.entity.Budget
import com.rootlocalghost.finflow.data.local.entity.BudgetAlertStateEntity
import com.rootlocalghost.finflow.data.local.entity.CategoryEntity
import com.rootlocalghost.finflow.data.local.entity.Debt
import com.rootlocalghost.finflow.data.local.entity.DebtPaymentEntity
import com.rootlocalghost.finflow.data.local.entity.ExpensePlanEntity
import com.rootlocalghost.finflow.data.local.entity.ExpensePlanItemEntity
import com.rootlocalghost.finflow.data.local.entity.IncomeSourceEntity
import com.rootlocalghost.finflow.data.local.entity.IncomeSourcePaymentEntity
import com.rootlocalghost.finflow.data.local.entity.RecurringBillEntity
import com.rootlocalghost.finflow.data.local.entity.TransactionEntity
import com.rootlocalghost.finflow.data.local.entity.WalletEntity
import com.rootlocalghost.finflow.data.local.entity.WalletTransferEntity
import com.rootlocalghost.finflow.data.local.entity.toDomain
import com.rootlocalghost.finflow.data.local.entity.toEntity
import com.rootlocalghost.finflow.data.preferences.PreferencesDataStore
import com.rootlocalghost.finflow.domain.model.BackupBalanceAdjustmentDto
import com.rootlocalghost.finflow.domain.model.BackupBudgetDto
import com.rootlocalghost.finflow.domain.model.BackupCategoryDto
import com.rootlocalghost.finflow.domain.model.BackupDebtOwedDto
import com.rootlocalghost.finflow.domain.model.BackupDebtPaymentDto
import com.rootlocalghost.finflow.domain.model.BackupExpensePlanDto
import com.rootlocalghost.finflow.domain.model.BackupExpensePlanItemDto
import com.rootlocalghost.finflow.domain.model.BackupIncomeSourceDto
import com.rootlocalghost.finflow.domain.model.BackupIncomeSourcePaymentDto
import com.rootlocalghost.finflow.domain.model.BackupPayload
import com.rootlocalghost.finflow.domain.model.BackupPreferencesDto
import com.rootlocalghost.finflow.domain.model.BackupRecurringBillDto
import com.rootlocalghost.finflow.domain.model.BackupTransactionDto
import com.rootlocalghost.finflow.domain.model.BackupWalletDto
import com.rootlocalghost.finflow.domain.model.BackupWalletTransferDto
import com.rootlocalghost.finflow.domain.model.Wallet
import com.rootlocalghost.finflow.domain.model.WalletTransfer
import com.rootlocalghost.finflow.domain.model.WalletType
import com.rootlocalghost.finflow.domain.model.backupJson
import com.rootlocalghost.finflow.domain.model.toBackupDto
import com.rootlocalghost.finflow.domain.model.BalanceAdjustment
import com.rootlocalghost.finflow.domain.model.BudgetAlertLevel
import com.rootlocalghost.finflow.domain.model.Category
import com.rootlocalghost.finflow.domain.model.CategoryBudget
import com.rootlocalghost.finflow.domain.model.CategoryBudgetStatus
import com.rootlocalghost.finflow.domain.model.DebtOwed
import com.rootlocalghost.finflow.domain.model.DebtPayment
import com.rootlocalghost.finflow.domain.model.ExpensePlan
import com.rootlocalghost.finflow.domain.model.ExpensePlanItem
import com.rootlocalghost.finflow.domain.model.IncomeSource
import com.rootlocalghost.finflow.domain.model.IncomeSourcePayment
import com.rootlocalghost.finflow.domain.model.PlanBucket
import com.rootlocalghost.finflow.domain.model.RecurringBill
import com.rootlocalghost.finflow.domain.model.RecurringBillWithCategory
import com.rootlocalghost.finflow.domain.model.Transaction
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.model.TransactionWithCategory
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.domain.util.RecurringAndAlertEvaluator
import com.rootlocalghost.finflow.widget.FinFlowGlanceWidget
import com.rootlocalghost.finflow.worker.ReminderNotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class FinanceRepository(
    private val appContext: Context,
    private val preferencesDataStore: PreferencesDataStore
) {
    @Volatile
    private var database: FinFlowDatabase = FinFlowDatabase.getInstance(appContext)
    private val dbRevision = MutableStateFlow(0)

    private fun categoryDao() = database.categoryDao()
    private fun transactionDao() = database.transactionDao()
    private fun budgetDao() = database.budgetDao()
    private fun debtDao() = database.debtDao()
    private fun balanceAdjustmentDao() = database.balanceAdjustmentDao()
    private fun debtPaymentDao() = database.debtPaymentDao()
    private fun incomeSourceDao() = database.incomeSourceDao()
    private fun recurringBillDao() = database.recurringBillDao()
    private fun budgetAlertStateDao() = database.budgetAlertStateDao()
    private fun expensePlanDao() = database.expensePlanDao()
    private fun walletDao() = database.walletDao()
    private fun aiHistoryDao() = database.aiHistoryDao()

    val allWallets: Flow<List<Wallet>> = dbRevision.flatMapLatest {
        walletDao().observeActiveWallets().map { list -> list.map { it.toDomain() } }
    }

    val allWalletTransfers: Flow<List<WalletTransfer>> = dbRevision.flatMapLatest {
        walletDao().observeAllTransfers().map { list -> list.map { it.toDomain() } }
    }

    suspend fun ensureDefaultWallet() = withContext(Dispatchers.IO) {
        if (walletDao().getWalletCount() == 0) {
            walletDao().insertWallet(
                WalletEntity(
                    name = "Cash & Main",
                    type = WalletType.CASH.name,
                    initialBalance = 0.0,
                    isDefault = true
                )
            )
            dbRevision.value += 1
        }
    }

    suspend fun saveWallet(wallet: Wallet): Long = withContext(Dispatchers.IO) {
        val savedId = if (wallet.id == 0L) {
            walletDao().insertWallet(wallet.toEntity())
        } else {
            walletDao().updateWallet(wallet.toEntity())
            wallet.id
        }
        if (wallet.isDefault) {
            walletDao().setDefaultWallet(savedId)
        }
        dbRevision.value += 1
        savedId
    }

    suspend fun setDefaultWallet(walletId: Long) = withContext(Dispatchers.IO) {
        walletDao().setDefaultWallet(walletId)
        dbRevision.value += 1
    }

    suspend fun deleteWallet(walletId: Long) = withContext(Dispatchers.IO) {
        walletDao().deleteWalletById(walletId)
        dbRevision.value += 1
    }

    suspend fun recordWalletTransfer(
        fromWalletId: Long,
        toWalletId: Long,
        amount: Double,
        note: String = ""
    ): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            require(fromWalletId != toWalletId) { "Choose two different wallets." }
            require(amount > 0.0) { "Transfer amount must be positive." }
            val id = walletDao().insertTransfer(
                WalletTransferEntity(
                    fromWalletId = fromWalletId,
                    toWalletId = toWalletId,
                    amount = amount,
                    note = note.trim(),
                    timestamp = System.currentTimeMillis()
                )
            )
            dbRevision.value += 1
            id
        }
    }

    suspend fun deleteWalletTransfer(transferId: Long) = withContext(Dispatchers.IO) {
        walletDao().deleteTransferById(transferId)
        dbRevision.value += 1
    }

    val currentDbRevision: Int
        get() = dbRevision.value

    val allExpensePlans: Flow<List<ExpensePlan>> = dbRevision.flatMapLatest {
        expensePlanDao().observeAllPlansWithItems().map { list -> list.map { it.toDomain() } }
    }

    val activeExpensePlan: Flow<ExpensePlan?> = dbRevision.flatMapLatest {
        expensePlanDao().observeActivePlanWithItems().map { it?.toDomain() }
    }

    suspend fun getActiveExpensePlanOnce(): ExpensePlan? = withContext(Dispatchers.IO) {
        expensePlanDao().getActivePlanWithItemsOnce()?.toDomain()
    }

    suspend fun saveExpensePlan(
        plan: ExpensePlan,
        makeActive: Boolean = true
    ): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val cleanPlan = plan.copy(
            createdAt = if (plan.id == 0L) now else plan.createdAt,
            updatedAt = now
        )
        val savedId = expensePlanDao().savePlanWithItems(
            plan = cleanPlan.toEntity(),
            items = cleanPlan.items.map { it.toEntity() },
            makeActive = makeActive
        )
        dbRevision.value += 1
        savedId
    }

    suspend fun applyExpensePlanToApp(planId: Long): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val dbPlan = expensePlanDao().getPlanWithItemsById(planId)?.toDomain()
                ?: error("Expense plan not found.")
            var updatedBudgets = 0
            database.withTransaction {
                val now = System.currentTimeMillis()
                dbPlan.items.forEach { item ->
                    if (
                        item.categoryId != null &&
                        item.plannedAmount > 0.0 &&
                        (item.bucket == PlanBucket.NEEDS || item.bucket == PlanBucket.WANTS || item.bucket == PlanBucket.BILLS)
                    ) {
                        budgetDao().upsertBudget(
                            Budget(
                                categoryId = item.categoryId,
                                monthlyLimit = item.plannedAmount,
                                warningThresholdPercent = 80,
                                updatedAt = now
                            )
                        )
                        updatedBudgets++
                    }
                }
                expensePlanDao().markPlanApplied(planId, now)
            }
            if (updatedBudgets > 0) {
                preferencesDataStore.setMonthlyBudgetsEnabled(true)
            }
            dbRevision.value += 1
            updatedBudgets
        }
    }

    suspend fun deleteExpensePlan(planId: Long) = withContext(Dispatchers.IO) {
        expensePlanDao().deletePlanById(planId)
        dbRevision.value += 1
    }

    suspend fun setExpensePlanActive(planId: Long) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            expensePlanDao().deactivateOtherPlans(planId)
            expensePlanDao().markPlanActive(planId, now)
        }
        dbRevision.value += 1
    }

    suspend fun deactivateExpensePlan(planId: Long) = withContext(Dispatchers.IO) {
        expensePlanDao().deactivatePlan(planId, System.currentTimeMillis())
        dbRevision.value += 1
    }

    val allCategories: Flow<List<Category>> = dbRevision.flatMapLatest {
        categoryDao().observeAllCategories().map { list ->
            deduplicateCategoryList(list.map { it.toDomain() })
        }
    }

    val allTransactions: Flow<List<TransactionWithCategory>> = dbRevision.flatMapLatest {
        transactionDao().observeAllTransactions().map { list -> list.map { it.toDomain() } }
    }

    val allCategoryBudgets: Flow<List<CategoryBudget>> = dbRevision.flatMapLatest {
        budgetDao().observeAllBudgets().map { list -> list.map { it.toDomain() } }
    }

    val allDebtsOwed: Flow<List<DebtOwed>> = dbRevision.flatMapLatest {
        debtDao().observeAllDebts().map { list -> list.map { it.toDomain() } }
    }

    val allDebtPayments: Flow<List<DebtPayment>> = dbRevision.flatMapLatest {
        debtPaymentDao().observeAllPayments().map { list -> list.map { it.toDomain() } }
    }

    val allBalanceAdjustments: Flow<List<BalanceAdjustment>> = dbRevision.flatMapLatest {
        balanceAdjustmentDao().observeAllAdjustments().map { list -> list.map { it.toDomain() } }
    }

    val allIncomeSources: Flow<List<IncomeSource>> = dbRevision.flatMapLatest {
        incomeSourceDao().observeAllSources().map { list -> list.map { it.toDomain() } }
    }

    val allIncomeSourcePayments: Flow<List<IncomeSourcePayment>> = dbRevision.flatMapLatest {
        incomeSourceDao().observeAllPayments().map { list -> list.map { it.toDomain() } }
    }

    val allRecurringBills: Flow<List<RecurringBillWithCategory>> = dbRevision.flatMapLatest {
        recurringBillDao().observeAllBillsWithCategory().map { list -> list.map { it.toDomain() } }
    }

    fun observeCategoriesByType(type: TransactionType): Flow<List<Category>> =
        dbRevision.flatMapLatest {
            categoryDao().observeCategoriesByType(type).map { list ->
                deduplicateCategoryList(list.map { it.toDomain() })
            }
        }

    fun observeTransactionsInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<TransactionWithCategory>> =
        dbRevision.flatMapLatest {
            transactionDao().observeTransactionsInRange(startMillis, endMillis)
                .map { list -> list.map { it.toDomain() } }
        }

    suspend fun ensureDefaultCategories() {
        withContext(Dispatchers.IO) {
            val existing = categoryDao().getAllCategoriesOnce()
            if (existing.isEmpty()) {
                categoryDao().insertCategories(FinFlowDatabase.DefaultCategories)
                return@withContext
            }

            val existingKeys = existing.map { it.type to normalizeCatName(it.name) }.toSet()
            val missingDefaults = FinFlowDatabase.DefaultCategories.filter {
                (it.type to normalizeCatName(it.name)) !in existingKeys
            }
            if (missingDefaults.isNotEmpty()) {
                categoryDao().insertCategories(missingDefaults)
            }

            deduplicateCategoriesInDb()
        }
    }

    private suspend fun deduplicateCategoriesInDb() {
        val all = categoryDao().getAllCategoriesOnce()
        val grouped = all.groupBy { it.type to normalizeCatName(it.name) }
        val duplicateGroups = grouped.values.filter { it.size > 1 }
        if (duplicateGroups.isEmpty()) return

        database.withTransaction {
            val existingBudgets = budgetDao().getAllBudgetsOnce().associateBy { it.categoryId }
            duplicateGroups.forEach { group ->
                val sorted = group.sortedWith(
                    compareByDescending<CategoryEntity> { it.isDefault }.thenBy { it.id }
                )
                val keep = sorted.first()
                sorted.drop(1).forEach { dup ->
                    categoryDao().reassignTransactionsCategory(duplicateId = dup.id, targetId = keep.id)
                    val dupBudget = existingBudgets[dup.id]
                    if (dupBudget != null) {
                        if (existingBudgets[keep.id] == null) {
                            budgetDao().upsertBudget(dupBudget.copy(categoryId = keep.id))
                        }
                        budgetDao().deleteBudgetByCategoryId(dup.id)
                    }
                    categoryDao().deleteCategoryById(dup.id)
                }
            }
        }
    }

    suspend fun saveTransaction(transaction: Transaction): Long = withContext(Dispatchers.IO) {
        val savedId = if (transaction.id == 0L) {
            transactionDao().insertTransaction(transaction.toEntity())
        } else {
            transactionDao().updateTransaction(transaction.toEntity())
            transaction.id
        }
        evaluateBudgetThresholdsForCurrentMonth()
        FinFlowGlanceWidget.requestUpdate(appContext)
        savedId
    }

    suspend fun deleteTransaction(id: Long) = withContext(Dispatchers.IO) {
        transactionDao().deleteTransactionById(id)
        evaluateBudgetThresholdsForCurrentMonth()
        FinFlowGlanceWidget.requestUpdate(appContext)
    }

    suspend fun addCategory(category: Category): Long = withContext(Dispatchers.IO) {
        val norm = normalizeCatName(category.name)
        val existing = categoryDao().getAllCategoriesOnce()
            .firstOrNull { it.type == category.type && normalizeCatName(it.name) == norm }
        existing?.id ?: categoryDao().insertCategory(category.copy(name = category.name.trim()).toEntity())
    }

    suspend fun addBalanceAdjustment(deltaAmount: Double, note: String = ""): Long =
        withContext(Dispatchers.IO) {
            val id = balanceAdjustmentDao().insertAdjustment(
                BalanceAdjustmentEntity(
                    deltaAmount = deltaAmount,
                    note = note.trim(),
                    timestamp = System.currentTimeMillis()
                )
            )
            FinFlowGlanceWidget.requestUpdate(appContext)
            id
        }

    suspend fun deleteBalanceAdjustment(id: Long) = withContext(Dispatchers.IO) {
        balanceAdjustmentDao().deleteAdjustmentById(id)
        FinFlowGlanceWidget.requestUpdate(appContext)
    }

    suspend fun upsertCategoryBudget(budget: CategoryBudget) = withContext(Dispatchers.IO) {
        budgetDao().upsertBudget(budget.toEntity())
        evaluateBudgetThresholdsForCurrentMonth()
    }

    suspend fun deleteCategoryBudget(categoryId: Long) = withContext(Dispatchers.IO) {
        budgetDao().deleteBudgetByCategoryId(categoryId)
    }

    suspend fun saveDebtOwed(debt: DebtOwed): Long = withContext(Dispatchers.IO) {
        if (debt.id == 0L) {
            debtDao().insertDebt(debt.toEntity())
        } else {
            debtDao().updateDebt(debt.toEntity())
            debt.id
        }
    }

    suspend fun recordPartialDebtPayment(
        debt: DebtOwed,
        paymentAmount: Double,
        note: String = "",
        alsoLogToLedger: Boolean = true
    ): DebtOwed = withContext(Dispatchers.IO) {
        val clamped = paymentAmount.coerceIn(0.0, debt.remainingAmount)
        val newPaid = (debt.paidAmount + clamped).coerceAtMost(debt.totalAmount)
        val settled = newPaid >= debt.totalAmount - 0.005
        val updatedDebt = debt.copy(
            paidAmount = if (settled) debt.totalAmount else newPaid,
            isSettled = settled
        )
        val now = System.currentTimeMillis()
        val txType = if (debt.direction == com.rootlocalghost.finflow.domain.model.DebtDirection.OWED_BY_OTHERS) {
            TransactionType.INCOME
        } else {
            TransactionType.EXPENSE
        }
        val categories = if (alsoLogToLedger) categoryDao().getAllCategoriesOnce() else emptyList()
        val fallbackCategoryId = categories.firstOrNull { it.type == txType }?.id

        database.withTransaction {
            debtDao().updateDebt(updatedDebt.toEntity())
            val linkedTxId = if (alsoLogToLedger && fallbackCategoryId != null && clamped > 0.0) {
                val baseLabel = if (txType == TransactionType.INCOME) {
                    "Debt collected · ${debt.personName}"
                } else {
                    "Debt repaid · ${debt.personName}"
                }
                val fullNote = if (note.isNotBlank()) "$baseLabel (${note.trim()})" else baseLabel
                transactionDao().insertTransaction(
                    TransactionEntity(
                        amount = clamped,
                        type = txType,
                        categoryId = fallbackCategoryId,
                        note = fullNote,
                        timestamp = now,
                        createdAt = now
                    )
                )
            } else null

            debtPaymentDao().insertPayment(
                DebtPaymentEntity(
                    debtId = debt.id,
                    amount = clamped,
                    note = note.trim(),
                    paidAt = now,
                    linkedTransactionId = linkedTxId
                )
            )
        }
        if (alsoLogToLedger && txType == TransactionType.EXPENSE) {
            evaluateBudgetThresholdsForCurrentMonth()
        }
        if (alsoLogToLedger) {
            FinFlowGlanceWidget.requestUpdate(appContext)
        }
        updatedDebt
    }

    suspend fun reopenDebt(debt: DebtOwed) = withContext(Dispatchers.IO) {
        var removedLedger = false
        database.withTransaction {
            val payments = debtPaymentDao().getPaymentsForDebtOnce(debt.id)
            payments.forEach { p ->
                p.linkedTransactionId?.let { txId ->
                    transactionDao().deleteTransactionById(txId)
                    removedLedger = true
                }
            }
            debtPaymentDao().deletePaymentsForDebt(debt.id)
            debtDao().updateDebt(debt.copy(paidAmount = 0.0, isSettled = false).toEntity())
        }
        if (removedLedger) {
            evaluateBudgetThresholdsForCurrentMonth()
            FinFlowGlanceWidget.requestUpdate(appContext)
        }
    }

    suspend fun deleteDebtOwed(id: Long) = withContext(Dispatchers.IO) {
        var removedLedger = false
        database.withTransaction {
            val payments = debtPaymentDao().getPaymentsForDebtOnce(id)
            payments.forEach { p ->
                p.linkedTransactionId?.let { txId ->
                    transactionDao().deleteTransactionById(txId)
                    removedLedger = true
                }
            }
            debtDao().deleteDebtById(id)
        }
        if (removedLedger) {
            evaluateBudgetThresholdsForCurrentMonth()
            FinFlowGlanceWidget.requestUpdate(appContext)
        }
    }

    suspend fun saveIncomeSource(source: IncomeSource): Long = withContext(Dispatchers.IO) {
        val start = source.expectedStartDay.coerceIn(1, 31)
        val end = source.expectedEndDay.coerceIn(start, 31)
        val normalized = source.copy(
            name = source.name.trim(),
            expectedStartDay = start,
            expectedEndDay = end,
            note = source.note.trim()
        )
        if (normalized.id == 0L) {
            incomeSourceDao().insertSource(normalized.toEntity())
        } else {
            incomeSourceDao().updateSource(normalized.toEntity())
            normalized.id
        }
    }

    suspend fun deleteIncomeSource(id: Long) = withContext(Dispatchers.IO) {
        var removedLedger = false
        database.withTransaction {
            val payments = incomeSourceDao().getPaymentsForSourceOnce(id)
            payments.forEach { p ->
                p.linkedTransactionId?.let { txId ->
                    transactionDao().deleteTransactionById(txId)
                    removedLedger = true
                }
            }
            incomeSourceDao().deleteSourceById(id)
        }
        if (removedLedger) {
            FinFlowGlanceWidget.requestUpdate(appContext)
        }
    }

    suspend fun logIncomeSourcePayment(
        sourceId: Long,
        amount: Double,
        receivedAt: Long,
        note: String = "",
        alsoLogToLedger: Boolean = true,
        sourceName: String = ""
    ): Long = withContext(Dispatchers.IO) {
        val cleanNote = note.trim()
        val categories = if (alsoLogToLedger) {
            categoryDao().getAllCategoriesOnce().filter { it.type == TransactionType.INCOME }
        } else {
            emptyList()
        }
        val matchedCategory = categories.firstOrNull {
            sourceName.isNotBlank() && it.name.contains(sourceName, ignoreCase = true)
        } ?: categories.firstOrNull { it.name.equals("Salary", ignoreCase = true) }
            ?: categories.firstOrNull()

        val paymentId = database.withTransaction {
            val linkedTxId = if (alsoLogToLedger && matchedCategory != null && amount > 0.0) {
                val baseTitle = sourceName.trim().ifEmpty { "Income Payout" }
                val txNote = if (cleanNote.isNotEmpty()) "$baseTitle · $cleanNote" else baseTitle
                transactionDao().insertTransaction(
                    TransactionEntity(
                        amount = amount,
                        type = TransactionType.INCOME,
                        categoryId = matchedCategory.id,
                        note = txNote,
                        timestamp = receivedAt,
                        createdAt = System.currentTimeMillis()
                    )
                )
            } else null

            incomeSourceDao().insertPayment(
                IncomeSourcePaymentEntity(
                    sourceId = sourceId,
                    amount = amount,
                    receivedAt = receivedAt,
                    note = cleanNote,
                    linkedTransactionId = linkedTxId
                )
            )
        }
        if (alsoLogToLedger) {
            FinFlowGlanceWidget.requestUpdate(appContext)
        }
        paymentId
    }

    suspend fun deleteIncomeSourcePayment(paymentId: Long) = withContext(Dispatchers.IO) {
        var removedLedger = false
        database.withTransaction {
            val payment = incomeSourceDao().getPaymentByIdOnce(paymentId)
            payment?.linkedTransactionId?.let { txId ->
                transactionDao().deleteTransactionById(txId)
                removedLedger = true
            }
            incomeSourceDao().deletePaymentById(paymentId)
        }
        if (removedLedger) {
            FinFlowGlanceWidget.requestUpdate(appContext)
        }
    }

    // ---- Recurring Bills & Auto-Logging ----

    suspend fun saveRecurringBill(bill: RecurringBill): Long = withContext(Dispatchers.IO) {
        val normalized = bill.copy(
            title = bill.title.trim(),
            dueDayOfMonth = bill.dueDayOfMonth.coerceIn(1, 31),
            note = bill.note.trim()
        )
        if (normalized.id == 0L) {
            recurringBillDao().insertBill(normalized.toEntity())
        } else {
            recurringBillDao().updateBill(normalized.toEntity())
            normalized.id
        }
    }

    suspend fun deleteRecurringBill(id: Long) = withContext(Dispatchers.IO) {
        recurringBillDao().deleteBillById(id)
    }

    suspend fun logRecurringBillNow(bill: RecurringBill, force: Boolean = false): Long = withContext(Dispatchers.IO) {
        val yearMonth = currentYearMonthKey()
        if (!force && bill.lastLoggedYearMonth == yearMonth) {
            return@withContext -1L
        }
        val now = System.currentTimeMillis()
        val noteText = if (bill.note.isNotBlank()) "${bill.title} · ${bill.note}" else bill.title

        val txId = database.withTransaction {
            val insertedId = transactionDao().insertTransaction(
                TransactionEntity(
                    amount = bill.amount,
                    type = TransactionType.EXPENSE,
                    categoryId = bill.categoryId,
                    note = noteText,
                    timestamp = now,
                    createdAt = now
                )
            )
            recurringBillDao().markLoggedForYearMonth(bill.id, yearMonth)
            insertedId
        }
        evaluateBudgetThresholdsForCurrentMonth()
        FinFlowGlanceWidget.requestUpdate(appContext)
        txId
    }

    suspend fun processDueRecurringBills(): Int = withContext(Dispatchers.IO) {
        val cal = Calendar.getInstance()
        val currentDay = cal.get(Calendar.DAY_OF_MONTH)
        val currentYearMonth = currentYearMonthKey(cal)
        val bills = recurringBillDao().getAllBillsOnce().map { it.toDomain() }
        val dueBills = bills.filter {
            RecurringAndAlertEvaluator.isBillDueForAutoLog(
                bill = it,
                currentDayOfMonth = currentDay,
                currentYearMonth = currentYearMonth
            )
        }
        if (dueBills.isEmpty()) return@withContext 0

        val now = System.currentTimeMillis()
        database.withTransaction {
            dueBills.forEach { bill ->
                val noteText = if (bill.note.isNotBlank()) {
                    "Auto: ${bill.title} · ${bill.note}"
                } else {
                    "Auto: ${bill.title}"
                }
                transactionDao().insertTransaction(
                    TransactionEntity(
                        amount = bill.amount,
                        type = TransactionType.EXPENSE,
                        categoryId = bill.categoryId,
                        note = noteText,
                        timestamp = now,
                        createdAt = now
                    )
                )
                recurringBillDao().markLoggedForYearMonth(bill.id, currentYearMonth)
            }
        }

        val summary = dueBills.joinToString(", ") { it.title }
        ReminderNotificationHelper.showAutoBillLoggedNotification(
            context = appContext,
            count = dueBills.size,
            titlesSummary = summary
        )
        evaluateBudgetThresholdsForCurrentMonth()
        FinFlowGlanceWidget.requestUpdate(appContext)
        dueBills.size
    }

    // ---- Budget 80% / 100% Push Alerts ----

    suspend fun evaluateBudgetThresholdsForCurrentMonth() = withContext(Dispatchers.IO) {
        val prefs = preferencesDataStore.getPreferencesOnce()
        if (!prefs.monthlyBudgetsEnabled) return@withContext

        val budgets = budgetDao().getAllBudgetsOnce()
        if (budgets.isEmpty()) return@withContext

        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val yearMonth = currentYearMonthKey(cal)
        val (startMillis, endMillis) = Formatters.monthRangeMillis(year, month)

        val categories = categoryDao().getAllCategoriesOnce().associateBy { it.id }
        val monthExpenses = transactionDao().getAllTransactionsOnce()
            .filter { it.type == TransactionType.EXPENSE && it.timestamp in startMillis until endMillis }
            .groupBy { it.categoryId }
            .mapValues { (_, list) -> list.sumOf { it.amount } }

        val alertedKeys = prefs.alertedBudgetMilestones

        for (budget in budgets) {
            if (budget.monthlyLimit <= 0.0) continue
            val cat = categories[budget.categoryId]?.toDomain() ?: continue
            val spent = monthExpenses[budget.categoryId] ?: 0.0
            val status = CategoryBudgetStatus(
                category = cat,
                monthlyLimit = budget.monthlyLimit,
                spentAmount = spent,
                warningThresholdPercent = budget.warningThresholdPercent
            )
            val prevEntity = budgetAlertStateDao().getState(budget.categoryId, yearMonth)
            val dsKey100 = com.rootlocalghost.finflow.domain.model.UserPreferences.budgetMilestoneKey(yearMonth, budget.categoryId, 100)
            val dsKey80 = com.rootlocalghost.finflow.domain.model.UserPreferences.budgetMilestoneKey(yearMonth, budget.categoryId, 80)
            val dsPrevLevel = when {
                dsKey100 in alertedKeys -> BudgetAlertLevel.EXCEEDED_100
                dsKey80 in alertedKeys -> BudgetAlertLevel.WARNING_80
                else -> BudgetAlertLevel.NONE
            }
            val roomPrevLevel = BudgetAlertLevel.fromRank(prevEntity?.lastNotifiedRank ?: 0)
            val prevLevel = if (dsPrevLevel.rank >= roomPrevLevel.rank) dsPrevLevel else roomPrevLevel

            val triggeredLevel = RecurringAndAlertEvaluator.evaluateBudgetAlertTransition(
                status = status,
                previousLevel = prevLevel
            )

            if (triggeredLevel != null) {
                val milestonePercent = if (triggeredLevel == BudgetAlertLevel.EXCEEDED_100) 100 else 80
                val milestoneKey = com.rootlocalghost.finflow.domain.model.UserPreferences.budgetMilestoneKey(
                    yearMonth = yearMonth,
                    categoryId = budget.categoryId,
                    thresholdPercent = milestonePercent
                )
                preferencesDataStore.markBudgetMilestoneAlerted(milestoneKey)
                budgetAlertStateDao().upsertState(
                    BudgetAlertStateEntity(
                        categoryId = budget.categoryId,
                        yearMonth = yearMonth,
                        lastNotifiedRank = triggeredLevel.rank,
                        updatedAt = System.currentTimeMillis()
                    )
                )
                ReminderNotificationHelper.showBudgetAlertNotification(
                    context = appContext,
                    categoryId = cat.id,
                    categoryName = cat.name,
                    percentUsed = status.percentUsed,
                    isExceeded = triggeredLevel == BudgetAlertLevel.EXCEEDED_100,
                    spentFormatted = Formatters.formatMoney(spent, prefs.currencySymbol),
                    limitFormatted = Formatters.formatMoney(budget.monthlyLimit, prefs.currencySymbol)
                )
            } else if (!status.isNearingLimit && prevLevel != BudgetAlertLevel.NONE) {
                preferencesDataStore.clearBudgetMilestonesForCategory(yearMonth, budget.categoryId)
                budgetAlertStateDao().upsertState(
                    BudgetAlertStateEntity(
                        categoryId = budget.categoryId,
                        yearMonth = yearMonth,
                        lastNotifiedRank = BudgetAlertLevel.NONE.rank,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    // ---- Dual Backup: Portable JSON + Raw SQLite Snapshot ----

    suspend fun exportBackupToUri(context: Context, uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val categories = categoryDao().getAllCategoriesOnce()
            val transactions = transactionDao().getAllTransactionsOnce()
            val budgets = budgetDao().getAllBudgetsOnce()
            val debts = debtDao().getAllDebtsOnce()
            val debtPayments = debtPaymentDao().getAllPaymentsOnce()
            val adjustments = balanceAdjustmentDao().getAllAdjustmentsOnce()
            val incomeSources = incomeSourceDao().getAllSourcesOnce()
            val incomePayments = incomeSourceDao().getAllPaymentsOnce()
            val recurringBills = recurringBillDao().getAllBillsOnce()
            val expensePlans = expensePlanDao().getAllPlansWithItemsOnce()
            val wallets = walletDao().getAllWalletsOnce()
            val walletTransfers = walletDao().getAllTransfersOnce()
            val prefs = preferencesDataStore.getPreferencesOnce()
            val aiState = AiStateStore.getInstance(appContext).exportSnapshot()

            val payload = BackupPayload(
                schemaVersion = 8,
                exportedAt = System.currentTimeMillis(),
                categories = categories.map {
                    BackupCategoryDto(
                        id = it.id,
                        name = it.name,
                        iconKey = it.iconKey,
                        colorHex = it.colorHex,
                        type = it.type,
                        isDefault = it.isDefault
                    )
                },
                transactions = transactions.map {
                    BackupTransactionDto(
                        id = it.id,
                        amount = it.amount,
                        type = it.type,
                        categoryId = it.categoryId,
                        note = it.note,
                        timestamp = it.timestamp,
                        createdAt = it.createdAt,
                        refundOfTransactionId = it.refundOfTransactionId,
                        originalCurrencyCode = it.originalCurrencyCode,
                        originalAmount = it.originalAmount,
                        exchangeRate = it.exchangeRate
                    )
                },
                preferences = prefs.toBackupDto(),
                budgets = budgets.map {
                    BackupBudgetDto(
                        categoryId = it.categoryId,
                        monthlyLimit = it.monthlyLimit,
                        warningThresholdPercent = it.warningThresholdPercent,
                        updatedAt = it.updatedAt
                    )
                },
                debtsOwed = debts.map {
                    BackupDebtOwedDto(
                        id = it.id,
                        personName = it.personName,
                        totalAmount = it.totalAmount,
                        paidAmount = it.paidAmount,
                        direction = it.direction,
                        note = it.note,
                        dueDate = it.dueDate,
                        createdAt = it.createdAt,
                        isSettled = it.isSettled
                    )
                },
                balanceAdjustments = adjustments.map {
                    BackupBalanceAdjustmentDto(
                        id = it.id,
                        deltaAmount = it.deltaAmount,
                        note = it.note,
                        timestamp = it.timestamp
                    )
                },
                debtPayments = debtPayments.map {
                    BackupDebtPaymentDto(
                        id = it.id,
                        debtId = it.debtId,
                        amount = it.amount,
                        note = it.note,
                        paidAt = it.paidAt,
                        linkedTransactionId = it.linkedTransactionId
                    )
                },
                incomeSources = incomeSources.map {
                    BackupIncomeSourceDto(
                        id = it.id,
                        name = it.name,
                        expectedAmount = it.expectedAmount,
                        expectedStartDay = it.expectedStartDay,
                        expectedEndDay = it.expectedEndDay,
                        frequency = it.frequency,
                        note = it.note,
                        isActive = it.isActive,
                        createdAt = it.createdAt
                    )
                },
                incomeSourcePayments = incomePayments.map {
                    BackupIncomeSourcePaymentDto(
                        id = it.id,
                        sourceId = it.sourceId,
                        amount = it.amount,
                        receivedAt = it.receivedAt,
                        note = it.note,
                        linkedTransactionId = it.linkedTransactionId
                    )
                },
                recurringBills = recurringBills.map {
                    BackupRecurringBillDto(
                        id = it.id,
                        title = it.title,
                        amount = it.amount,
                        categoryId = it.categoryId,
                        dueDayOfMonth = it.dueDayOfMonth,
                        note = it.note,
                        autoLogEnabled = it.autoLogEnabled,
                        isActive = it.isActive,
                        lastLoggedYearMonth = it.lastLoggedYearMonth,
                        createdAt = it.createdAt
                    )
                },
                expensePlans = expensePlans.map { wrapper ->
                    BackupExpensePlanDto(
                        id = wrapper.plan.id,
                        title = wrapper.plan.title,
                        yearMonth = wrapper.plan.yearMonth,
                        totalBudgetAmount = wrapper.plan.totalBudgetAmount,
                        sourceNote = wrapper.plan.sourceNote,
                        aiRationale = wrapper.plan.aiRationale,
                        visualMode = wrapper.plan.visualMode,
                        isApplied = wrapper.plan.isApplied,
                        isActive = wrapper.plan.isActive,
                        refinementCount = wrapper.plan.refinementCount,
                        createdAt = wrapper.plan.createdAt,
                        updatedAt = wrapper.plan.updatedAt,
                        items = wrapper.items.map { item ->
                            BackupExpensePlanItemDto(
                                id = item.id,
                                planId = item.planId,
                                label = item.label,
                                bucket = item.bucket,
                                plannedAmount = item.plannedAmount,
                                categoryId = item.categoryId,
                                colorHex = item.colorHex,
                                sortOrder = item.sortOrder
                            )
                        }
                    )
                },
                wallets = wallets.map { w ->
                    BackupWalletDto(
                        id = w.id,
                        name = w.name,
                        type = w.type,
                        initialBalance = w.initialBalance,
                        colorHex = w.colorHex,
                        iconKey = w.iconKey,
                        isDefault = w.isDefault,
                        isArchived = w.isArchived,
                        createdAt = w.createdAt
                    )
                },
                walletTransfers = walletTransfers.map { t ->
                    BackupWalletTransferDto(
                        id = t.id,
                        fromWalletId = t.fromWalletId,
                        toWalletId = t.toWalletId,
                        amount = t.amount,
                        note = t.note,
                        timestamp = t.timestamp
                    )
                },
                aiState = aiState
            )

            val serialized = backupJson.encodeToString(BackupPayload.serializer(), payload)
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.bufferedWriter(Charsets.UTF_8).use { writer ->
                    writer.write(serialized)
                }
            } ?: error("Unable to open destination file for writing.")

            transactions.size
        }
    }

    suspend fun importBackupFromUri(context: Context, uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val rawJson = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } ?: error("Unable to open backup file for reading.")

            val payload = backupJson.decodeFromString(BackupPayload.serializer(), rawJson)
            require(payload.categories.isNotEmpty()) {
                "Backup file does not contain valid category records."
            }

            val validCategoryIds = payload.categories.map { it.id }.toSet()
            val safeTransactions = payload.transactions.filter { it.categoryId in validCategoryIds }
            val safeBudgets = payload.budgets.filter { it.categoryId in validCategoryIds }
            val safeBills = payload.recurringBills.filter { it.categoryId in validCategoryIds }
            val validDebtIds = payload.debtsOwed.map { it.id }.toSet()
            val safeDebtPayments = payload.debtPayments.filter { it.debtId in validDebtIds }
            val validSourceIds = payload.incomeSources.map { it.id }.toSet()
            val safeSourcePayments = payload.incomeSourcePayments.filter { it.sourceId in validSourceIds }

            database.withTransaction {
                budgetAlertStateDao().deleteAllStates()
                recurringBillDao().deleteAllBills()
                incomeSourceDao().deleteAllPayments()
                incomeSourceDao().deleteAllSources()
                debtPaymentDao().deleteAllPayments()
                balanceAdjustmentDao().deleteAllAdjustments()
                transactionDao().deleteAllTransactions()
                budgetDao().deleteAllBudgets()
                debtDao().deleteAllDebts()
                categoryDao().deleteAllCategories()

                categoryDao().insertCategories(
                    payload.categories.map {
                        CategoryEntity(
                            id = it.id,
                            name = it.name,
                            iconKey = it.iconKey,
                            colorHex = it.colorHex,
                            type = it.type,
                            isDefault = it.isDefault
                        )
                    }
                )
                transactionDao().insertTransactions(
                    safeTransactions.map {
                        TransactionEntity(
                            id = it.id,
                            amount = it.amount,
                            type = it.type,
                            categoryId = it.categoryId,
                            note = it.note,
                            timestamp = it.timestamp,
                            createdAt = it.createdAt,
                            refundOfTransactionId = it.refundOfTransactionId,
                            originalCurrencyCode = it.originalCurrencyCode,
                            originalAmount = it.originalAmount,
                            exchangeRate = it.exchangeRate
                        )
                    }
                )
                budgetDao().insertBudgets(
                    safeBudgets.map {
                        Budget(
                            categoryId = it.categoryId,
                            monthlyLimit = it.monthlyLimit,
                            warningThresholdPercent = it.warningThresholdPercent,
                            updatedAt = it.updatedAt
                        )
                    }
                )
                debtDao().insertDebts(
                    payload.debtsOwed.map {
                        Debt(
                            id = it.id,
                            personName = it.personName,
                            totalAmount = it.totalAmount,
                            paidAmount = it.paidAmount,
                            direction = it.direction,
                            note = it.note,
                            dueDate = it.dueDate,
                            createdAt = it.createdAt,
                            isSettled = it.isSettled
                        )
                    }
                )
                balanceAdjustmentDao().insertAdjustments(
                    payload.balanceAdjustments.map {
                        BalanceAdjustmentEntity(
                            id = it.id,
                            deltaAmount = it.deltaAmount,
                            note = it.note,
                            timestamp = it.timestamp
                        )
                    }
                )
                debtPaymentDao().insertPayments(
                    safeDebtPayments.map {
                        DebtPaymentEntity(
                            id = it.id,
                            debtId = it.debtId,
                            amount = it.amount,
                            note = it.note,
                            paidAt = it.paidAt,
                            linkedTransactionId = it.linkedTransactionId
                        )
                    }
                )
                incomeSourceDao().insertSources(
                    payload.incomeSources.map {
                        IncomeSourceEntity(
                            id = it.id,
                            name = it.name,
                            expectedAmount = it.expectedAmount,
                            expectedStartDay = it.expectedStartDay,
                            expectedEndDay = it.expectedEndDay,
                            frequency = it.frequency,
                            note = it.note,
                            isActive = it.isActive,
                            createdAt = it.createdAt
                        )
                    }
                )
                incomeSourceDao().insertPayments(
                    safeSourcePayments.map {
                        IncomeSourcePaymentEntity(
                            id = it.id,
                            sourceId = it.sourceId,
                            amount = it.amount,
                            receivedAt = it.receivedAt,
                            note = it.note,
                            linkedTransactionId = it.linkedTransactionId
                        )
                    }
                )
                recurringBillDao().insertBills(
                    safeBills.map {
                        RecurringBillEntity(
                            id = it.id,
                            title = it.title,
                            amount = it.amount,
                            categoryId = it.categoryId,
                            dueDayOfMonth = it.dueDayOfMonth,
                            note = it.note,
                            autoLogEnabled = it.autoLogEnabled,
                            isActive = it.isActive,
                            lastLoggedYearMonth = it.lastLoggedYearMonth,
                            createdAt = it.createdAt
                        )
                    }
                )
            }

            deduplicateCategoriesInDb()

            if (payload.expensePlans.isNotEmpty()) {
                database.withTransaction {
                    expensePlanDao().deleteAllPlans()
                    payload.expensePlans.forEach { planDto ->
                        val insertedId = expensePlanDao().insertPlan(
                            ExpensePlanEntity(
                                id = planDto.id,
                                title = planDto.title,
                                yearMonth = planDto.yearMonth,
                                totalBudgetAmount = planDto.totalBudgetAmount,
                                sourceNote = planDto.sourceNote,
                                aiRationale = planDto.aiRationale,
                                visualMode = planDto.visualMode,
                                isApplied = planDto.isApplied,
                                isActive = planDto.isActive,
                                refinementCount = planDto.refinementCount,
                                createdAt = planDto.createdAt,
                                updatedAt = planDto.updatedAt
                            )
                        )
                        if (planDto.items.isNotEmpty()) {
                            expensePlanDao().insertItems(
                                planDto.items.mapIndexed { idx, item ->
                                    ExpensePlanItemEntity(
                                        id = 0L,
                                        planId = insertedId,
                                        label = item.label,
                                        bucket = item.bucket,
                                        plannedAmount = item.plannedAmount,
                                        categoryId = item.categoryId?.takeIf { it in validCategoryIds },
                                        colorHex = item.colorHex,
                                        sortOrder = item.sortOrder.takeIf { it >= 0 } ?: idx
                                    )
                                }
                            )
                        }
                    }
                }
            }

            if (payload.wallets.isNotEmpty()) {
                database.withTransaction {
                    walletDao().deleteAllTransfers()
                    walletDao().deleteAllWallets()
                    walletDao().insertWallets(
                        payload.wallets.map { w ->
                            WalletEntity(
                                id = w.id,
                                name = w.name,
                                type = w.type,
                                initialBalance = w.initialBalance,
                                colorHex = w.colorHex,
                                iconKey = w.iconKey,
                                isDefault = w.isDefault,
                                isArchived = w.isArchived,
                                createdAt = w.createdAt
                            )
                        }
                    )
                    val validWalletIds = payload.wallets.map { it.id }.toSet()
                    val safeTransfers = payload.walletTransfers.filter {
                        it.fromWalletId in validWalletIds && it.toWalletId in validWalletIds && it.amount > 0.0
                    }
                    if (safeTransfers.isNotEmpty()) {
                        walletDao().insertTransfers(
                            safeTransfers.map { t ->
                                WalletTransferEntity(
                                    id = t.id,
                                    fromWalletId = t.fromWalletId,
                                    toWalletId = t.toWalletId,
                                    amount = t.amount,
                                    note = t.note,
                                    timestamp = t.timestamp
                                )
                            }
                        )
                    }
                }
            }

            payload.preferences?.let { prefsDto ->
                preferencesDataStore.restoreFromBackup(prefsDto)
            }

            payload.aiState?.let { restoredAiState ->
                AiStateStore.getInstance(appContext).restore(restoredAiState)
            }

            evaluateBudgetThresholdsForCurrentMonth()
            FinFlowGlanceWidget.requestUpdate(appContext)
            safeTransactions.size
        }
    }

    suspend fun exportSqliteBackupToUri(context: Context, uri: Uri): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            database.checkpointWal()
            val dbFile = FinFlowDatabase.getDatabaseFile(context)
            require(dbFile.exists()) { "FinFlow database file is not initialized yet." }

            context.contentResolver.openOutputStream(uri)?.use { output ->
                dbFile.inputStream().use { input ->
                    input.copyTo(output)
                }
            } ?: error("Unable to open destination file for SQLite snapshot.")

            dbFile.length()
        }
    }

    suspend fun importSqliteBackupFromUri(context: Context, uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "finflow_restore_candidate_${System.currentTimeMillis()}.db")
        try {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: error("Unable to open selected SQLite snapshot.")

                FinFlowDatabase.validateCandidateSqliteFile(tempFile)
                val freshDb = FinFlowDatabase.replaceWithVerifiedDatabaseFile(context, tempFile)
                database = freshDb
                dbRevision.value += 1

                ensureDefaultCategories()
                evaluateBudgetThresholdsForCurrentMonth()
                val txCount = transactionDao().getAllTransactionsOnce().size
                FinFlowGlanceWidget.requestUpdate(appContext)
                txCount
            }
        } finally {
            tempFile.delete()
        }
    }

    suspend fun restoreSqliteBackupFromFile(context: Context, candidateFile: File): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(candidateFile.exists() && candidateFile.isFile) {
                    "Backup snapshot no longer exists."
                }
                FinFlowDatabase.validateCandidateSqliteFile(candidateFile)
                val freshDb = FinFlowDatabase.replaceWithVerifiedDatabaseFile(context, candidateFile)
                database = freshDb
                dbRevision.value += 1

                ensureDefaultCategories()
                LocalAutoBackupManager.loadCompanionMeta(candidateFile)?.let { meta ->
                    meta.preferences?.let { preferencesDataStore.restoreFromBackup(it) }
                    meta.aiState?.let { AiStateStore.getInstance(appContext).restore(it) }
                }
                evaluateBudgetThresholdsForCurrentMonth()
                val txCount = transactionDao().getAllTransactionsOnce().size
                FinFlowGlanceWidget.requestUpdate(appContext)
                txCount
            }
        }

    companion object {
        private fun normalizeCatName(name: String): String =
            name.trim().lowercase().replace(Regex("\\s+"), " ")

        fun deduplicateCategoryList(categories: List<Category>): List<Category> {
            return categories.distinctBy { it.type to normalizeCatName(it.name) }
        }

        fun currentYearMonthKey(cal: Calendar = Calendar.getInstance()): String {
            return String.format(
                Locale.US,
                "%04d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1
            )
        }
    }
}
