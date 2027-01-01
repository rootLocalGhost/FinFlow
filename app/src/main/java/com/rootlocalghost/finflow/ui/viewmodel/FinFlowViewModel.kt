package com.rootlocalghost.finflow.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rootlocalghost.finflow.BuildConfig
import com.rootlocalghost.finflow.FinFlowApplication
import com.rootlocalghost.finflow.data.ai.AiSessionTokenStats
import com.rootlocalghost.finflow.data.local.AiStateStore
import com.rootlocalghost.finflow.data.local.LocalAutoBackupManager
import com.rootlocalghost.finflow.data.local.PersistedPinnedCard
import com.rootlocalghost.finflow.data.local.PersistedStudioNote
import com.rootlocalghost.finflow.domain.model.AiMemoryFact
import com.rootlocalghost.finflow.domain.model.UserFinancialProfile
import com.rootlocalghost.finflow.domain.model.Wallet
import com.rootlocalghost.finflow.domain.model.WalletTransfer
import com.rootlocalghost.finflow.domain.model.WalletWithBalance
import com.rootlocalghost.finflow.domain.util.DeterministicBudgetMath
import com.rootlocalghost.finflow.domain.model.ExpensePlan
import com.rootlocalghost.finflow.domain.model.ExpensePlanItemWithActual
import com.rootlocalghost.finflow.domain.model.ExpensePlanWithActuals
import com.rootlocalghost.finflow.domain.model.PlanVisualMode
import com.rootlocalghost.finflow.ui.components.MoneyStudioUiState
import com.rootlocalghost.finflow.ui.components.StudioTurnNote
import kotlinx.coroutines.launch
import com.rootlocalghost.finflow.data.ai.ByokGeminiClient
import com.rootlocalghost.finflow.data.preferences.PreferencesDataStore
import com.rootlocalghost.finflow.data.repository.FinanceRepository
import com.rootlocalghost.finflow.domain.model.AccentPalette
import com.rootlocalghost.finflow.domain.model.AppFontStyle
import com.rootlocalghost.finflow.domain.model.BalanceAdjustment
import com.rootlocalghost.finflow.domain.model.BalanceCardAnimation
import com.rootlocalghost.finflow.domain.model.BalanceCardGradientPreset
import com.rootlocalghost.finflow.domain.model.Category
import com.rootlocalghost.finflow.domain.model.CategoryBreakdown
import com.rootlocalghost.finflow.domain.model.CategoryBudget
import com.rootlocalghost.finflow.domain.model.CategoryBudgetStatus
import com.rootlocalghost.finflow.domain.model.CustomNotificationConfig
import com.rootlocalghost.finflow.domain.model.DebtDirection
import com.rootlocalghost.finflow.domain.model.DebtOwed
import com.rootlocalghost.finflow.domain.model.DebtPayment
import com.rootlocalghost.finflow.domain.model.FinancialAdvisorySummary
import com.rootlocalghost.finflow.domain.model.GeminiModelTier
import com.rootlocalghost.finflow.domain.model.HomeSection
import com.rootlocalghost.finflow.domain.model.IncomeFrequency
import com.rootlocalghost.finflow.domain.model.IncomeSource
import com.rootlocalghost.finflow.domain.model.IncomeSourcePayment
import com.rootlocalghost.finflow.domain.model.IncomeSourceStatusSummary
import com.rootlocalghost.finflow.domain.model.MonthSummary
import com.rootlocalghost.finflow.domain.model.MonthlyCashFlowPoint
import com.rootlocalghost.finflow.domain.model.NavTabId
import com.rootlocalghost.finflow.domain.model.PaletteStyle
import com.rootlocalghost.finflow.domain.model.RecurringBill
import com.rootlocalghost.finflow.domain.model.RecurringBillWithCategory
import com.rootlocalghost.finflow.domain.model.SavingsGoal
import com.rootlocalghost.finflow.domain.model.ThemeMode
import com.rootlocalghost.finflow.domain.model.Transaction
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.model.TransactionWithCategory
import com.rootlocalghost.finflow.domain.model.UserPreferences
import com.rootlocalghost.finflow.domain.util.FinancialAdvisoryEngine
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.domain.util.IncomeScheduleCalculator
import com.rootlocalghost.finflow.domain.util.ParsedReceiptTransaction
import com.rootlocalghost.finflow.domain.util.ParsedVoiceTransaction
import com.rootlocalghost.finflow.domain.util.VoiceTransactionParser
import com.rootlocalghost.finflow.security.GeminiKeyVaultStatus
import com.rootlocalghost.finflow.security.TinkGeminiKeyVault
import com.rootlocalghost.finflow.worker.ReminderNotificationHelper
import com.rootlocalghost.finflow.worker.ReminderScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Calendar
import java.util.Locale

data class YearMonthSelection(
    val year: Int,
    val month: Int // 0-based Calendar.MONTH
)

data class QuickEntrySheetState(
    val isVisible: Boolean = false,
    val editingTransaction: Transaction? = null,
    val initialType: TransactionType = TransactionType.EXPENSE
)

enum class OverdraftFundingSource {
    FROM_SAVINGS,
    LOG_INCOME,
    BORROWED_DEBT,
    EXTERNAL_BALANCE,
    SKIP_ALLOW_NEGATIVE
}

sealed interface PendingOverdraftAction {
    data class SaveTransaction(val transaction: Transaction) : PendingOverdraftAction
    data class PayDebt(
        val debt: DebtOwed,
        val amount: Double,
        val note: String,
        val alsoLogToLedger: Boolean
    ) : PendingOverdraftAction
    data class LogRecurringBill(val bill: RecurringBill) : PendingOverdraftAction
    data class AddBalanceAdjustment(val deltaAmount: Double, val note: String) : PendingOverdraftAction
}

data class PendingOverdraftPrompt(
    val action: PendingOverdraftAction,
    val actionTitle: String,
    val currentBalance: Double,
    val projectedBalance: Double,
    val shortfallAmount: Double,
    val availableSavings: Double
)

sealed interface GeminiTestState {
    data object Testing : GeminiTestState
    data class Success(val message: String) : GeminiTestState
    data class Error(val message: String) : GeminiTestState
}

data class FinFlowUiState(
    val isPreferencesLoaded: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val selectedMonth: YearMonthSelection = currentYearMonth(),
    val monthSummary: MonthSummary = MonthSummary(
        year = currentYearMonth().year,
        month = currentYearMonth().month
    ),
    val monthTransactions: List<TransactionWithCategory> = emptyList(),
    val allTransactions: List<TransactionWithCategory> = emptyList(),
    val monthAdjustments: List<BalanceAdjustment> = emptyList(),
    val categories: List<Category> = emptyList(),
    val expenseBreakdown: List<CategoryBreakdown> = emptyList(),
    val incomeBreakdown: List<CategoryBreakdown> = emptyList(),
    val savingsBreakdown: List<CategoryBreakdown> = emptyList(),
    val cashFlowTrend: List<MonthlyCashFlowPoint> = emptyList(),
    val categoryBudgets: List<CategoryBudgetStatus> = emptyList(),
    val nearingBudgetAlerts: List<CategoryBudgetStatus> = emptyList(),
    val rawBudgetsByCategoryId: Map<Long, CategoryBudget> = emptyMap(),
    val debtsOwed: List<DebtOwed> = emptyList(),
    val debtPaymentsByDebtId: Map<Long, List<DebtPayment>> = emptyMap(),
    val totalOwedToMe: Double = 0.0,
    val totalIOweOthers: Double = 0.0,
    val incomeSourceSummaries: List<IncomeSourceStatusSummary> = emptyList(),
    val totalExpectedMonthlyIncome: Double = 0.0,
    val totalReceivedIncomeSources: Double = 0.0,
    val recurringBills: List<RecurringBillWithCategory> = emptyList(),
    val hasGeminiKey: Boolean = false,
    val maskedGeminiKeyPreview: String = "",
    val geminiKeyTestStatus: GeminiTestState? = null,
    val isRefreshingGeminiModels: Boolean = false,
    val financialAdvisory: FinancialAdvisorySummary = FinancialAdvisorySummary(
        spendingHeadline = "Analyzing cash flow",
        spendingGuidance = "Log income, budgets, or debts to unlock personalized guidance.",
        safeDiscretionaryBudget = 0.0,
        debtRecommendations = emptyList()
    ),
    val searchQuery: String = "",
    val ledgerFilterType: TransactionType? = null
) {
    val netDebtBalance: Double
        get() = totalOwedToMe - totalIOweOthers

    val filteredLedgerTransactions: List<TransactionWithCategory>
        get() {
            val (startMillis, endMillis) = Formatters.monthRangeMillis(selectedMonth.year, selectedMonth.month)
            return allTransactions.filter { item ->
                val inSelectedMonth = item.transaction.timestamp in startMillis until endMillis
                val matchesType = ledgerFilterType == null || item.transaction.type == ledgerFilterType
                val q = searchQuery.trim()
                val matchesQuery = q.isEmpty() ||
                    item.category.name.contains(q, ignoreCase = true) ||
                    item.transaction.note.contains(q, ignoreCase = true)
                inSelectedMonth && matchesType && matchesQuery
            }
        }

    fun buildFinancialContextSnapshot(): String {
        val sym = preferences.currencySymbol
        val monthLabel = Formatters.formatMonthYear(selectedMonth.year, selectedMonth.month)
        val topCategories = expenseBreakdown.take(5).joinToString(", ") {
            "${it.category.name}: ${Formatters.formatMoney(it.totalAmount, sym)} (${it.percentage.toInt()}%)"
        }.ifEmpty { "None yet" }

        val budgetAlertsText = when {
            !preferences.monthlyBudgetsEnabled -> "Optional monthly category budgets are turned off."
            categoryBudgets.isEmpty() -> "No monthly category budgets set."
            else -> categoryBudgets.take(6).joinToString("; ") {
                "${it.category.name}: ${Formatters.formatMoney(it.spentAmount, sym)} / ${Formatters.formatMoney(it.monthlyLimit, sym)} (${it.percentUsed}%)"
            }
        }

        val activeOwedToMe = debtsOwed.filter {
            !it.isSettled && it.direction == DebtDirection.OWED_BY_OTHERS && it.remainingAmount > 0.0
        }
        val activeIOwe = debtsOwed.filter {
            !it.isSettled && it.direction == DebtDirection.OWED_TO_OTHERS && it.remainingAmount > 0.0
        }
        val owedToMeText = if (activeOwedToMe.isEmpty()) {
            "None"
        } else {
            "${Formatters.formatMoney(totalOwedToMe, sym)} (" +
                activeOwedToMe.take(6).joinToString(", ") {
                    val due = it.dueDate?.let { d -> " due ${Formatters.formatDateChip(d)}" } ?: ""
                    "${it.personName}: ${Formatters.formatMoney(it.remainingAmount, sym)} left$due"
                } + ")"
        }
        val iOweText = if (activeIOwe.isEmpty()) {
            "None"
        } else {
            "${Formatters.formatMoney(totalIOweOthers, sym)} (" +
                activeIOwe.take(6).joinToString(", ") {
                    val due = it.dueDate?.let { d -> " due ${Formatters.formatDateChip(d)}" } ?: ""
                    "${it.personName}: ${Formatters.formatMoney(it.remainingAmount, sym)} left$due"
                } + ")"
        }

        val incomeSourcesText = if (incomeSourceSummaries.isEmpty()) {
            "None configured yet"
        } else {
            incomeSourceSummaries.joinToString("; ") { s ->
                "${s.source.name}: expected ${Formatters.formatMoney(s.source.expectedAmount, sym)} (${s.windowLabel}), received this month ${Formatters.formatMoney(s.receivedThisMonth, sym)}, status=${s.cycleStatus.label}"
            }
        }

        val availableCategoriesText = categories.groupBy { it.type }.entries.joinToString(" | ") { (type, list) ->
            "${type.label}: ${list.joinToString(", ") { it.name }}"
        }

        return """
            User's live FinFlow snapshot for $monthLabel (Currency: ${preferences.currencyCode} $sym):
            - Current Account Balance: ${Formatters.formatMoney(monthSummary.netBalance, sym)} (Carried-over Opening Balance: ${Formatters.formatMoney(monthSummary.openingBalance, sym)}, Month Adjustments: ${Formatters.formatMoney(monthSummary.balanceAdjustments, sym, showSign = true)})
            - Month Income: ${Formatters.formatMoney(monthSummary.totalIncome, sym)}
            - Month Expense: ${Formatters.formatMoney(monthSummary.totalExpense, sym)}
            - Cumulative Savings: ${Formatters.formatMoney(monthSummary.cumulativeSavings, sym)} (This Month: ${Formatters.formatMoney(monthSummary.totalSavings, sym)}, Savings rate: ${monthSummary.savingsRate.toInt()}%)
            - Safe Discretionary Spend Headroom: ${Formatters.formatMoney(financialAdvisory.safeDiscretionaryBudget, sym)}
            - Top Spending Categories: $topCategories
            - Monthly Budgets: $budgetAlertsText
            - Recurring Income Sources & Payout Windows: $incomeSourcesText
            - Money Owed to User: $owedToMeText
            - Money User Owes Others: $iOweText
            - Net Debt Balance: ${Formatters.formatMoney(netDebtBalance, sym)}
            - Available Categories: $availableCategoriesText
        """.trimIndent()
    }
}

sealed interface UiEvent {
    data class ShowMessage(val message: String) : UiEvent
    data class TransactionDeleted(val deleted: Transaction) : UiEvent
}

fun currentYearMonth(): YearMonthSelection {
    val cal = Calendar.getInstance()
    return YearMonthSelection(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH)
    )
}

private data class ExtraDomainBundle(
    val adjustments: List<BalanceAdjustment>,
    val debtPayments: List<DebtPayment>,
    val incomeSources: List<IncomeSource>,
    val incomeSourcePayments: List<IncomeSourcePayment>,
    val recurringBills: List<RecurringBillWithCategory>,
    val aiAdvisoryInsight: String?,
    val isAiAdvisoryLoading: Boolean,
    val keyVaultStatus: GeminiKeyVaultStatus,
    val geminiTestState: GeminiTestState?,
    val isRefreshingModels: Boolean
)

class FinFlowViewModel(
    application: Application,
    private val repository: FinanceRepository,
    private val preferencesDataStore: PreferencesDataStore,
    private val keyVault: TinkGeminiKeyVault,
    private val geminiClient: ByokGeminiClient
) : AndroidViewModel(application) {

    private val _selectedMonth = MutableStateFlow(currentYearMonth())
    private val _searchQuery = MutableStateFlow("")
    private val _ledgerFilterType = MutableStateFlow<TransactionType?>(null)
    private val aiStateStore = AiStateStore.getInstance(application)
    private val _aiAdvisoryInsight = MutableStateFlow<String?>(aiStateStore.current.smartAdvisoryInsight)
    private val _isAiAdvisoryLoading = MutableStateFlow(false)
    private val _geminiKeyTestStatus = MutableStateFlow<GeminiTestState?>(null)
    private val _isRefreshingGeminiModels = MutableStateFlow(false)

    private val _quickEntrySheet = MutableStateFlow(QuickEntrySheetState())
    val quickEntrySheet: StateFlow<QuickEntrySheetState> = _quickEntrySheet.asStateFlow()

    private val _pendingOverdraftPrompt = MutableStateFlow<PendingOverdraftPrompt?>(null)
    val pendingOverdraftPrompt: StateFlow<PendingOverdraftPrompt?> = _pendingOverdraftPrompt.asStateFlow()

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()
    private var backgroundedAtElapsedMs: Long = 0L

    private val moneyStudioController = MoneyStudioController(
        context = application,
        repository = repository,
        preferencesDataStore = preferencesDataStore,
        geminiClient = geminiClient,
        aiStateStore = aiStateStore
    )
    private val _studioVisualMode = MutableStateFlow(PlanVisualMode.PIE)
    private val _studioProactivePrompt = MutableStateFlow<String?>(null)
    private val _studioLoading = MutableStateFlow(false)
    private val _studioError = MutableStateFlow<String?>(null)
    private val _studioLastBadge = MutableStateFlow<String?>(null)

    val sessionTokenStats: StateFlow<AiSessionTokenStats> = geminiClient.sessionTokenStats
    val aiStateSnapshot = aiStateStore.state

    val allWalletTransfers: StateFlow<List<WalletTransfer>> = repository.allWalletTransfers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val walletBalances: StateFlow<List<WalletWithBalance>> = combine(
        repository.allWallets,
        repository.allWalletTransfers,
        repository.allTransactions,
        repository.allBalanceAdjustments
    ) { wallets, transfers, allTx, allAdj ->
        val netLedgerDelta = allTx.sumOf {
            when (it.transaction.type) {
                TransactionType.INCOME -> it.transaction.amount
                TransactionType.EXPENSE, TransactionType.SAVINGS -> -it.transaction.amount
            }
        } + allAdj.sumOf { it.deltaAmount }
        DeterministicBudgetMath.computeWalletBalances(
            wallets = wallets,
            transfers = transfers,
            defaultWalletDelta = netLedgerDelta
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun saveWallet(wallet: Wallet) = viewModelScope.launch {
        repository.saveWallet(wallet)
        _events.emit(UiEvent.ShowMessage("Saved wallet ${wallet.name}"))
    }

    fun setDefaultWallet(walletId: Long) = viewModelScope.launch {
        repository.setDefaultWallet(walletId)
        _events.emit(UiEvent.ShowMessage("Updated default wallet"))
    }

    fun deleteWallet(walletId: Long) = viewModelScope.launch {
        repository.deleteWallet(walletId)
        _events.emit(UiEvent.ShowMessage("Removed wallet"))
    }

    fun recordWalletTransfer(fromId: Long, toId: Long, amount: Double, note: String) = viewModelScope.launch {
        repository.recordWalletTransfer(fromId, toId, amount, note)
            .onSuccess { _events.emit(UiEvent.ShowMessage("Transfer recorded")) }
            .onFailure { err -> _events.emit(UiEvent.ShowMessage(err.message ?: "Transfer failed")) }
    }

    fun deleteWalletTransfer(transferId: Long) = viewModelScope.launch {
        repository.deleteWalletTransfer(transferId)
        _events.emit(UiEvent.ShowMessage("Removed transfer"))
    }

    init {
        viewModelScope.launch {
            repository.ensureDefaultWallet()
            aiStateStore.syncWithRoom()
        }
    }

    fun saveFinancialProfile(profile: UserFinancialProfile) = viewModelScope.launch {
        aiStateStore.updateFinancialProfile(profile)
        _events.emit(UiEvent.ShowMessage("Saved AI financial profile"))
    }

    fun addAiMemoryFact(text: String, category: String) = viewModelScope.launch {
        aiStateStore.addMemoryFact(text = text, category = category, source = "user")
        _events.emit(UiEvent.ShowMessage("Added AI memory rule"))
    }

    fun deleteAiMemoryFact(factId: String) = viewModelScope.launch {
        aiStateStore.removeMemoryFact(factId)
        _events.emit(UiEvent.ShowMessage("Removed AI memory rule"))
    }

    val pinnedExpensePlans: StateFlow<List<ExpensePlanWithActuals>> = combine(
        repository.allExpensePlans,
        repository.allTransactions,
        _selectedMonth,
        aiStateStore.state
    ) { plans, allTx, selMonth, persistedAi ->
        val pinnedIds = persistedAi.moneyStudioPinnedPlanIds.toSet()
        if (pinnedIds.isEmpty()) return@combine emptyList()
        val (mStart, mEnd) = Formatters.monthRangeMillis(selMonth.year, selMonth.month)
        val spentByCategory = allTx
            .filter {
                it.transaction.timestamp in mStart until mEnd &&
                    it.transaction.type != TransactionType.INCOME
            }
            .groupBy { it.transaction.categoryId }
            .mapValues { (_, list) -> list.sumOf { it.transaction.amount } }
        plans.filter { it.id in pinnedIds }.map { p ->
            ExpensePlanWithActuals(
                plan = p,
                items = p.items.map { item ->
                    val actual = item.categoryId?.let { spentByCategory[it] } ?: 0.0
                    ExpensePlanItemWithActual(item = item, actualAmount = actual)
                }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val moneyStudioState: StateFlow<MoneyStudioUiState> = combine(
        combine(repository.activeExpensePlan, repository.allTransactions, _selectedMonth) { plan, allTx, selMonth ->
            Triple(plan, allTx, selMonth)
        },
        combine(_studioVisualMode, _studioProactivePrompt, _studioLoading) { mode, prompt, loading ->
            Triple(mode, prompt, loading)
        },
        combine(_studioError, _studioLastBadge, aiStateStore.state) { err, badge, persistedAi ->
            Triple(err, badge, persistedAi)
        }
    ) { (plan, allTx, selMonth), (mode, prompt, loading), (err, badge, persistedAi) ->
        val planWithActuals = plan?.let { p ->
            val (mStart, mEnd) = Formatters.monthRangeMillis(selMonth.year, selMonth.month)
            val spentByCategory = allTx
                .filter {
                    it.transaction.timestamp in mStart until mEnd &&
                        it.transaction.type != TransactionType.INCOME
                }
                .groupBy { it.transaction.categoryId }
                .mapValues { (_, list) -> list.sumOf { it.transaction.amount } }
            ExpensePlanWithActuals(
                plan = p,
                items = p.items.map { item ->
                    val actual = item.categoryId?.let { spentByCategory[it] } ?: 0.0
                    ExpensePlanItemWithActual(item = item, actualAmount = actual)
                }
            )
        }
        val persistedNotes = persistedAi.moneyStudioNotes.map { n ->
            StudioTurnNote(isUser = n.isUser, text = n.text, badge = n.badge)
        }
        MoneyStudioUiState(
            activePlan = planWithActuals,
            selectedVisualMode = mode,
            proactivePromptText = prompt,
            isLoading = loading,
            errorText = err,
            lastBadge = badge ?: persistedAi.moneyStudioNotes.lastOrNull { !it.isUser }?.badge,
            recentNotes = persistedNotes,
            pinnedPlanIds = persistedAi.moneyStudioPinnedPlanIds.toSet(),
            pinnedCards = persistedAi.moneyStudioPinnedCards
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MoneyStudioUiState()
    )

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private val prefsWithLoadState: StateFlow<Pair<Boolean, UserPreferences>> =
        preferencesDataStore.preferencesFlow
            .combine(MutableStateFlow(true)) { prefs, _ -> true to prefs }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = false to UserPreferences()
            )

    private val budgetsAndDebts = combine(
        repository.allCategoryBudgets,
        repository.allDebtsOwed
    ) { budgets, debts -> budgets to debts }

    private val incomeAndBillsBundle = combine(
        repository.allIncomeSources,
        repository.allIncomeSourcePayments,
        repository.allRecurringBills
    ) { sources, payments, bills -> Triple(sources, payments, bills) }

    private val aiAndVaultBundle = combine(
        _aiAdvisoryInsight,
        _isAiAdvisoryLoading,
        keyVault.keyStatusFlow,
        _geminiKeyTestStatus,
        _isRefreshingGeminiModels
    ) { insight, loading, vaultStatus, testState, refreshingModels ->
        AiAndVaultHolder(insight, loading, vaultStatus, testState, refreshingModels)
    }

    private val extraDomainBundle = combine(
        repository.allBalanceAdjustments,
        repository.allDebtPayments,
        incomeAndBillsBundle,
        aiAndVaultBundle
    ) { adjustments, debtPayments, (sources, sourcePayments, bills), aiVault ->
        ExtraDomainBundle(
            adjustments = adjustments,
            debtPayments = debtPayments,
            incomeSources = sources,
            incomeSourcePayments = sourcePayments,
            recurringBills = bills,
            aiAdvisoryInsight = aiVault.aiInsight,
            isAiAdvisoryLoading = aiVault.aiLoading,
            keyVaultStatus = aiVault.vaultStatus,
            geminiTestState = aiVault.testState,
            isRefreshingModels = aiVault.isRefreshingModels
        )
    }

    private val baseDataBundle = combine(
        prefsWithLoadState,
        repository.allTransactions,
        repository.allCategories,
        _selectedMonth,
        budgetsAndDebts
    ) { loadedPrefs, allTx, categories, selectedMonth, budgetsDebts ->
        BaseDataHolder(loadedPrefs, allTx, categories, Triple(selectedMonth, "", null), budgetsDebts)
    }

    private val coreUiState = combine(
        baseDataBundle,
        extraDomainBundle
    ) { base, extra ->
        val (loaded, prefs) = base.loadedPrefs
        val allTx = base.allTransactions
        val categories = base.categories
        val (selectedMonth, _, _) = base.filter
        val (budgets, debts) = base.budgetsDebts

        val (startMillis, endMillis) = Formatters.monthRangeMillis(selectedMonth.year, selectedMonth.month)
        val priorTx = allTx.filter { it.transaction.timestamp < startMillis }
        val priorAdjSum = extra.adjustments
            .filter { it.timestamp < startMillis }
            .sumOf { it.deltaAmount }
        val priorIncome = priorTx
            .filter { it.transaction.type == TransactionType.INCOME }
            .sumOf { it.transaction.amount }
        val priorExpense = priorTx
            .filter { it.transaction.type == TransactionType.EXPENSE }
            .sumOf { it.transaction.amount }
        val priorSavings = priorTx
            .filter { it.transaction.type == TransactionType.SAVINGS }
            .sumOf { it.transaction.amount }
        val priorSavingsWithdrawn = extra.adjustments
            .filter { it.timestamp < startMillis && it.note.startsWith(SAVINGS_WITHDRAWAL_PREFIX) }
            .sumOf { it.deltaAmount.coerceAtLeast(0.0) }
        val openingBalance = (priorIncome - priorExpense - priorSavings) + priorAdjSum

        val monthTx = allTx.filter { it.transaction.timestamp in startMillis until endMillis }
        val monthAdj = extra.adjustments.filter { it.timestamp in startMillis until endMillis }
        val adjustmentSum = monthAdj.sumOf { it.deltaAmount }
        val monthSavingsWithdrawn = monthAdj
            .filter { it.note.startsWith(SAVINGS_WITHDRAWAL_PREFIX) }
            .sumOf { it.deltaAmount.coerceAtLeast(0.0) }

        val totalIncome = monthTx
            .filter { it.transaction.type == TransactionType.INCOME && it.transaction.refundOfTransactionId == null }
            .sumOf { it.transaction.amount }
        val monthRefunds = monthTx
            .filter { it.transaction.type == TransactionType.INCOME && it.transaction.refundOfTransactionId != null }
            .sumOf { it.transaction.amount }
        val totalExpense = (monthTx
            .filter { it.transaction.type == TransactionType.EXPENSE }
            .sumOf { it.transaction.amount } - monthRefunds).coerceAtLeast(0.0)
        val totalSavings = monthTx
            .filter { it.transaction.type == TransactionType.SAVINGS }
            .sumOf { it.transaction.amount }

        val summary = MonthSummary(
            year = selectedMonth.year,
            month = selectedMonth.month,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            totalSavings = totalSavings,
            balanceAdjustments = adjustmentSum,
            openingBalance = openingBalance,
            cumulativeSavings = (priorSavings + totalSavings - priorSavingsWithdrawn - monthSavingsWithdrawn).coerceAtLeast(0.0)
        )

        val expenseBreakdown = computeBreakdown(monthTx, TransactionType.EXPENSE)
        val incomeBreakdown = computeBreakdown(monthTx, TransactionType.INCOME)
        val savingsBreakdown = computeBreakdown(monthTx, TransactionType.SAVINGS)
        val trend = computeSixMonthTrend(allTx, selectedMonth)

        val spentByCategoryId = monthTx
            .filter { it.transaction.type == TransactionType.EXPENSE }
            .groupBy { it.transaction.categoryId }
            .mapValues { (_, list) -> list.sumOf { it.transaction.amount } }

        val categoryById = categories.associateBy { it.id }
        val budgetStatuses = budgets.mapNotNull { budget ->
            val category = categoryById[budget.categoryId] ?: return@mapNotNull null
            CategoryBudgetStatus(
                category = category,
                monthlyLimit = budget.monthlyLimit,
                spentAmount = spentByCategoryId[budget.categoryId] ?: 0.0,
                warningThresholdPercent = budget.warningThresholdPercent
            )
        }.sortedByDescending { it.progressFraction }

        val nearingAlerts = budgetStatuses.filter { it.isNearingLimit }
        val totalOwedToMe = debts
            .filter { !it.isSettled && it.direction == DebtDirection.OWED_BY_OTHERS }
            .sumOf { it.remainingAmount }
        val totalIOweOthers = debts
            .filter { !it.isSettled && it.direction == DebtDirection.OWED_TO_OTHERS }
            .sumOf { it.remainingAmount }

        val paymentsByDebtId = extra.debtPayments.groupBy { it.debtId }

        val incomeSummaries = extra.incomeSources.map { source ->
            IncomeScheduleCalculator.summarizeSource(
                source = source,
                allPayments = extra.incomeSourcePayments,
                year = selectedMonth.year,
                month = selectedMonth.month
            )
        }
        val expectedMonthlyIncome = extra.incomeSources
            .filter { it.isActive }
            .sumOf { it.expectedAmount }
        val receivedIncomeSources = incomeSummaries.sumOf { it.receivedThisMonth }

        val advisory = FinancialAdvisoryEngine.buildAdvisory(
            monthSummary = summary,
            currencySymbol = prefs.currencySymbol,
            budgetStatuses = budgetStatuses,
            debts = debts,
            incomeSummaries = incomeSummaries
        ).copy(
            aiEnhancedInsight = extra.aiAdvisoryInsight,
            isAiLoading = extra.isAiAdvisoryLoading
        )

        FinFlowUiState(
            isPreferencesLoaded = loaded,
            preferences = prefs,
            selectedMonth = selectedMonth,
            monthSummary = summary,
            monthTransactions = monthTx,
            allTransactions = allTx,
            monthAdjustments = monthAdj,
            categories = categories,
            expenseBreakdown = expenseBreakdown,
            incomeBreakdown = incomeBreakdown,
            savingsBreakdown = savingsBreakdown,
            cashFlowTrend = trend,
            categoryBudgets = budgetStatuses,
            nearingBudgetAlerts = nearingAlerts,
            rawBudgetsByCategoryId = budgets.associateBy { it.categoryId },
            debtsOwed = debts,
            debtPaymentsByDebtId = paymentsByDebtId,
            totalOwedToMe = totalOwedToMe,
            totalIOweOthers = totalIOweOthers,
            incomeSourceSummaries = incomeSummaries,
            totalExpectedMonthlyIncome = expectedMonthlyIncome,
            totalReceivedIncomeSources = receivedIncomeSources,
            recurringBills = extra.recurringBills,
            hasGeminiKey = extra.keyVaultStatus.hasApiKey,
            maskedGeminiKeyPreview = extra.keyVaultStatus.maskedPreview,
            geminiKeyTestStatus = extra.geminiTestState,
            isRefreshingGeminiModels = extra.isRefreshingModels,
            financialAdvisory = advisory
        )
    }.flowOn(Dispatchers.Default)

    val uiState: StateFlow<FinFlowUiState> = combine(
        coreUiState,
        _searchQuery,
        _ledgerFilterType
    ) { state, query, filterType ->
        state.copy(searchQuery = query, ledgerFilterType = filterType)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FinFlowUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultCategories()
        }
    }

    fun markUnlocked() {
        _isUnlocked.value = true
        backgroundedAtElapsedMs = 0L
    }

    fun onAppBackgrounded() {
        if (uiState.value.preferences.biometricLockEnabled && _isUnlocked.value) {
            backgroundedAtElapsedMs = android.os.SystemClock.elapsedRealtime()
        }
        val app = getApplication<FinFlowApplication>()
        app.applicationScope.launch {
            LocalAutoBackupManager.createAutoBackupIfDue(app)
        }
    }

    fun onAppForegrounded() {
        val bgAt = backgroundedAtElapsedMs
        backgroundedAtElapsedMs = 0L
        if (bgAt > 0L && uiState.value.preferences.biometricLockEnabled) {
            val elapsed = android.os.SystemClock.elapsedRealtime() - bgAt
            if (elapsed >= 30_000L) {
                _isUnlocked.value = false
            }
        }
    }

    fun openQuickEntry(
        initialType: TransactionType = TransactionType.EXPENSE,
        editing: Transaction? = null
    ) {
        _quickEntrySheet.value = QuickEntrySheetState(
            isVisible = true,
            editingTransaction = editing,
            initialType = editing?.type ?: initialType
        )
    }

    fun closeQuickEntry() {
        _quickEntrySheet.value = _quickEntrySheet.value.copy(isVisible = false, editingTransaction = null)
    }

    fun previousMonth() {
        val cur = _selectedMonth.value
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, cur.year)
            set(Calendar.MONTH, cur.month)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, -1)
        }
        _selectedMonth.value = YearMonthSelection(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
    }

    fun nextMonth() {
        val cur = _selectedMonth.value
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, cur.year)
            set(Calendar.MONTH, cur.month)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, 1)
        }
        _selectedMonth.value = YearMonthSelection(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
    }

    fun jumpToCurrentMonth() {
        _selectedMonth.value = currentYearMonth()
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateLedgerFilter(type: TransactionType?) {
        _ledgerFilterType.value = type
    }

    private val mutationMutex = Mutex()

    /**
     * Computes true cumulative balance and cumulative savings up through the end of
     * [targetTimestamp]'s calendar month, avoiding selectedMonth mismatch bugs.
     */
    private suspend fun computeMonthBalanceAndSavings(targetTimestamp: Long): Pair<Double, Double> {
        val allTx = repository.allTransactions.first()
        val allAdj = repository.allBalanceAdjustments.first()
        val cal = Calendar.getInstance().apply { timeInMillis = targetTimestamp }
        val (_, endOfTargetMonth) = Formatters.monthRangeMillis(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH)
        )
        var income = 0.0
        var expense = 0.0
        var savings = 0.0
        allTx.forEach { item ->
            val tx = item.transaction
            if (tx.timestamp < endOfTargetMonth) {
                when (tx.type) {
                    TransactionType.INCOME -> income += tx.amount
                    TransactionType.EXPENSE -> expense += tx.amount
                    TransactionType.SAVINGS -> savings += tx.amount
                }
            }
        }
        var adjustments = 0.0
        var savingsWithdrawn = 0.0
        allAdj.forEach { adj ->
            if (adj.timestamp < endOfTargetMonth) {
                adjustments += adj.deltaAmount
                if (adj.note.startsWith(SAVINGS_WITHDRAWAL_PREFIX) && adj.deltaAmount > 0.0) {
                    savingsWithdrawn += adj.deltaAmount
                }
            }
        }
        val netBalance = (income - expense - savings) + adjustments
        val availableSavings = (savings - savingsWithdrawn).coerceAtLeast(0.0)
        return netBalance to availableSavings
    }

    fun saveTransaction(
        id: Long = 0L,
        amount: Double,
        type: TransactionType,
        categoryId: Long,
        note: String,
        timestamp: Long,
        refundOfTransactionId: Long? = null,
        originalCurrencyCode: String? = null,
        originalAmount: Double? = null,
        exchangeRate: Double? = null
    ) {
        if (amount <= 0.0) return
        val existingTx = if (id != 0L) uiState.value.allTransactions.firstOrNull { it.transaction.id == id }?.transaction else null
        val tx = Transaction(
            id = id,
            amount = amount,
            type = type,
            categoryId = categoryId,
            note = note.trim(),
            timestamp = timestamp,
            createdAt = existingTx?.createdAt ?: System.currentTimeMillis(),
            refundOfTransactionId = refundOfTransactionId ?: existingTx?.refundOfTransactionId,
            originalCurrencyCode = originalCurrencyCode ?: existingTx?.originalCurrencyCode,
            originalAmount = originalAmount ?: existingTx?.originalAmount,
            exchangeRate = exchangeRate ?: existingTx?.exchangeRate
        )
        viewModelScope.launch {
            mutationMutex.withLock {
                val currentState = uiState.value
                val oldImpact = when (existingTx?.type) {
                    TransactionType.INCOME -> existingTx.amount
                    TransactionType.EXPENSE, TransactionType.SAVINGS -> -existingTx.amount
                    null -> 0.0
                }
                val newImpact = when (type) {
                    TransactionType.INCOME -> amount
                    TransactionType.EXPENSE, TransactionType.SAVINGS -> -amount
                }
                val delta = newImpact - oldImpact
                val (targetBal, targetSavings) = computeMonthBalanceAndSavings(timestamp)
                val projected = targetBal + delta

                if (delta < 0.0 && projected < -0.005) {
                    val catName = currentState.categories.firstOrNull { it.id == categoryId }?.name ?: type.label
                    val title = if (note.isNotBlank()) "${note.trim()} ($catName)" else catName
                    _pendingOverdraftPrompt.value = PendingOverdraftPrompt(
                        action = PendingOverdraftAction.SaveTransaction(tx),
                        actionTitle = title,
                        currentBalance = targetBal,
                        projectedBalance = projected,
                        shortfallAmount = (-projected).coerceAtMost(-delta),
                        availableSavings = targetSavings
                    )
                    closeQuickEntry()
                    return@withLock
                }

                repository.saveTransaction(tx)
                closeQuickEntry()
                val label = if (id == 0L) "Logged ${type.label.lowercase()}" else "Updated ${type.label.lowercase()}"
                _events.emit(UiEvent.ShowMessage(label))
                if (id == 0L && type == TransactionType.INCOME && currentState.preferences.aiProactivePromptsEnabled) {
                    val catName = currentState.categories.firstOrNull { it.id == categoryId }?.name ?: "Income"
                    triggerMoneyAllocationPrompt(amount = amount, sourceName = note.trim().ifEmpty { catName })
                }
            }
        }
    }

    fun dismissOverdraftPrompt() {
        _pendingOverdraftPrompt.value = null
    }

    fun resolveOverdraft(source: OverdraftFundingSource, borrowerName: String = "") {
        val prompt = _pendingOverdraftPrompt.value ?: return
        _pendingOverdraftPrompt.value = null
        val now = System.currentTimeMillis()
        val currentState = uiState.value

        viewModelScope.launch {
            when (source) {
                OverdraftFundingSource.FROM_SAVINGS -> {
                    val draw = prompt.shortfallAmount.coerceAtMost(prompt.availableSavings)
                    if (draw > 0.0) {
                        repository.addBalanceAdjustment(
                            deltaAmount = draw,
                            note = "$SAVINGS_WITHDRAWAL_PREFIX Covered ${prompt.actionTitle}"
                        )
                        // Keep Savings Goals in sync with savings withdrawal
                        var remainingToDeduct = draw
                        val updatedGoals = currentState.preferences.savingsGoals.map { goal ->
                            if (remainingToDeduct > 0.0 && goal.currentAmount > 0.0) {
                                val deduct = remainingToDeduct.coerceAtMost(goal.currentAmount)
                                remainingToDeduct -= deduct
                                goal.copy(currentAmount = (goal.currentAmount - deduct).coerceAtLeast(0.0))
                            } else goal
                        }
                        preferencesDataStore.setSavingsGoals(updatedGoals)
                    }
                    if (draw + 0.005 < prompt.shortfallAmount) {
                        val uncovered = prompt.shortfallAmount - draw
                        _events.emit(
                            UiEvent.ShowMessage(
                                "Savings covered ${Formatters.formatMoney(draw, currentState.preferences.currencySymbol)}; ${Formatters.formatMoney(uncovered, currentState.preferences.currencySymbol)} remains negative"
                            )
                        )
                    }
                }
                OverdraftFundingSource.LOG_INCOME -> {
                    val incomeCats = currentState.categories.filter { it.type == TransactionType.INCOME }
                    val catId = incomeCats.firstOrNull { it.name.equals("Salary", ignoreCase = true) }?.id
                        ?: incomeCats.firstOrNull()?.id
                    if (catId != null) {
                        repository.saveTransaction(
                            Transaction(
                                amount = prompt.shortfallAmount,
                                type = TransactionType.INCOME,
                                categoryId = catId,
                                note = "Cash inflow · Covered ${prompt.actionTitle}",
                                timestamp = now
                            )
                        )
                    } else {
                        repository.addBalanceAdjustment(
                            deltaAmount = prompt.shortfallAmount,
                            note = "Cash inflow · Covered ${prompt.actionTitle}"
                        )
                    }
                }
                OverdraftFundingSource.BORROWED_DEBT -> {
                    val person = borrowerName.trim().ifEmpty { "Friend / Loan" }
                    repository.saveDebtOwed(
                        DebtOwed(
                            personName = person,
                            totalAmount = prompt.shortfallAmount,
                            direction = DebtDirection.OWED_TO_OTHERS,
                            note = "Borrowed for ${prompt.actionTitle}"
                        )
                    )
                    repository.addBalanceAdjustment(
                        deltaAmount = prompt.shortfallAmount,
                        note = "Borrowed from $person"
                    )
                }
                OverdraftFundingSource.EXTERNAL_BALANCE -> {
                    repository.addBalanceAdjustment(
                        deltaAmount = prompt.shortfallAmount,
                        note = "External cash / starting balance"
                    )
                }
                OverdraftFundingSource.SKIP_ALLOW_NEGATIVE -> Unit
            }

            when (val act = prompt.action) {
                is PendingOverdraftAction.SaveTransaction -> {
                    repository.saveTransaction(act.transaction)
                    val label = if (act.transaction.id == 0L) {
                        "Logged ${act.transaction.type.label.lowercase()}"
                    } else {
                        "Updated ${act.transaction.type.label.lowercase()}"
                    }
                    _events.emit(UiEvent.ShowMessage(label))
                }
                is PendingOverdraftAction.PayDebt -> {
                    val updated = repository.recordPartialDebtPayment(
                        debt = act.debt,
                        paymentAmount = act.amount,
                        note = act.note,
                        alsoLogToLedger = act.alsoLogToLedger
                    )
                    val msg = if (updated.isSettled) {
                        "You settled your balance with ${act.debt.personName}"
                    } else {
                        "Recorded repayment to ${act.debt.personName}"
                    }
                    _events.emit(UiEvent.ShowMessage(msg))
                }
                is PendingOverdraftAction.LogRecurringBill -> {
                    val txId = repository.logRecurringBillNow(act.bill, force = true)
                    if (txId > 0L) {
                        _events.emit(UiEvent.ShowMessage("Logged bill \"${act.bill.title}\""))
                    }
                }
                is PendingOverdraftAction.AddBalanceAdjustment -> {
                    repository.addBalanceAdjustment(act.deltaAmount, act.note)
                    _events.emit(UiEvent.ShowMessage("Balance adjusted"))
                }
            }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction.id)
            _events.emit(UiEvent.TransactionDeleted(transaction))
        }
    }

    fun restoreDeletedTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.saveTransaction(transaction.copy(id = 0L))
        }
    }

    /**
     * Records a full or partial refund linked to an existing expense transaction.
     * Offsets totalExpense without inflating totalIncome.
     */
    fun recordExpenseRefund(
        originalExpense: Transaction,
        refundAmount: Double,
        note: String = ""
    ) {
        if (originalExpense.type != TransactionType.EXPENSE || refundAmount <= 0.0) return
        viewModelScope.launch {
            mutationMutex.withLock {
                val state = uiState.value
                val alreadyRefunded = state.allTransactions
                    .filter { it.transaction.refundOfTransactionId == originalExpense.id }
                    .sumOf { it.transaction.amount }
                val remainingRefundable = (originalExpense.amount - alreadyRefunded).coerceAtLeast(0.0)
                val clamped = refundAmount.coerceIn(0.0, remainingRefundable)
                if (clamped <= 0.0) {
                    _events.emit(UiEvent.ShowMessage("This expense is already fully refunded"))
                    return@withLock
                }
                val incomeFallbackCatId = state.categories.firstOrNull { it.type == TransactionType.INCOME }?.id
                    ?: originalExpense.categoryId
                val baseLabel = if (originalExpense.note.isNotBlank()) {
                    "Refund · ${originalExpense.note}"
                } else {
                    "Refund"
                }
                val fullNote = if (note.isNotBlank()) "$baseLabel (${note.trim()})" else baseLabel
                repository.saveTransaction(
                    Transaction(
                        amount = clamped,
                        type = TransactionType.INCOME,
                        categoryId = incomeFallbackCatId,
                        note = fullNote,
                        timestamp = System.currentTimeMillis(),
                        refundOfTransactionId = originalExpense.id
                    )
                )
                _events.emit(
                    UiEvent.ShowMessage(
                        "Recorded refund of ${Formatters.formatMoney(clamped, state.preferences.currencySymbol)}"
                    )
                )
            }
        }
    }

    fun addCustomCategory(
        name: String,
        iconKey: String,
        colorHex: Long,
        type: TransactionType,
        onCreated: (Long) -> Unit = {}
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            val newId = repository.addCategory(
                Category(
                    name = cleanName,
                    iconKey = iconKey,
                    colorHex = colorHex,
                    type = type,
                    isDefault = false
                )
            )
            onCreated(newId)
            _events.emit(UiEvent.ShowMessage("Category \"$cleanName\" ready"))
        }
    }

    // Balance Adjustments
    fun addBalanceAdjustment(deltaAmount: Double, note: String) {
        if (deltaAmount == 0.0) return
        viewModelScope.launch {
            mutationMutex.withLock {
                if (deltaAmount < 0.0) {
                    val (targetBal, targetSavings) = computeMonthBalanceAndSavings(System.currentTimeMillis())
                    val projected = targetBal + deltaAmount
                    if (projected < -0.005) {
                        _pendingOverdraftPrompt.value = PendingOverdraftPrompt(
                            action = PendingOverdraftAction.AddBalanceAdjustment(deltaAmount, note),
                            actionTitle = note.trim().ifEmpty { "Balance Adjustment" },
                            currentBalance = targetBal,
                            projectedBalance = projected,
                            shortfallAmount = (-projected).coerceAtMost(-deltaAmount),
                            availableSavings = targetSavings
                        )
                        return@withLock
                    }
                }
                repository.addBalanceAdjustment(deltaAmount, note)
                val label = if (deltaAmount > 0) "Balance added" else "Balance adjusted"
                _events.emit(UiEvent.ShowMessage(label))
            }
        }
    }

    fun deleteBalanceAdjustment(id: Long) {
        viewModelScope.launch {
            repository.deleteBalanceAdjustment(id)
            _events.emit(UiEvent.ShowMessage("Balance adjustment removed"))
        }
    }

    // Monthly Category Budgets
    fun saveCategoryBudget(
        categoryId: Long,
        monthlyLimit: Double,
        warningThresholdPercent: Int
    ) {
        if (monthlyLimit <= 0.0) return
        viewModelScope.launch {
            repository.upsertCategoryBudget(
                CategoryBudget(
                    categoryId = categoryId,
                    monthlyLimit = monthlyLimit,
                    warningThresholdPercent = warningThresholdPercent.coerceIn(50, 100),
                    updatedAt = System.currentTimeMillis()
                )
            )
            _events.emit(UiEvent.ShowMessage("Monthly budget limit saved"))
        }
    }

    fun removeCategoryBudget(categoryId: Long) {
        viewModelScope.launch {
            repository.deleteCategoryBudget(categoryId)
            _events.emit(UiEvent.ShowMessage("Budget limit removed"))
        }
    }

    // Savings Goals / Envelopes
    fun upsertSavingsGoal(goal: SavingsGoal) {
        val cleanTitle = goal.title.trim()
        if (cleanTitle.isEmpty() || goal.targetAmount <= 0.0) return
        viewModelScope.launch {
            val current = uiState.value.preferences.savingsGoals
            val exists = current.any { it.id == goal.id }
            val updated = if (exists) {
                current.map { if (it.id == goal.id) goal.copy(title = cleanTitle) else it }
            } else {
                val nextId = if (goal.id != 0L) goal.id else maxOf(
                    (current.maxOfOrNull { it.id } ?: 0L) + 1L,
                    System.currentTimeMillis()
                )
                current + goal.copy(id = nextId, title = cleanTitle)
            }
            preferencesDataStore.setSavingsGoals(updated)
            _events.emit(UiEvent.ShowMessage(if (exists) "Updated ${cleanTitle}" else "Created goal ${cleanTitle}"))
        }
    }

    fun contributeToSavingsGoal(
        goalId: Long,
        amount: Double,
        alsoLogSavingsTx: Boolean = true
    ) {
        if (amount <= 0.0) return
        viewModelScope.launch {
            val current = uiState.value.preferences.savingsGoals
            val targetGoal = current.firstOrNull { it.id == goalId } ?: return@launch
            val updated = current.map {
                if (it.id == goalId) it.copy(currentAmount = (it.currentAmount + amount).coerceAtLeast(0.0))
                else it
            }
            preferencesDataStore.setSavingsGoals(updated)
            if (alsoLogSavingsTx) {
                val savingsCat = uiState.value.categories.firstOrNull { it.type == TransactionType.SAVINGS }
                    ?: uiState.value.categories.firstOrNull()
                if (savingsCat != null) {
                    repository.saveTransaction(
                        Transaction(
                            amount = amount,
                            type = TransactionType.SAVINGS,
                            categoryId = savingsCat.id,
                            note = "Goal: ${targetGoal.title}",
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
            }
            _events.emit(UiEvent.ShowMessage("Added to ${targetGoal.title}"))
        }
    }

    fun deleteSavingsGoal(goalId: Long) {
        viewModelScope.launch {
            val current = uiState.value.preferences.savingsGoals
            val removed = current.firstOrNull { it.id == goalId }
            preferencesDataStore.setSavingsGoals(current.filterNot { it.id == goalId })
            if (removed != null) {
                _events.emit(UiEvent.ShowMessage("Removed ${removed.title}"))
            }
        }
    }

    // Debts & Partial Payments
    fun saveDebtOwed(
        id: Long = 0L,
        personName: String,
        totalAmount: Double,
        paidAmount: Double = 0.0,
        direction: DebtDirection = DebtDirection.OWED_BY_OTHERS,
        note: String = "",
        dueDate: Long? = null
    ) {
        val cleanName = personName.trim()
        if (cleanName.isEmpty() || totalAmount <= 0.0) return
        viewModelScope.launch {
            val safePaid = paidAmount.coerceIn(0.0, totalAmount)
            val settled = safePaid >= totalAmount - 0.005
            repository.saveDebtOwed(
                DebtOwed(
                    id = id,
                    personName = cleanName,
                    totalAmount = totalAmount,
                    paidAmount = safePaid,
                    direction = direction,
                    note = note.trim(),
                    dueDate = dueDate,
                    isSettled = settled
                )
            )
            val msg = when {
                id != 0L -> "Updated $cleanName"
                direction == DebtDirection.OWED_BY_OTHERS -> "Added $cleanName (owes you)"
                else -> "Added $cleanName (you owe)"
            }
            _events.emit(UiEvent.ShowMessage(msg))
        }
    }

    fun recordDebtPayment(
        debt: DebtOwed,
        paymentAmount: Double,
        note: String = "",
        alsoLogToLedger: Boolean = true
    ) {
        val effectivePayment = paymentAmount.coerceIn(0.0, debt.remainingAmount)
        if (effectivePayment <= 0.0) return
        viewModelScope.launch {
            mutationMutex.withLock {
                val (currentBal, availableSavings) = computeMonthBalanceAndSavings(System.currentTimeMillis())
                val projected = currentBal - effectivePayment
                if (alsoLogToLedger && debt.direction == DebtDirection.OWED_TO_OTHERS && projected < -0.005) {
                    _pendingOverdraftPrompt.value = PendingOverdraftPrompt(
                        action = PendingOverdraftAction.PayDebt(debt, effectivePayment, note, true),
                        actionTitle = "Repay ${debt.personName}",
                        currentBalance = currentBal,
                        projectedBalance = projected,
                        shortfallAmount = (-projected).coerceAtMost(effectivePayment),
                        availableSavings = availableSavings
                    )
                    return@withLock
                }
                val updated = repository.recordPartialDebtPayment(
                    debt = debt,
                    paymentAmount = effectivePayment,
                    note = note,
                    alsoLogToLedger = alsoLogToLedger
                )
                val msg = when {
                    updated.isSettled && debt.direction == DebtDirection.OWED_BY_OTHERS ->
                        "${debt.personName} has paid you back in full"
                    updated.isSettled ->
                        "You settled your balance with ${debt.personName}"
                    debt.direction == DebtDirection.OWED_BY_OTHERS ->
                        "Recorded payment from ${debt.personName}"
                    else ->
                        "Recorded repayment to ${debt.personName}"
                }
                _events.emit(UiEvent.ShowMessage(msg))
            }
        }
    }

    fun reopenDebt(debt: DebtOwed) {
        viewModelScope.launch {
            repository.reopenDebt(debt)
            _events.emit(UiEvent.ShowMessage("Reopened ${debt.personName}"))
        }
    }

    fun deleteDebtOwed(debt: DebtOwed) {
        viewModelScope.launch {
            repository.deleteDebtOwed(debt.id)
            _events.emit(UiEvent.ShowMessage("Removed ${debt.personName}"))
        }
    }

    // Income Sources & Flexible Payout Windows
    fun saveIncomeSource(
        id: Long = 0L,
        name: String,
        expectedAmount: Double,
        expectedStartDay: Int,
        expectedEndDay: Int,
        frequency: IncomeFrequency,
        note: String,
        isActive: Boolean = true
    ) {
        val clean = name.trim()
        if (clean.isEmpty() || expectedAmount <= 0.0) return
        viewModelScope.launch {
            repository.saveIncomeSource(
                IncomeSource(
                    id = id,
                    name = clean,
                    expectedAmount = expectedAmount,
                    expectedStartDay = expectedStartDay.coerceIn(1, 31),
                    expectedEndDay = expectedEndDay.coerceIn(expectedStartDay.coerceIn(1, 31), 31),
                    frequency = frequency,
                    note = note.trim(),
                    isActive = isActive
                )
            )
            _events.emit(
                UiEvent.ShowMessage(
                    if (id == 0L) "Added income source \"$clean\"" else "Updated \"$clean\""
                )
            )
        }
    }

    fun toggleIncomeSourceActive(source: IncomeSource) {
        viewModelScope.launch {
            repository.saveIncomeSource(source.copy(isActive = !source.isActive))
        }
    }

    fun deleteIncomeSource(source: IncomeSource) {
        viewModelScope.launch {
            repository.deleteIncomeSource(source.id)
            _events.emit(UiEvent.ShowMessage("Removed ${source.name}"))
        }
    }

    fun logIncomeSourcePayment(
        source: IncomeSource,
        amount: Double,
        receivedAt: Long,
        note: String,
        alsoLogToLedger: Boolean = true
    ) {
        if (amount <= 0.0) return
        viewModelScope.launch {
            repository.logIncomeSourcePayment(
                sourceId = source.id,
                amount = amount,
                receivedAt = receivedAt,
                note = note,
                alsoLogToLedger = alsoLogToLedger,
                sourceName = source.name
            )
            _events.emit(UiEvent.ShowMessage("Logged payout for ${source.name}"))
            if (uiState.value.preferences.aiProactivePromptsEnabled) {
                triggerMoneyAllocationPrompt(amount = amount, sourceName = source.name)
            }
        }
    }

    fun deleteIncomeSourcePayment(paymentId: Long) {
        viewModelScope.launch {
            repository.deleteIncomeSourcePayment(paymentId)
            _events.emit(UiEvent.ShowMessage("Removed payout log"))
        }
    }

    // Smart Advisory Gemini Refresh & Receipt/Voice BYOK Helpers
    fun refreshAiAdvisoryInsight() {
        if (_isAiAdvisoryLoading.value) return
        if (!uiState.value.hasGeminiKey) {
            viewModelScope.launch {
                _events.emit(UiEvent.ShowMessage("Add your Gemini API key in Settings to unlock AI insights"))
            }
            return
        }
        val snapshot = uiState.value.buildFinancialContextSnapshot()
        val modelId = uiState.value.preferences.effectiveGeminiModelId
        viewModelScope.launch {
            _isAiAdvisoryLoading.value = true
            try {
                FinancialAdvisoryEngine.generateGeminiAdvisoryInsight(
                    snapshotPrompt = snapshot,
                    geminiClient = geminiClient,
                    modelId = modelId
                )
                    .onSuccess { text ->
                        _aiAdvisoryInsight.value = text
                        aiStateStore.recordSmartAdvisory(insightMarkdown = text, userPrompt = null)
                    }
                    .onFailure { err ->
                        _events.emit(
                            UiEvent.ShowMessage(
                                err.localizedMessage ?: "Unable to fetch Gemini advisory right now"
                            )
                        )
                    }
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isAiAdvisoryLoading.value = false
            }
        }
    }

    fun refineAiAdvisory(userFeedback: String) {
        val clean = userFeedback.trim()
        if (clean.isEmpty() || _isAiAdvisoryLoading.value) return
        if (!uiState.value.hasGeminiKey) {
            viewModelScope.launch {
                _events.emit(UiEvent.ShowMessage("Add your Gemini API key in Settings to refine plans"))
            }
            return
        }
        val snapshot = uiState.value.buildFinancialContextSnapshot()
        val previous = _aiAdvisoryInsight.value ?: uiState.value.financialAdvisory.spendingGuidance
        val modelId = uiState.value.preferences.effectiveGeminiModelId
        viewModelScope.launch {
            _isAiAdvisoryLoading.value = true
            try {
                FinancialAdvisoryEngine.refineGeminiAdvisoryInsight(
                    snapshotPrompt = snapshot,
                    previousInsight = previous,
                    userFeedback = clean,
                    geminiClient = geminiClient,
                    modelId = modelId
                )
                    .onSuccess { text ->
                        _aiAdvisoryInsight.value = text
                        aiStateStore.recordSmartAdvisory(insightMarkdown = text, userPrompt = clean)
                    }
                    .onFailure { err ->
                        _events.emit(
                            UiEvent.ShowMessage(
                                err.localizedMessage ?: "Unable to refine advisory right now"
                            )
                        )
                    }
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isAiAdvisoryLoading.value = false
            }
        }
    }

    suspend fun parseVoiceSmart(transcript: String): ParsedVoiceTransaction {
        return VoiceTransactionParser.parseSmart(
            transcript = transcript,
            categories = uiState.value.categories,
            geminiClient = geminiClient,
            modelId = uiState.value.preferences.effectiveGeminiModelId
        )
    }

    suspend fun parseVoiceAudioFile(audioFile: java.io.File): Result<ParsedVoiceTransaction> {
        return VoiceTransactionParser.parseVoiceAudio(
            audioFile = audioFile,
            categories = uiState.value.categories,
            geminiClient = geminiClient,
            modelId = uiState.value.preferences.effectiveGeminiModelId
        )
    }

    suspend fun parseReceiptFromUri(uri: Uri): Result<ParsedReceiptTransaction> {
        return VoiceTransactionParser.parseReceiptImage(
            context = getApplication(),
            imageUri = uri,
            categories = uiState.value.categories,
            geminiClient = geminiClient,
            modelId = uiState.value.preferences.effectiveGeminiModelId
        )
    }

    // BYOK Gemini API Key & Dynamic Model Selector
    fun saveGeminiApiKey(rawKey: String) = viewModelScope.launch {
        _geminiKeyTestStatus.value = null
        keyVault.saveApiKey(rawKey)
            .onSuccess {
                _geminiKeyTestStatus.value = GeminiTestState.Success("Key encrypted & saved locally")
                _events.emit(UiEvent.ShowMessage("Gemini API key encrypted and saved"))
                refreshGeminiModels(silent = true)
            }
            .onFailure { err ->
                _geminiKeyTestStatus.value = GeminiTestState.Error(err.message ?: "Invalid API key")
            }
    }

    fun clearGeminiApiKey() = viewModelScope.launch {
        keyVault.clearApiKey()
        _geminiKeyTestStatus.value = null
        _aiAdvisoryInsight.value = null
        _events.emit(UiEvent.ShowMessage("Gemini API key cleared"))
    }

    fun testGeminiConnection(candidateKey: String? = null) = viewModelScope.launch {
        _geminiKeyTestStatus.value = GeminiTestState.Testing
        val modelId = uiState.value.preferences.effectiveGeminiModelId
        geminiClient.testConnection(candidateKey = candidateKey, modelId = modelId)
            .onSuccess { msg ->
                _geminiKeyTestStatus.value = GeminiTestState.Success(msg)
            }
            .onFailure { err ->
                _geminiKeyTestStatus.value = GeminiTestState.Error(
                    err.localizedMessage ?: "Connection test failed"
                )
            }
    }

    fun refreshGeminiModels(silent: Boolean = false) {
        if (_isRefreshingGeminiModels.value) return
        viewModelScope.launch {
            _isRefreshingGeminiModels.value = true
            try {
                geminiClient.fetchAvailableModels()
                    .onSuccess { models ->
                        preferencesDataStore.setCachedGeminiModels(models)
                        val currentId = uiState.value.preferences.effectiveGeminiModelId
                        if (models.none { it.modelId == currentId }) {
                            preferencesDataStore.setSelectedGeminiModelId(models.first().modelId)
                        }
                        if (!silent) {
                            _events.emit(UiEvent.ShowMessage("Loaded ${models.size} Gemini models"))
                        }
                    }
                    .onFailure { err ->
                        if (!silent) {
                            _events.emit(
                                UiEvent.ShowMessage(err.localizedMessage ?: "Could not fetch Gemini models")
                            )
                        }
                    }
            } finally {
                _isRefreshingGeminiModels.value = false
            }
        }
    }

    fun dismissGeminiTestStatus() {
        _geminiKeyTestStatus.value = null
    }

    fun setGeminiModelTier(tier: GeminiModelTier) = viewModelScope.launch {
        preferencesDataStore.setGeminiModelTier(tier)
    }

    fun setSelectedGeminiModelId(modelId: String) = viewModelScope.launch {
        preferencesDataStore.setSelectedGeminiModelId(modelId)
    }

    fun setHarmonizeCategoryColors(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setHarmonizeCategoryColors(enabled)
    }

    fun setBalanceCardAnimation(animation: BalanceCardAnimation) = viewModelScope.launch {
        preferencesDataStore.setBalanceCardAnimation(animation)
    }

    fun setBalanceCardGradientPreset(preset: BalanceCardGradientPreset) = viewModelScope.launch {
        preferencesDataStore.setBalanceCardGradientPreset(preset)
    }

    fun setBalanceCardCustomGradient(
        color1Hex: Long,
        color2Hex: Long,
        color3Hex: Long,
        useThreeStops: Boolean,
        angleDeg: Float
    ) = viewModelScope.launch {
        preferencesDataStore.setBalanceCardCustomGradient(
            color1Hex = color1Hex,
            color2Hex = color2Hex,
            color3Hex = color3Hex,
            useThreeStops = useThreeStops,
            angleDeg = angleDeg
        )
    }

    fun markWhatsNewSeen() = viewModelScope.launch {
        preferencesDataStore.setLastSeenVersionCode(BuildConfig.VERSION_CODE)
    }

    fun setHomeSectionVisible(section: HomeSection, visible: Boolean) = viewModelScope.launch {
        preferencesDataStore.setHomeSectionVisible(section, visible)
    }

    fun setHomeSectionOrder(order: List<HomeSection>) = viewModelScope.launch {
        preferencesDataStore.setHomeSectionOrder(order)
    }

    fun applyHomeLayoutPreset(minimal: Boolean) = viewModelScope.launch {
        preferencesDataStore.applyHomeLayoutPreset(minimal)
    }

    // Recurring Bills & Auto-Logging
    fun saveRecurringBill(
        id: Long = 0L,
        title: String,
        amount: Double,
        categoryId: Long,
        dueDayOfMonth: Int,
        note: String,
        autoLogEnabled: Boolean,
        isActive: Boolean = true
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty() || amount <= 0.0) return
        viewModelScope.launch {
            repository.saveRecurringBill(
                RecurringBill(
                    id = id,
                    title = cleanTitle,
                    amount = amount,
                    categoryId = categoryId,
                    dueDayOfMonth = dueDayOfMonth.coerceIn(1, 31),
                    note = note.trim(),
                    autoLogEnabled = autoLogEnabled,
                    isActive = isActive
                )
            )
            _events.emit(
                UiEvent.ShowMessage(
                    if (id == 0L) "Added recurring bill \"$cleanTitle\"" else "Updated \"$cleanTitle\""
                )
            )
        }
    }

    fun toggleRecurringBillActive(bill: RecurringBill) = viewModelScope.launch {
        repository.saveRecurringBill(bill.copy(isActive = !bill.isActive))
    }

    fun toggleRecurringBillAutoLog(bill: RecurringBill) = viewModelScope.launch {
        repository.saveRecurringBill(bill.copy(autoLogEnabled = !bill.autoLogEnabled))
    }

    fun deleteRecurringBill(bill: RecurringBill) = viewModelScope.launch {
        repository.deleteRecurringBill(bill.id)
        _events.emit(UiEvent.ShowMessage("Removed \"${bill.title}\""))
    }

    fun logRecurringBillNow(bill: RecurringBill) {
        viewModelScope.launch {
            mutationMutex.withLock {
                val (currentBal, availableSavings) = computeMonthBalanceAndSavings(System.currentTimeMillis())
                val projected = currentBal - bill.amount
                if (projected < -0.005) {
                    _pendingOverdraftPrompt.value = PendingOverdraftPrompt(
                        action = PendingOverdraftAction.LogRecurringBill(bill),
                        actionTitle = bill.title,
                        currentBalance = currentBal,
                        projectedBalance = projected,
                        shortfallAmount = (-projected).coerceAtMost(bill.amount),
                        availableSavings = availableSavings
                    )
                    return@withLock
                }
                val txId = repository.logRecurringBillNow(bill)
                if (txId > 0L) {
                    _events.emit(UiEvent.ShowMessage("Logged ${bill.title} as expense"))
                } else {
                    _events.emit(UiEvent.ShowMessage("${bill.title} already logged this month"))
                }
            }
        }
    }

    // Preferences mutations
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        preferencesDataStore.setThemeMode(mode)
    }

    fun setAmoledBlack(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setAmoledBlack(enabled)
    }

    fun setUseDynamicColor(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setUseDynamicColor(enabled)
    }

    fun setAccentPalette(palette: AccentPalette) = viewModelScope.launch {
        preferencesDataStore.setAccentPalette(palette)
    }

    fun setCustomPaletteColors(
        useCustom: Boolean,
        primaryHex: Long,
        secondaryHex: Long,
        tertiaryHex: Long
    ) = viewModelScope.launch {
        preferencesDataStore.setCustomPaletteColors(
            useCustom = useCustom,
            primaryHex = primaryHex,
            secondaryHex = secondaryHex,
            tertiaryHex = tertiaryHex
        )
    }

    fun setFontStyle(style: AppFontStyle) = viewModelScope.launch {
        preferencesDataStore.setFontStyle(style)
    }

    fun setFontWeightOffset(offset: Int) = viewModelScope.launch {
        preferencesDataStore.setFontWeightOffset(offset)
    }

    fun setUnlockHighRefreshRate(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setUnlockHighRefreshRate(enabled)
    }

    fun setAiAutoExecuteTools(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setAiAutoExecuteTools(enabled)
    }

    fun setAiExplicitCachingEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setAiExplicitCachingEnabled(enabled)
        if (!enabled) geminiClient.invalidateExplicitCache()
    }

    fun setAiShowTokenUsageBadge(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setAiShowTokenUsageBadge(enabled)
    }

    fun setAiLocalFastPathEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setAiLocalFastPathEnabled(enabled)
    }

    fun setAiProactivePromptsEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setAiProactivePromptsEnabled(enabled)
    }

    fun setHomeShowMoneyStudio(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setHomeShowMoneyStudio(enabled)
    }

    fun setConfirmBeforeDelete(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setConfirmBeforeDelete(enabled)
    }

    private fun triggerMoneyAllocationPrompt(amount: Double, sourceName: String) {
        val sym = uiState.value.preferences.currencySymbol
        val formatted = Formatters.formatMoney(amount, sym)
        _studioProactivePrompt.value = "Received $formatted ($sourceName). What do you want to do with the money?"
        ReminderNotificationHelper.showMoneyAllocationPromptNotification(
            context = getApplication(),
            amountFormatted = formatted,
            sourceName = sourceName
        )
    }

    fun dismissProactiveMoneyPrompt() {
        _studioProactivePrompt.value = null
    }

    fun selectMoneyStudioVisualMode(mode: PlanVisualMode) {
        _studioVisualMode.value = mode
    }

    fun sendMoneyStudioPrompt(prompt: String) {
        if (_studioLoading.value) return
        val prefs = uiState.value.preferences
        viewModelScope.launch {
            _studioLoading.value = true
            _studioError.value = null
            _studioProactivePrompt.value = null
            moneyStudioController.handlePrompt(
                prompt = prompt,
                currencySymbol = prefs.currencySymbol,
                currencyCode = prefs.currencyCode
            ).onSuccess { result ->
                _studioLastBadge.value = result.badge
            }.onFailure { err ->
                _studioError.value = err.localizedMessage ?: "Unable to update Money Studio right now."
            }
            _studioLoading.value = false
        }
    }

    fun sendMoneyStudioAudioPrompt(audioFile: java.io.File, durationSeconds: Int) {
        if (_studioLoading.value) {
            audioFile.delete()
            return
        }
        val prefs = uiState.value.preferences
        viewModelScope.launch {
            _studioLoading.value = true
            _studioError.value = null
            _studioProactivePrompt.value = null
            moneyStudioController.handleAudioPrompt(
                audioFile = audioFile,
                durationSeconds = durationSeconds,
                currencySymbol = prefs.currencySymbol,
                currencyCode = prefs.currencyCode
            ).onSuccess { result ->
                _studioLastBadge.value = result.badge
            }.onFailure { err ->
                _studioError.value = err.localizedMessage ?: "Unable to process voice prompt right now."
            }
            _studioLoading.value = false
        }
    }

    fun togglePinExpensePlan(planId: Long) = viewModelScope.launch {
        val alreadyPinned = planId in aiStateStore.current.moneyStudioPinnedPlanIds
        aiStateStore.setPlanPinned(planId, !alreadyPinned)
        _events.emit(
            UiEvent.ShowMessage(
                if (!alreadyPinned) "Pinned plan to Home" else "Unpinned plan from Home"
            )
        )
    }

    fun pinStudioCard(title: String, markdown: String) = viewModelScope.launch {
        aiStateStore.pinStudioCard(title, markdown)
        _events.emit(UiEvent.ShowMessage("Pinned insight to Home"))
    }

    fun unpinStudioCard(cardId: String) = viewModelScope.launch {
        aiStateStore.unpinStudioCard(cardId)
        _events.emit(UiEvent.ShowMessage("Unpinned insight from Home"))
    }

    fun applyExpensePlan(planId: Long) = viewModelScope.launch {
        repository.applyExpensePlanToApp(planId)
            .onSuccess { count ->
                _events.emit(UiEvent.ShowMessage("Applied plan ($count monthly budgets updated)"))
            }
            .onFailure { err ->
                _events.emit(UiEvent.ShowMessage("Apply failed: ${err.message ?: "Unknown error"}"))
            }
    }

    fun reopenPinnedPlanInStudio(planId: Long) = viewModelScope.launch {
        repository.setExpensePlanActive(planId)
        _studioError.value = null
        _events.emit(UiEvent.ShowMessage("Opened pinned plan in Money Studio"))
    }

    fun reopenPinnedCardInStudio(card: PersistedPinnedCard) = viewModelScope.launch {
        aiStateStore.updateMoneyStudio(
            notes = listOf(
                PersistedStudioNote(isUser = true, text = "Customize pinned insight: ${card.title}"),
                PersistedStudioNote(isUser = false, text = card.markdown, badge = "Pinned")
            ),
            historyJson = "[]"
        )
        _studioError.value = null
        _events.emit(UiEvent.ShowMessage("Loaded pinned note in Money Studio"))
    }

    fun deleteExpensePlan(planId: Long) = viewModelScope.launch {
        val isPinned = planId in aiStateStore.current.moneyStudioPinnedPlanIds
        if (isPinned) {
            // Keep pinned plans intact on the Home UI; only clear them from the Studio editor.
            repository.deactivateExpensePlan(planId)
            moneyStudioController.resetHistory()
            _events.emit(UiEvent.ShowMessage("Cleared from Studio — pinned copy kept"))
        } else {
            repository.deleteExpensePlan(planId)
            moneyStudioController.resetHistory()
            _events.emit(UiEvent.ShowMessage("Removed expense plan"))
        }
    }

    fun setPaletteStyle(style: PaletteStyle) = viewModelScope.launch {
        preferencesDataStore.setPaletteStyle(style)
    }

    fun setVoiceAutoSend(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setVoiceAutoSend(enabled)
    }

    fun setShowFloatingGeminiPill(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setShowFloatingGeminiPill(enabled)
    }

    fun setFloatingGeminiPillTransparent(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setFloatingGeminiPillTransparent(enabled)
    }

    fun setNavTabOrder(order: List<NavTabId>) = viewModelScope.launch {
        preferencesDataStore.setNavTabOrder(order)
    }

    fun setNavTabVisible(tab: NavTabId, visible: Boolean) = viewModelScope.launch {
        preferencesDataStore.setNavTabVisible(tab, visible)
    }

    fun setCurrency(symbol: String, code: String) = viewModelScope.launch {
        preferencesDataStore.setCurrency(symbol, code)
    }

    fun setBiometricLockEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setBiometricLockEnabled(enabled)
        if (enabled) _isUnlocked.value = true
    }

    fun setMonthlyBudgetsEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setMonthlyBudgetsEnabled(enabled)
    }

    fun completeOnboarding() = viewModelScope.launch {
        preferencesDataStore.setOnboardingCompleted(true)
        val prefs = preferencesDataStore.getPreferencesOnce()
        ReminderScheduler.syncReminders(getApplication(), prefs)
    }

    fun setRemindersEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesDataStore.setRemindersEnabled(enabled)
        val prefs = preferencesDataStore.getPreferencesOnce()
        ReminderScheduler.syncReminders(getApplication(), prefs)
    }

    fun setReminderFrequency(timesPerDay: Int) = viewModelScope.launch {
        preferencesDataStore.setReminderFrequency(timesPerDay)
        val prefs = preferencesDataStore.getPreferencesOnce()
        ReminderScheduler.syncReminders(getApplication(), prefs)
    }

    fun setQuietHoursStart(hour: Int, minute: Int) = viewModelScope.launch {
        preferencesDataStore.setQuietHoursStart(hour, minute)
        val prefs = preferencesDataStore.getPreferencesOnce()
        ReminderScheduler.syncReminders(getApplication(), prefs)
    }

    fun setQuietHoursEnd(hour: Int, minute: Int) = viewModelScope.launch {
        preferencesDataStore.setQuietHoursEnd(hour, minute)
        val prefs = preferencesDataStore.getPreferencesOnce()
        ReminderScheduler.syncReminders(getApplication(), prefs)
    }

    fun updateCustomNotificationConfig(config: CustomNotificationConfig) = viewModelScope.launch {
        preferencesDataStore.setCustomNotificationConfig(config)
        val prefs = preferencesDataStore.getPreferencesOnce()
        ReminderScheduler.syncReminders(getApplication(), prefs)
    }

    fun sendTestReminderNow() = viewModelScope.launch {
        val prefs = preferencesDataStore.getPreferencesOnce()
        val posted = ReminderNotificationHelper.showReminderNotification(getApplication(), prefs)
        if (posted) {
            _events.emit(UiEvent.ShowMessage("Reminder sent — check your notification tray"))
        } else {
            _events.emit(UiEvent.ShowMessage("Please grant Notification permission first"))
        }
    }

    fun exportBackup(uri: Uri) = viewModelScope.launch {
        repository.exportBackupToUri(getApplication(), uri)
            .onSuccess { count ->
                _events.emit(UiEvent.ShowMessage("Exported $count transactions, income sources & debts"))
            }
            .onFailure { err ->
                _events.emit(UiEvent.ShowMessage("Export failed: ${err.message ?: "Unknown error"}"))
            }
    }

    fun importBackup(uri: Uri) = viewModelScope.launch {
        repository.importBackupFromUri(getApplication(), uri)
            .onSuccess { count ->
                val prefs = preferencesDataStore.getPreferencesOnce()
                ReminderScheduler.syncReminders(getApplication(), prefs)
                _events.emit(UiEvent.ShowMessage("Restored $count transactions from JSON backup"))
            }
            .onFailure { err ->
                _events.emit(UiEvent.ShowMessage("Import failed: ${err.message ?: "Invalid JSON file"}"))
            }
    }

    fun exportSqliteBackup(uri: Uri) = viewModelScope.launch {
        repository.exportSqliteBackupToUri(getApplication(), uri)
            .onSuccess { bytes ->
                val kb = (bytes / 1024L).coerceAtLeast(1L)
                _events.emit(UiEvent.ShowMessage("Exported raw SQLite snapshot ($kb KB)"))
            }
            .onFailure { err ->
                _events.emit(UiEvent.ShowMessage("SQLite export failed: ${err.message ?: "Unknown error"}"))
            }
    }

    fun importSqliteBackup(uri: Uri) = viewModelScope.launch {
        repository.importSqliteBackupFromUri(getApplication(), uri)
            .onSuccess { count ->
                _events.emit(UiEvent.ShowMessage("Restored SQLite snapshot ($count transactions)"))
            }
            .onFailure { err ->
                _events.emit(UiEvent.ShowMessage("SQLite restore failed: ${err.message ?: "Invalid database"}"))
            }
    }

    fun createLocalAutoBackupNow(onComplete: () -> Unit = {}) = viewModelScope.launch {
        LocalAutoBackupManager.createAutoBackupIfDue(getApplication(), force = true)
            .onSuccess { file ->
                if (file != null) {
                    val kb = (file.length() / 1024L).coerceAtLeast(1L)
                    _events.emit(UiEvent.ShowMessage("Saved local snapshot ($kb KB)"))
                } else {
                    _events.emit(UiEvent.ShowMessage("No database file ready to back up yet"))
                }
                onComplete()
            }
            .onFailure { err ->
                _events.emit(UiEvent.ShowMessage("Local backup failed: ${err.message ?: "Unknown error"}"))
                onComplete()
            }
    }

    fun restoreLocalAutoBackup(file: java.io.File, onComplete: () -> Unit = {}) = viewModelScope.launch {
        repository.restoreSqliteBackupFromFile(getApplication(), file)
            .onSuccess { count ->
                _events.emit(UiEvent.ShowMessage("Restored local snapshot ($count transactions)"))
                onComplete()
            }
            .onFailure { err ->
                _events.emit(UiEvent.ShowMessage("Restore failed: ${err.message ?: "Invalid snapshot"}"))
                onComplete()
            }
    }

    fun deleteLocalAutoBackup(file: java.io.File, onComplete: () -> Unit = {}) = viewModelScope.launch {
        val deleted = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            file.delete()
        }
        if (deleted) {
            _events.emit(UiEvent.ShowMessage("Deleted local snapshot"))
        } else {
            _events.emit(UiEvent.ShowMessage("Could not delete snapshot"))
        }
        onComplete()
    }

    private fun computeBreakdown(
        items: List<TransactionWithCategory>,
        type: TransactionType
    ): List<CategoryBreakdown> {
        val typed = items.filter { it.transaction.type == type }
        val grandTotal = typed.sumOf { it.transaction.amount }
        if (grandTotal <= 0.0) return emptyList()

        return typed
            .groupBy { it.category }
            .map { (category, list) ->
                val sum = list.sumOf { it.transaction.amount }
                CategoryBreakdown(
                    category = category,
                    totalAmount = sum,
                    percentage = ((sum / grandTotal) * 100.0).toFloat(),
                    transactionCount = list.size
                )
            }
            .sortedByDescending { it.totalAmount }
    }

    private fun computeSixMonthTrend(
        allTx: List<TransactionWithCategory>,
        anchor: YearMonthSelection
    ): List<MonthlyCashFlowPoint> {
        val points = mutableListOf<MonthlyCashFlowPoint>()
        for (offset in -5..0) {
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, anchor.year)
                set(Calendar.MONTH, anchor.month)
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, offset)
            }
            val y = cal.get(Calendar.YEAR)
            val m = cal.get(Calendar.MONTH)
            val (start, end) = Formatters.monthRangeMillis(y, m)
            val bucket = allTx.filter { it.transaction.timestamp in start until end }
            points.add(
                MonthlyCashFlowPoint(
                    year = y,
                    month = m,
                    label = Formatters.formatShortMonth(y, m),
                    income = bucket.filter { it.transaction.type == TransactionType.INCOME }.sumOf { it.transaction.amount },
                    expense = bucket.filter { it.transaction.type == TransactionType.EXPENSE }.sumOf { it.transaction.amount },
                    savings = bucket.filter { it.transaction.type == TransactionType.SAVINGS }.sumOf { it.transaction.amount }
                )
            )
        }
        return points
    }

    private data class AiAndVaultHolder(
        val aiInsight: String?,
        val aiLoading: Boolean,
        val vaultStatus: GeminiKeyVaultStatus,
        val testState: GeminiTestState?,
        val isRefreshingModels: Boolean
    )

    private data class BaseDataHolder(
        val loadedPrefs: Pair<Boolean, UserPreferences>,
        val allTransactions: List<TransactionWithCategory>,
        val categories: List<Category>,
        val filter: Triple<YearMonthSelection, String, TransactionType?>,
        val budgetsDebts: Pair<List<CategoryBudget>, List<DebtOwed>>
    )

    companion object {
        const val SAVINGS_WITHDRAWAL_PREFIX = "[From Savings]"
    }

    class Factory(private val application: FinFlowApplication) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FinFlowViewModel(
                application = application,
                repository = application.repository,
                preferencesDataStore = application.preferencesDataStore,
                keyVault = application.keyVault,
                geminiClient = application.geminiClient
            ) as T
        }
    }
}
