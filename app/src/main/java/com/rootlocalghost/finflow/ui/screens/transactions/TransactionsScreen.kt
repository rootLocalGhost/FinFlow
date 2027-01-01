package com.rootlocalghost.finflow.ui.screens.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.domain.model.Transaction
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.model.TransactionWithCategory
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.ui.components.CalendarTimelineCard
import com.rootlocalghost.finflow.ui.components.ExpressiveConnectedButtonGroup
import com.rootlocalghost.finflow.ui.components.ExpressiveHeroSummaryCard
import com.rootlocalghost.finflow.ui.components.ExpressiveMetricBentoTile
import com.rootlocalghost.finflow.ui.components.ExpressiveScreenHeader
import com.rootlocalghost.finflow.ui.components.TransactionDetailSplitSheet
import com.rootlocalghost.finflow.ui.components.TransactionRowCard
import java.util.Calendar
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeDp
import com.rootlocalghost.finflow.ui.theme.CornerLargeIncreasedDp
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeBurst
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeClover
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import com.rootlocalghost.finflow.ui.theme.FinFlowSpacing
import com.rootlocalghost.finflow.ui.theme.LocalFinanceColors
import com.rootlocalghost.finflow.ui.theme.LocalNumericFontFamily
import com.rootlocalghost.finflow.ui.viewmodel.FinFlowUiState

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TransactionsScreen(
    uiState: FinFlowUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpCurrentMonth: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onFilterTypeChange: (TransactionType?) -> Unit,
    onEditTransaction: (Transaction) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
    onSplitTransaction: (personName: String, splitAmount: Double, note: String) -> Unit = { _, _, _ -> },
    onRefundTransaction: ((Transaction, Double, String) -> Unit)? = null,
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val currency = uiState.preferences.currencySymbol
    val filtered = uiState.filteredLedgerTransactions
    var viewModeIndex by rememberSaveable { mutableIntStateOf(0) } // 0 = List, 1 = Calendar
    var selectedCalendarDay by remember(uiState.selectedMonth) { mutableStateOf<Int?>(null) }
    var selectedDetailItem by remember { mutableStateOf<TransactionWithCategory?>(null) }

    val dayFiltered = remember(filtered, viewModeIndex, selectedCalendarDay, uiState.selectedMonth) {
        val targetDay = if (viewModeIndex == 1) selectedCalendarDay else null
        if (targetDay == null) {
            filtered
        } else {
            val cal = Calendar.getInstance()
            filtered.filter { item ->
                cal.timeInMillis = item.transaction.timestamp
                cal.get(Calendar.YEAR) == uiState.selectedMonth.year &&
                    cal.get(Calendar.MONTH) == uiState.selectedMonth.month &&
                    cal.get(Calendar.DAY_OF_MONTH) == targetDay
            }
        }
    }

    val groupedByDay = remember(dayFiltered) {
        dayFiltered.groupBy { Formatters.formatDayHeader(it.transaction.timestamp) }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = FinFlowSpacing.maxContentWidth)
                .testTag("transactions_screen"),
            contentPadding = FinFlowSpacing.topLevelScreenPadding,
            verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.sectionGap)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExpressiveScreenHeader(
                        title = "Ledger",
                        subtitle = "${filtered.size} ${if (filtered.size == 1) "entry" else "entries"} · ${Formatters.formatMonthYear(uiState.selectedMonth.year, uiState.selectedMonth.month)}",
                        trailing = {
                            Surface(
                                onClick = onOpenSettings,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("transactions_settings_gear")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "Settings"
                                    )
                                }
                            }
                        }
                    )

                    val carryText = if (uiState.monthSummary.openingBalance != 0.0) {
                        "Carried ${Formatters.formatCompactMoney(uiState.monthSummary.openingBalance, currency, showSign = true)}"
                    } else null
                    ExpressiveHeroSummaryCard(
                        title = "Account Balance",
                        primaryValue = Formatters.formatMoney(uiState.monthSummary.netBalance, currency),
                        icon = Icons.Rounded.AccountBalanceWallet,
                        badgeText = "${filtered.size}",
                        subtitle = carryText,
                        monthLabel = Formatters.formatMonthYear(uiState.selectedMonth.year, uiState.selectedMonth.month),
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth,
                        onJumpCurrentMonth = onJumpCurrentMonth
                    )

                    val financeColors = LocalFinanceColors.current
                    val summary = uiState.monthSummary
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExpressiveMetricBentoTile(
                            label = "Expenses",
                            value = Formatters.formatCompactMoney(summary.totalExpense, currency),
                            subtitle = if (uiState.ledgerFilterType == TransactionType.EXPENSE) "Filtered" else "Tap to filter",
                            icon = Icons.Rounded.ArrowUpward,
                            containerColor = financeColors.expenseContainer,
                            contentColor = financeColors.onExpenseContainer,
                            accentColor = financeColors.expense,
                            badgeShape = ExpressiveBadgeClover,
                            selected = uiState.ledgerFilterType == TransactionType.EXPENSE,
                            compact = true,
                            onClick = {
                                onFilterTypeChange(
                                    if (uiState.ledgerFilterType == TransactionType.EXPENSE) null else TransactionType.EXPENSE
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("ledger_filter_1")
                        )
                        ExpressiveMetricBentoTile(
                            label = "Income",
                            value = Formatters.formatCompactMoney(summary.totalIncome, currency),
                            subtitle = if (uiState.ledgerFilterType == TransactionType.INCOME) "Filtered" else "Tap to filter",
                            icon = Icons.Rounded.ArrowDownward,
                            containerColor = financeColors.incomeContainer,
                            contentColor = financeColors.onIncomeContainer,
                            accentColor = financeColors.income,
                            badgeShape = ExpressiveBadgeScallop,
                            selected = uiState.ledgerFilterType == TransactionType.INCOME,
                            compact = true,
                            onClick = {
                                onFilterTypeChange(
                                    if (uiState.ledgerFilterType == TransactionType.INCOME) null else TransactionType.INCOME
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("ledger_filter_2")
                        )
                        ExpressiveMetricBentoTile(
                            label = "Savings",
                            value = Formatters.formatCompactMoney(summary.totalSavings, currency),
                            subtitle = if (uiState.ledgerFilterType == TransactionType.SAVINGS) "Filtered" else "Tap to filter",
                            icon = Icons.Rounded.Savings,
                            containerColor = financeColors.savingsContainer,
                            contentColor = financeColors.onSavingsContainer,
                            accentColor = financeColors.savings,
                            badgeShape = ExpressiveBadgeBurst,
                            selected = uiState.ledgerFilterType == TransactionType.SAVINGS,
                            compact = true,
                            onClick = {
                                onFilterTypeChange(
                                    if (uiState.ledgerFilterType == TransactionType.SAVINGS) null else TransactionType.SAVINGS
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("ledger_filter_3")
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = { Text("Search category or note...") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Search"
                                )
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear search"
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ledger_search_input")
                        )
                    }

                    ExpressiveConnectedButtonGroup(
                        options = listOf("List", "Calendar"),
                        selectedIndex = viewModeIndex,
                        onSelect = { viewModeIndex = it },
                        tagPrefix = "ledger_view_mode"
                    )
                }
            }

            if (viewModeIndex == 1) {
                item {
                    CalendarTimelineCard(
                        selectedMonth = uiState.selectedMonth,
                        transactions = filtered,
                        recurringBills = uiState.recurringBills,
                        selectedDayOfMonth = selectedCalendarDay,
                        onSelectDay = { selectedCalendarDay = it },
                        currencySymbol = currency
                    )
                }
            }

            if (groupedByDay.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(CornerExtraLargeDp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = "No matching entries",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Try adjusting your filter or tap Quick Log to add a new transaction.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                groupedByDay.forEach { (dayLabel, entries) ->
                    item(key = "header_$dayLabel") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, start = 4.dp, end = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dayLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${entries.size} ${if (entries.size == 1) "item" else "items"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    items(entries, key = { it.transaction.id }) { item ->
                        TransactionRowCard(
                            item = item,
                            currencySymbol = currency,
                            onClick = { selectedDetailItem = item },
                            onDelete = { onDeleteTransaction(item.transaction) },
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

    selectedDetailItem?.let { detailItem ->
        val monthTotalForType = when (detailItem.transaction.type) {
            TransactionType.INCOME -> uiState.monthSummary.totalIncome
            TransactionType.EXPENSE -> uiState.monthSummary.totalExpense
            TransactionType.SAVINGS -> uiState.monthSummary.totalSavings
        }
        TransactionDetailSplitSheet(
            item = detailItem,
            monthTotalForType = monthTotalForType,
            currencySymbol = currency,
            onDismiss = { selectedDetailItem = null },
            onEdit = onEditTransaction,
            onDelete = onDeleteTransaction,
            onSplitAsDebt = onSplitTransaction,
            onRefundExpense = onRefundTransaction
        )
    }
}
