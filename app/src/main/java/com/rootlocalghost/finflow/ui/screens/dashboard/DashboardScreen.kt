package com.rootlocalghost.finflow.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.R
import com.rootlocalghost.finflow.data.local.PersistedPinnedCard
import com.rootlocalghost.finflow.domain.model.Category
import com.rootlocalghost.finflow.domain.model.DebtDirection
import com.rootlocalghost.finflow.domain.model.ExpensePlanWithActuals
import com.rootlocalghost.finflow.domain.model.HomeSection
import com.rootlocalghost.finflow.domain.model.MonthlyCashFlowPoint
import java.io.File
import com.rootlocalghost.finflow.domain.model.PayoffTimingRecommendation
import com.rootlocalghost.finflow.domain.model.SavingsGoal
import com.rootlocalghost.finflow.domain.model.Transaction
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.ui.components.CashFlowTrendCanvasChart
import com.rootlocalghost.finflow.ui.components.DashboardBudgetLimitsCard
import com.rootlocalghost.finflow.ui.components.ExpressiveBalanceCard
import com.rootlocalghost.finflow.ui.components.ExpressiveCalculatorSheet
import com.rootlocalghost.finflow.ui.components.ExpressiveConnectedButtonGroup
import com.rootlocalghost.finflow.ui.components.ExpressiveMarkdownText
import com.rootlocalghost.finflow.ui.components.ExpressiveMetricBentoTile
import com.rootlocalghost.finflow.ui.components.ExpressiveScreenHeader
import com.rootlocalghost.finflow.ui.components.ExpressiveTonalButton
import com.rootlocalghost.finflow.ui.components.InteractiveCategoryDonutChart
import com.rootlocalghost.finflow.domain.model.PlanVisualMode
import com.rootlocalghost.finflow.ui.components.MoneyStudioHomeCard
import com.rootlocalghost.finflow.ui.components.MoneyStudioUiState
import com.rootlocalghost.finflow.ui.components.PinnedStudioArtifactsSection
import com.rootlocalghost.finflow.ui.components.MonthSelectorBar
import com.rootlocalghost.finflow.ui.components.SafeToSpendPulseCard
import com.rootlocalghost.finflow.ui.components.SavingsGoalsCard
import com.rootlocalghost.finflow.ui.components.TransactionRowCard
import com.rootlocalghost.finflow.ui.components.expressiveBounceClick
import com.rootlocalghost.finflow.ui.components.rememberVoiceSpeechController
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeDp
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeIncreasedDp
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeIncreasedTopShape
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeShape
import com.rootlocalghost.finflow.ui.theme.CornerLargeDp
import com.rootlocalghost.finflow.ui.theme.CornerLargeIncreasedDp
import com.rootlocalghost.finflow.ui.theme.CornerLargeIncreasedShape
import com.rootlocalghost.finflow.ui.theme.CornerLargeShape
import com.rootlocalghost.finflow.ui.theme.CornerMediumDp
import com.rootlocalghost.finflow.ui.theme.CornerSmallDp
import com.rootlocalghost.finflow.ui.theme.CornerSmallShape
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeBurst
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeClover
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeHexScallop
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import com.rootlocalghost.finflow.ui.theme.FinFlowSpacing
import com.rootlocalghost.finflow.ui.theme.LocalFinanceColors
import com.rootlocalghost.finflow.ui.theme.LocalNumericFontFamily
import com.rootlocalghost.finflow.ui.theme.innerCornerRadius
import com.rootlocalghost.finflow.ui.theme.innerCornerShape
import com.rootlocalghost.finflow.ui.theme.resolvedAccentColor
import com.rootlocalghost.finflow.ui.viewmodel.FinFlowUiState

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DashboardScreen(
    uiState: FinFlowUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpCurrentMonth: () -> Unit,
    onQuickAddType: (TransactionType) -> Unit,
    onAddBalanceAdjustment: (deltaAmount: Double, note: String) -> Unit,
    onRefreshAiAdvisory: () -> Unit,
    onRefineAiAdvisory: (String) -> Unit = {},
    onEditTransaction: (Transaction) -> Unit,
    onManageBudgets: () -> Unit,
    onHideBudgets: () -> Unit,
    onOpenOwedMoney: () -> Unit,
    onOpenIncomeSources: () -> Unit,
    onOpenRecurringBills: () -> Unit,
    onOpenSettings: () -> Unit,
    onViewAllTransactions: () -> Unit,
    onViewAnalytics: () -> Unit,
    onUpsertSavingsGoal: (SavingsGoal) -> Unit = {},
    onContributeSavingsGoal: (goalId: Long, amount: Double, alsoLogSavingsTx: Boolean) -> Unit = { _, _, _ -> },
    onDeleteSavingsGoal: (Long) -> Unit = {},
    moneyStudioState: MoneyStudioUiState = MoneyStudioUiState(),
    pinnedExpensePlans: List<ExpensePlanWithActuals> = emptyList(),
    onSendMoneyStudioPrompt: (String) -> Unit = {},
    onSendMoneyStudioAudioPrompt: (File, Int) -> Unit = { _, _ -> },
    onSelectMoneyStudioVisualMode: (PlanVisualMode) -> Unit = {},
    onApplyExpensePlan: (Long) -> Unit = {},
    onDeleteExpensePlan: (Long) -> Unit = {},
    onTogglePinExpensePlan: (Long) -> Unit = {},
    onReopenPinnedPlanInStudio: (Long) -> Unit = {},
    onReopenPinnedCardInStudio: (PersistedPinnedCard) -> Unit = {},
    onPinStudioCard: (String, String) -> Unit = { _, _ -> },
    onUnpinStudioCard: (String) -> Unit = {},
    onDismissProactiveMoneyPrompt: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val currency = prefs.currencySymbol
    val financeColors = LocalFinanceColors.current
    val numericFont = LocalNumericFontFamily.current
    val summary = uiState.monthSummary
    val hasTransactions = uiState.monthTransactions.isNotEmpty()
    val hasAnyHomeSection = prefs.homeShowBalanceCard ||
        prefs.homeShowMoneyStudio ||
        (prefs.homeShowPinnedStudio && (pinnedExpensePlans.isNotEmpty() || moneyStudioState.pinnedCards.isNotEmpty())) ||
        prefs.homeShowQuickActions ||
        prefs.homeShowQuickMetrics ||
        prefs.homeShowSafeToSpend ||
        prefs.homeShowSavingsGoals ||
        prefs.homeShowSmartAdvisory ||
        prefs.monthlyBudgetsEnabled ||
        prefs.homeShowRecurringBills ||
        prefs.homeShowDebtsSummary ||
        prefs.homeShowSpendingChart ||
        prefs.homeShowCashFlowTrend ||
        prefs.homeShowRecentActivity
    val activeOwedToMe = uiState.debtsOwed.filter {
        !it.isSettled && it.direction == DebtDirection.OWED_BY_OTHERS && it.remainingAmount > 0.0
    }
    val activeIOwe = uiState.debtsOwed.filter {
        !it.isSettled && it.direction == DebtDirection.OWED_TO_OTHERS && it.remainingAmount > 0.0
    }

    var showAddBalanceSheet by remember { mutableStateOf(false) }
    var showCalculatorSheet by remember { mutableStateOf(false) }
    var selectedDonutCategory by remember(uiState.selectedMonth, uiState.expenseBreakdown) {
        mutableStateOf<Category?>(null)
    }
    var selectedTrendPoint by remember(uiState.selectedMonth, uiState.cashFlowTrend) {
        mutableStateOf<MonthlyCashFlowPoint?>(null)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = FinFlowSpacing.maxContentWidth)
                .testTag("dashboard_screen"),
            contentPadding = FinFlowSpacing.topLevelScreenPadding,
            verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.sectionGap)
        ) {
            // Expressive Editorial Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExpressiveScreenHeader(
                        title = stringResource(R.string.dashboard_title),
                        subtitle = Formatters.formatMonthYear(uiState.selectedMonth.year, uiState.selectedMonth.month),
                        trailing = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    onClick = { showCalculatorSheet = true },
                                    shape = ExpressiveBadgeScallop,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("top_bar_calculator_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Calculate,
                                            contentDescription = "Calculator",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Surface(
                                    onClick = onOpenSettings,
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("top_bar_settings_gear")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Settings,
                                            contentDescription = "Settings",
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }

            if (!hasAnyHomeSection) {
                item {
                    Surface(
                        shape = RoundedCornerShape(CornerExtraLargeDp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_all_hidden_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "All Home cards are hidden",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            FilledTonalButton(onClick = onOpenSettings) {
                                Text(stringResource(R.string.home_customize_cta))
                            }
                        }
                    }
                }
            }

            // Render all Home sections strictly in the user's configured order
            prefs.homeSectionOrder.forEach { section ->
                when (section) {
            HomeSection.BALANCE_CARD ->
            // Customizable Expressive Hero Balance Card
            if (prefs.homeShowBalanceCard) {
                item {
                    ExpressiveBalanceCard(
                        netBalance = summary.netBalance,
                        balanceAdjustments = summary.balanceAdjustments,
                        totalIncome = summary.totalIncome,
                        savingsRate = summary.savingsRate,
                        currencySymbol = currency,
                        preferences = prefs,
                        openingBalance = summary.openingBalance,
                        monthLabel = Formatters.formatMonthYear(uiState.selectedMonth.year, uiState.selectedMonth.month),
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth,
                        onJumpCurrentMonth = onJumpCurrentMonth,
                        onAddBalanceClick = { showAddBalanceSheet = true }
                    )
                }
            }

            HomeSection.MONEY_STUDIO ->
            // Interactive Home Money Studio (Plans, Pie/Bar Charts, Table, Multi-Turn Replies)
            if (prefs.homeShowMoneyStudio) {
                item {
                    MoneyStudioHomeCard(
                        state = moneyStudioState,
                        currencySymbol = currency,
                        showTokenBadge = prefs.aiShowTokenUsageBadge,
                        onSendPrompt = onSendMoneyStudioPrompt,
                        onSendAudioPrompt = onSendMoneyStudioAudioPrompt,
                        onSelectVisualMode = onSelectMoneyStudioVisualMode,
                        onApplyPlan = onApplyExpensePlan,
                        onDeletePlan = onDeleteExpensePlan,
                        onTogglePinPlan = onTogglePinExpensePlan,
                        onPinNoteCard = onPinStudioCard,
                        onDismissProactivePrompt = onDismissProactiveMoneyPrompt
                    )
                }
            }

            HomeSection.PINNED_STUDIO ->
            // Pinned Money Studio Artifacts (default right below Money Studio; user-reorderable in Settings)
            if (prefs.homeShowPinnedStudio && (pinnedExpensePlans.isNotEmpty() || moneyStudioState.pinnedCards.isNotEmpty())) {
                item(key = "pinned_studio_artifacts") {
                    PinnedStudioArtifactsSection(
                        pinnedPlans = pinnedExpensePlans,
                        pinnedCards = moneyStudioState.pinnedCards,
                        currencySymbol = currency,
                        isLoading = moneyStudioState.isLoading,
                        onUnpinPlan = onTogglePinExpensePlan,
                        onUnpinCard = onUnpinStudioCard,
                        onReopenPlanInStudio = onReopenPinnedPlanInStudio,
                        onReopenCardInStudio = onReopenPinnedCardInStudio,
                        onModifyPrompt = onSendMoneyStudioPrompt
                    )
                }
            }

            HomeSection.QUICK_ACTIONS ->
            // Expressive Quick Action Strip
            if (prefs.homeShowQuickActions) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                    ExpressiveTonalButton(
                        onClick = { onQuickAddType(TransactionType.EXPENSE) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Expense", style = FinFlowEmphasizedType.labelMedium, maxLines = 1)
                    }
                    ExpressiveTonalButton(
                        onClick = { onQuickAddType(TransactionType.INCOME) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDownward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Income", style = FinFlowEmphasizedType.labelMedium, maxLines = 1)
                    }
                    ExpressiveTonalButton(
                        onClick = onViewAnalytics,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Insights,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Stats", style = FinFlowEmphasizedType.labelMedium, maxLines = 1)
                    }
                }
            }
            }

            HomeSection.QUICK_METRICS ->
            // 2x2 Expressive Bento Metric Grid: Income / Expense / Savings / Debts
            if (prefs.homeShowQuickMetrics) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ExpressiveMetricBentoTile(
                                label = stringResource(R.string.income_label),
                                value = Formatters.formatCompactMoney(summary.totalIncome, currency),
                                icon = Icons.Rounded.ArrowDownward,
                                containerColor = financeColors.incomeContainer,
                                contentColor = financeColors.onIncomeContainer,
                                accentColor = financeColors.income,
                                badgeShape = ExpressiveBadgeScallop,
                                onClick = { onQuickAddType(TransactionType.INCOME) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("kpi_income_card")
                            )
                            ExpressiveMetricBentoTile(
                                label = stringResource(R.string.expense_label),
                                value = Formatters.formatCompactMoney(summary.totalExpense, currency),
                                icon = Icons.Rounded.ArrowUpward,
                                containerColor = financeColors.expenseContainer,
                                contentColor = financeColors.onExpenseContainer,
                                accentColor = financeColors.expense,
                                badgeShape = ExpressiveBadgeClover,
                                onClick = { onQuickAddType(TransactionType.EXPENSE) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("kpi_expense_card")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ExpressiveMetricBentoTile(
                                label = stringResource(R.string.savings_label),
                                value = Formatters.formatCompactMoney(summary.cumulativeSavings, currency),
                                subtitle = "${summary.savingsRate.toInt()}% rate",
                                icon = Icons.Rounded.Savings,
                                containerColor = financeColors.savingsContainer,
                                contentColor = financeColors.onSavingsContainer,
                                accentColor = financeColors.savings,
                                badgeShape = ExpressiveBadgeBurst,
                                onClick = { onQuickAddType(TransactionType.SAVINGS) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("kpi_savings_card")
                            )
                            val overdueCnt = activeOwedToMe.count { it.isOverdue() }
                            ExpressiveMetricBentoTile(
                                label = "Debts",
                                value = Formatters.formatCompactMoney(uiState.netDebtBalance, currency, showSign = true),
                                subtitle = if (overdueCnt > 0) "$overdueCnt overdue" else "${activeOwedToMe.size + activeIOwe.size} active",
                                icon = Icons.Rounded.Group,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                badgeShape = ExpressiveBadgeHexScallop,
                                onClick = onOpenOwedMoney,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("kpi_debts_card")
                            )
                        }
                    }
                }
            }

            HomeSection.SAFE_TO_SPEND ->
            // Daily Safe-to-Spend & Monthly Pace Pulse Card
            if (prefs.homeShowSafeToSpend) {
                item {
                    SafeToSpendPulseCard(
                        selectedMonth = uiState.selectedMonth,
                        monthSummary = summary,
                        recurringBills = uiState.recurringBills,
                        currencySymbol = currency
                    )
                }
            }

            HomeSection.SAVINGS_GOALS ->
            // Savings Goals / Envelopes
            if (prefs.homeShowSavingsGoals) {
                item {
                    SavingsGoalsCard(
                        goals = prefs.savingsGoals,
                        currencySymbol = currency,
                        onUpsertGoal = onUpsertSavingsGoal,
                        onContributeGoal = onContributeSavingsGoal,
                        onDeleteGoal = onDeleteSavingsGoal
                    )
                }
            }

            HomeSection.SMART_ADVISORY ->
            // Smart Financial Advisory & Debt Payoff Card
            if (prefs.homeShowSmartAdvisory) {
                item {
                    val advisory = uiState.financialAdvisory
                    val advisoryInnerRadius = innerCornerRadius(CornerExtraLargeDp, 16.dp)
                    Surface(
                        shape = RoundedCornerShape(CornerExtraLargeDp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_advisory_card")
                    ) {
                    Column(
                        modifier = Modifier.padding(FinFlowSpacing.cardPaddingLarge),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(ExpressiveBadgeBurst)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Insights,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Smart Advisory",
                                        style = FinFlowEmphasizedType.titleMedium
                                    )
                                    Text(
                                        text = advisory.spendingHeadline,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (uiState.hasGeminiKey) {
                                ExpressiveTonalButton(
                                    onClick = onRefreshAiAdvisory,
                                    enabled = !advisory.isAiLoading,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("refresh_gemini_advisory_button")
                                ) {
                                    if (advisory.isAiLoading) {
                                        LoadingIndicator(modifier = Modifier.size(16.dp))
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Gemini", style = MaterialTheme.typography.labelMedium)
                                }
                            } else if (!hasTransactions) {
                                ExpressiveTonalButton(
                                    onClick = onOpenSettings,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("advisory_add_gemini_key_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Key,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Add Key", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        if (advisory.aiEnhancedInsight.isNullOrBlank()) {
                            Text(
                                text = advisory.spendingGuidance,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (advisory.debtRecommendations.isNotEmpty()) {
                            val topRecs = advisory.debtRecommendations.take(3)
                            Surface(
                                shape = RoundedCornerShape(advisoryInnerRadius),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    topRecs.forEachIndexed { recIndex, rec ->
                                        val (pillBg, pillFg) = when (rec.timing) {
                                            PayoffTimingRecommendation.PAY_NOW ->
                                                financeColors.incomeContainer to financeColors.onIncomeContainer
                                            PayoffTimingRecommendation.DEFER_TO_PAYOUT ->
                                                MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                                            PayoffTimingRecommendation.FOLLOW_UP_COLLECT ->
                                                MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                                        }
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            // Keep status badges on a clean top row so the headline has full width
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (rec.debt.isOverdue()) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.errorContainer
                                                    ) {
                                                        Text(
                                                            text = "Overdue",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                                Surface(
                                                    shape = CircleShape,
                                                    color = pillBg
                                                ) {
                                                    Text(
                                                        text = rec.timing.badgeLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = pillFg,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = rec.headline,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Text(
                                                text = rec.rationale,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        if (recIndex < topRecs.lastIndex) {
                                            HorizontalDivider(
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (!advisory.aiEnhancedInsight.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(advisoryInnerRadius),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(ExpressiveBadgeScallop)
                                                .background(MaterialTheme.colorScheme.primary)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                        Text(
                                            text = "Gemini Action Plan",
                                            style = FinFlowEmphasizedType.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    ExpressiveMarkdownText(
                                        markdown = advisory.aiEnhancedInsight,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        baseTextStyle = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        if (uiState.hasGeminiKey) {
                            var replyDraft by remember { mutableStateOf("") }
                            val advisorySpeech = rememberVoiceSpeechController(
                                promptHint = "Reply to refine your plan"
                            ) { spoken ->
                                replyDraft = if (replyDraft.isBlank()) spoken else "$replyDraft $spoken"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedTextField(
                                    value = replyDraft,
                                    onValueChange = { if (it.length <= 240) replyDraft = it },
                                    placeholder = {
                                        Text(
                                            text = "Reply to refine plan...",
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    singleLine = true,
                                    shape = CircleShape,
                                    enabled = !advisory.isAiLoading,
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { advisorySpeech.startListening() },
                                            enabled = !advisory.isAiLoading
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Mic,
                                                contentDescription = "Voice reply",
                                                tint = if (advisorySpeech.isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("advisory_reply_input")
                                )
                                IconButton(
                                    onClick = {
                                        val clean = replyDraft.trim()
                                        if (clean.isNotEmpty()) {
                                            replyDraft = ""
                                            onRefineAiAdvisory(clean)
                                        }
                                    },
                                    enabled = replyDraft.isNotBlank() && !advisory.isAiLoading,
                                    modifier = Modifier.testTag("advisory_reply_send")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowUpward,
                                        contentDescription = "Refine plan",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        val showIncomeLink = uiState.incomeSourceSummaries.isNotEmpty()
                        val showDebtLink = activeOwedToMe.isNotEmpty() || activeIOwe.isNotEmpty()
                        if (showIncomeLink || showDebtLink) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                if (showIncomeLink) {
                                    TextButton(onClick = onOpenIncomeSources) {
                                        Text("Income Windows")
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }
                                if (showDebtLink) {
                                    TextButton(onClick = onOpenOwedMoney) {
                                        Text("Open Debts")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }

            // Optional Monthly Category Budget Progress & Nearing-Limit Alerts
            HomeSection.MONTHLY_BUDGETS ->
            if (prefs.monthlyBudgetsEnabled) {
                item {
                    DashboardBudgetLimitsCard(
                        budgetsEnabled = prefs.monthlyBudgetsEnabled,
                        allBudgets = uiState.categoryBudgets,
                        nearingAlerts = uiState.nearingBudgetAlerts,
                        currencySymbol = currency,
                        onManageBudgets = onManageBudgets,
                        onHideBudgets = onHideBudgets
                    )
                }
            }

            // Recurring Bills Quick-Access Card
            HomeSection.RECURRING_BILLS ->
            if (prefs.homeShowRecurringBills) {
                item {
                    val activeBills = uiState.recurringBills.filter { it.bill.isActive }
                val totalCommitted = activeBills.sumOf { it.bill.amount }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .expressiveBounceClick(onClick = onOpenRecurringBills)
                        .testTag("dashboard_recurring_bills_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(ExpressiveBadgeClover)
                                    .background(MaterialTheme.colorScheme.tertiaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EventRepeat,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Recurring Bills & Auto-Log",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (activeBills.isEmpty()) {
                                        "No active recurring bills"
                                    } else {
                                        "${activeBills.size} active · ${Formatters.formatCompactMoney(totalCommitted, currency)} / month"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Manage Recurring Bills",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            }

            // Debts & Balances Summary Section (Owed to You vs You Owe)
            HomeSection.DEBTS_SUMMARY ->
            if (prefs.homeShowDebtsSummary) {
                item {
                    val netBalance = uiState.netDebtBalance
                val activePreview = (activeOwedToMe + activeIOwe)
                    .sortedByDescending { it.remainingAmount }
                    .take(2)

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .expressiveBounceClick(onClick = onOpenOwedMoney)
                        .testTag("dashboard_owed_summary_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(ExpressiveBadgeScallop)
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Group,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    val overdueCount = activeOwedToMe.count { it.isOverdue() }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Debts & Balances",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (overdueCount > 0) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.errorContainer
                                            ) {
                                                Text(
                                                    text = "$overdueCount Overdue",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    val netLabel = when {
                                        activeOwedToMe.isEmpty() && activeIOwe.isEmpty() ->
                                            "No active debts"
                                        netBalance > 0.0 ->
                                            "Net +${Formatters.formatCompactMoney(netBalance, currency)} in your favor"
                                        netBalance < 0.0 ->
                                            "Net -${Formatters.formatCompactMoney(-netBalance, currency)} owed"
                                        else -> "Even net debt balance"
                                    }
                                    Text(
                                        text = netLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open Debts",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        val debtTileRadius = innerCornerRadius(24.dp, 16.dp)
                        val owedOverdueCount = activeOwedToMe.count { it.isOverdue() }
                        val iOweOverdueCount = activeIOwe.count { it.isOverdue() }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(debtTileRadius),
                                color = financeColors.incomeContainer,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = financeColors.income.copy(alpha = 0.22f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("dashboard_owed_to_me_tile")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Owed to You",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = financeColors.onIncomeContainer
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(ExpressiveBadgeScallop)
                                                .background(financeColors.income.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowDownward,
                                                contentDescription = null,
                                                tint = financeColors.income,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = Formatters.formatCompactMoney(uiState.totalOwedToMe, currency),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = numericFont,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = financeColors.onIncomeContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.65f)
                                    ) {
                                        val countLabel = buildString {
                                            append("${activeOwedToMe.size} ${if (activeOwedToMe.size == 1) "person" else "people"}")
                                            if (owedOverdueCount > 0) append(" · $owedOverdueCount late")
                                        }
                                        Text(
                                            text = countLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (owedOverdueCount > 0) MaterialTheme.colorScheme.error else financeColors.onIncomeContainer,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(debtTileRadius),
                                color = financeColors.expenseContainer,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = financeColors.expense.copy(alpha = 0.22f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("dashboard_i_owe_tile")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "You Owe",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = financeColors.onExpenseContainer
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(ExpressiveBadgeClover)
                                                .background(financeColors.expense.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowUpward,
                                                contentDescription = null,
                                                tint = financeColors.expense,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = Formatters.formatCompactMoney(uiState.totalIOweOthers, currency),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = numericFont,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = financeColors.onExpenseContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.65f)
                                    ) {
                                        val countLabel = buildString {
                                            append("${activeIOwe.size} ${if (activeIOwe.size == 1) "person" else "people"}")
                                            if (iOweOverdueCount > 0) append(" · $iOweOverdueCount late")
                                        }
                                        Text(
                                            text = countLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (iOweOverdueCount > 0) MaterialTheme.colorScheme.error else financeColors.onExpenseContainer,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (activePreview.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                activePreview.forEach { debt ->
                                    val isOwedToMe = debt.direction == DebtDirection.OWED_BY_OTHERS
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${debt.personName} · ${if (isOwedToMe) "owes you" else "you owe"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = Formatters.formatMoney(debt.remainingAmount, currency),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = numericFont,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = if (isOwedToMe) financeColors.income else financeColors.expense
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }

            // Spending Breakdown Donut Card with Interactive Tap Drill-Down
            HomeSection.SPENDING_CHART ->
            if (prefs.homeShowSpendingChart) {
                item {
                    val drillDownItems = remember(selectedDonutCategory, uiState.monthTransactions) {
                        val cat = selectedDonutCategory ?: return@remember emptyList()
                        uiState.monthTransactions.filter {
                            it.transaction.type == TransactionType.EXPENSE && it.category.id == cat.id
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(CornerExtraLargeDp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Spending Breakdown",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(
                                    onClick = onViewAnalytics,
                                    modifier = Modifier.testTag("open_analytics_button")
                                ) {
                                    Text("Analytics")
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            InteractiveCategoryDonutChart(
                                breakdowns = uiState.expenseBreakdown,
                                currencySymbol = currency,
                                emptyTitle = "No expenses this month",
                                emptySubtitle = "Add an expense to view category breakdown.",
                                selectedCategoryId = selectedDonutCategory?.id,
                                onCategorySelected = { category ->
                                    selectedDonutCategory = category
                                }
                            )

                            AnimatedVisibility(
                                visible = selectedDonutCategory != null,
                                enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()) +
                                    expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
                                exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                                    shrinkVertically(MaterialTheme.motionScheme.defaultSpatialSpec())
                            ) {
                                val activeCat = selectedDonutCategory
                                if (activeCat != null) {
                                    val slotIdx = uiState.expenseBreakdown
                                        .indexOfFirst { it.category.id == activeCat.id }
                                        .coerceAtLeast(0)
                                    val accent = activeCat.resolvedAccentColor(slotIdx)
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("dashboard_donut_drilldown")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${activeCat.name} (${drillDownItems.size})",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = accent
                                        )
                                        TextButton(
                                            onClick = { selectedDonutCategory = null },
                                            modifier = Modifier.testTag("clear_dashboard_donut_drilldown")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Clear filter",
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Clear")
                                        }
                                    }

                                    drillDownItems.take(5).forEach { item ->
                                        TransactionRowCard(
                                            item = item,
                                            currencySymbol = currency,
                                            onClick = { onEditTransaction(item.transaction) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }

            // Monthly Cash-Flow Trend Card with Interactive Bar Tap Drill-Down
            HomeSection.CASH_FLOW_TREND ->
            if (prefs.homeShowCashFlowTrend) {
                item {
                    val hasTrendData = remember(uiState.cashFlowTrend) {
                        uiState.cashFlowTrend.any {
                            it.income > 0.0 || it.expense > 0.0 || it.savings > 0.0
                        }
                    }
                    val trendTransactions = remember(selectedTrendPoint, uiState.allTransactions) {
                        val point = selectedTrendPoint ?: return@remember emptyList()
                        val (startMs, endMs) = Formatters.monthRangeMillis(point.year, point.month)
                        uiState.allTransactions.filter { it.transaction.timestamp in startMs until endMs }
                    }

                    Surface(
                        shape = RoundedCornerShape(CornerExtraLargeDp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Monthly Cash-Flow Trends",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!hasTrendData) {
                                    Text(
                                        text = "6-month income, expense & savings history",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                        CashFlowTrendCanvasChart(
                            points = uiState.cashFlowTrend,
                            currencySymbol = currency,
                            onPointSelected = { point ->
                                selectedTrendPoint = point
                            }
                        )

                        AnimatedVisibility(
                            visible = selectedTrendPoint != null && trendTransactions.isNotEmpty(),
                            enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()) +
                                expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
                            exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                                shrinkVertically(MaterialTheme.motionScheme.defaultSpatialSpec())
                        ) {
                            val point = selectedTrendPoint
                            if (point != null) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("dashboard_trend_drilldown")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${Formatters.formatMonthYear(point.year, point.month)} (${trendTransactions.size} entries)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        TextButton(
                                            onClick = { selectedTrendPoint = null },
                                            modifier = Modifier.testTag("clear_dashboard_trend_drilldown")
                                        ) {
                                            Text("Close")
                                        }
                                    }

                                    trendTransactions.take(4).forEach { item ->
                                        TransactionRowCard(
                                            item = item,
                                            currencySymbol = currency,
                                            onClick = { onEditTransaction(item.transaction) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }

            HomeSection.RECENT_ACTIVITY ->
            // Recent Transactions Section Header & Items
            if (prefs.homeShowRecentActivity) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Activity",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(
                            onClick = onViewAllTransactions,
                            modifier = Modifier.testTag("see_all_transactions_button")
                        ) {
                            Text("See all")
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                val recentItems = (uiState.monthTransactions.ifEmpty { uiState.allTransactions }).take(5)
                if (recentItems.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No transactions yet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = recentItems,
                        key = { it.transaction.id }
                    ) { item ->
                        TransactionRowCard(
                            item = item,
                            currencySymbol = currency,
                            onClick = { onEditTransaction(item.transaction) },
                            modifier = Modifier.animateItem(
                                fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                            )
                        )
                    }
                }
            }
                }
            }
        }
    }

    if (showCalculatorSheet) {
        ExpressiveCalculatorSheet(
            currencySymbol = currency,
            onDismiss = { showCalculatorSheet = false },
            onLogResultAsExpense = { _ -> onQuickAddType(TransactionType.EXPENSE) }
        )
    }

    if (showAddBalanceSheet) {
        AddBalanceAdjustmentSheet(
            currencySymbol = currency,
            onDismiss = { showAddBalanceSheet = false },
            onSave = { delta, note ->
                onAddBalanceAdjustment(delta, note)
                showAddBalanceSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddBalanceAdjustmentSheet(
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (deltaAmount: Double, note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financeColors = LocalFinanceColors.current
    var modeIndex by remember { mutableIntStateOf(0) } // 0 = Add Funds, 1 = Subtract Correction
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = CornerExtraLargeIncreasedTopShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = FinFlowSpacing.xl)
                .navigationBarsPadding()
                .padding(bottom = FinFlowSpacing.xl)
                .testTag("add_balance_sheet"),
            verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.md)
        ) {
            Text(
                text = "Adjust Wallet Balance",
                style = FinFlowEmphasizedType.headlineSmall
            )
            Text(
                text = "Inject starting cash or untracked funds directly into Current Balance without creating a formal income transaction.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ExpressiveConnectedButtonGroup(
                options = listOf("Add Funds (+)", "Deduct (-)"),
                selectedIndex = modeIndex,
                onSelect = { modeIndex = it },
                activeContainerColors = listOf(financeColors.income, financeColors.expense),
                activeContentColors = listOf(financeColors.onIncome, financeColors.onExpense),
                tagPrefix = "balance_adjust_mode"
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { raw ->
                    if (raw.all { it.isDigit() || it == '.' } && raw.count { it == '.' } <= 1) {
                        amountText = raw.take(12)
                    }
                },
                label = { Text("Amount ($currencySymbol)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = CornerLargeShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_balance_amount_input")
            )

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 80) note = it },
                label = { Text("Reason (optional)") },
                placeholder = { Text("e.g. Opening wallet cash, reconciliation") },
                singleLine = true,
                shape = CornerLargeShape,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = CornerLargeIncreasedShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) { Text("Cancel") }

                Button(
                    onClick = {
                        val signedDelta = if (modeIndex == 0) parsedAmount else -parsedAmount
                        onSave(signedDelta, note)
                    },
                    enabled = parsedAmount > 0.0,
                    shape = CornerLargeIncreasedShape,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("confirm_add_balance_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Apply Adjustment", style = FinFlowEmphasizedType.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun MetricPillarTile(
    title: String,
    amount: String,
    icon: ImageVector,
    accent: Color,
    container: Color,
    onContainer: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val numericFont = LocalNumericFontFamily.current
    val outerRadius = CornerLargeIncreasedDp
    val innerShape = innerCornerShape(outerRadius, FinFlowSpacing.md)
    Surface(
        shape = CornerLargeIncreasedShape,
        color = container,
        modifier = modifier
            .heightIn(min = FinFlowSpacing.minTouchTarget)
            .clip(CornerLargeIncreasedShape)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(FinFlowSpacing.md),
            verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(innerShape)
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(17.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = onContainer.copy(alpha = 0.85f)
                )
                Text(
                    text = amount,
                    style = FinFlowEmphasizedType.titleMedium.copy(
                        fontFamily = numericFont
                    ),
                    color = onContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
