package com.example.ui.screens.analytics

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.Category
import com.example.domain.model.CategoryBreakdown
import com.example.domain.model.MonthlyCashFlowPoint
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.domain.model.TransactionWithCategory
import com.example.domain.util.Formatters
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.ui.components.CashFlowTrendCanvasChart
import com.example.ui.components.CategoryIconMapper
import com.example.ui.components.ExpressiveAnimatedCardSurface
import com.example.ui.components.ExpressiveConnectedButtonGroup
import com.example.ui.components.InteractiveCategoryDonutChart
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.CornerExtraLargeDp
import com.example.ui.theme.CornerExtraLargeIncreasedDp
import com.example.ui.theme.CornerLargeIncreasedDp
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.LocalNumericFontFamily
import com.example.ui.theme.innerCornerRadius
import com.example.ui.theme.resolvedAccentColor
import com.example.ui.viewmodel.FinFlowUiState
import java.util.Calendar

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    uiState: FinFlowUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpCurrentMonth: () -> Unit,
    onEditTransaction: (Transaction) -> Unit = {},
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val currency = uiState.preferences.currencySymbol
    val financeColors = LocalFinanceColors.current
    val numericFont = LocalNumericFontFamily.current
    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var drillDownCategory by remember(selectedType, uiState.selectedMonth) {
        mutableStateOf<Category?>(null)
    }
    var showCategorySheet by remember(selectedType, uiState.selectedMonth) {
        mutableStateOf(false)
    }
    var drillDownMonthPoint by remember(uiState.selectedMonth) {
        mutableStateOf<MonthlyCashFlowPoint?>(null)
    }

    val activeBreakdowns = when (selectedType) {
        TransactionType.EXPENSE -> uiState.expenseBreakdown
        TransactionType.INCOME -> uiState.incomeBreakdown
        TransactionType.SAVINGS -> uiState.savingsBreakdown
    }

    val categoryDrillDownTransactions = remember(uiState.monthTransactions, selectedType, drillDownCategory) {
        val cat = drillDownCategory ?: return@remember emptyList()
        uiState.monthTransactions.filter {
            it.transaction.type == selectedType && it.category.id == cat.id
        }
    }

    val trendDrillDownTransactions = remember(uiState.allTransactions, drillDownMonthPoint) {
        val pt = drillDownMonthPoint ?: return@remember emptyList()
        val (start, end) = Formatters.monthRangeMillis(pt.year, pt.month)
        uiState.allTransactions
            .filter { it.transaction.timestamp in start until end }
    }

    val daysInMonth = remember(uiState.selectedMonth) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, uiState.selectedMonth.year)
            set(Calendar.MONTH, uiState.selectedMonth.month)
            set(Calendar.DAY_OF_MONTH, 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
    }

    val dailyExpenseAvg = uiState.monthSummary.totalExpense / daysInMonth

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("analytics_screen"),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onNavigateBack != null) {
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.analytics_title),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    MonthSelectorBar(
                        selectedMonth = uiState.selectedMonth,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth,
                        onJumpCurrentMonth = onJumpCurrentMonth
                    )

                    val heroStart = MaterialTheme.colorScheme.secondary
                    val heroEnd = MaterialTheme.colorScheme.primary
                    val isLightHero = (heroStart.luminance() + heroEnd.luminance()) * 0.5f > 0.45f
                    val heroContent = if (isLightHero) Color(0xFF111318) else Color.White
                    val heroSecondaryContent = heroContent.copy(alpha = 0.82f)

                    ExpressiveAnimatedCardSurface(
                        shape = RoundedCornerShape(CornerExtraLargeDp),
                        gradientColors = listOf(heroStart, heroEnd)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Daily Expense Avg",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = heroSecondaryContent
                                )
                                Text(
                                    text = Formatters.formatMoney(dailyExpenseAvg, currency),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = numericFont,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = heroContent
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${uiState.monthSummary.savingsRate.toInt()}% Savings",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = heroContent
                                )
                                Text(
                                    text = "${uiState.monthTransactions.size} transactions",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = heroSecondaryContent
                                )
                            }
                        }
                    }
                }
            }

            // Key Ratios Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(CornerLargeIncreasedDp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.analytics_savings_rate),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${String.format(java.util.Locale.US, "%.1f", uiState.monthSummary.savingsRate)}%",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = numericFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = financeColors.savings
                            )
                            Text(
                                text = "of monthly income",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(CornerLargeIncreasedDp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.analytics_daily_avg),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = Formatters.formatCompactMoney(dailyExpenseAvg, currency),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = numericFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = financeColors.expense
                            )
                            Text(
                                text = "across $daysInMonth days",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Connected ButtonGroup Type Selector
            item {
                ExpressiveConnectedButtonGroup(
                    options = TransactionType.entries.map { it.label },
                    selectedIndex = TransactionType.entries.indexOf(selectedType),
                    onSelect = { idx -> selectedType = TransactionType.entries[idx] },
                    tagPrefix = "analytics_tab",
                    activeContainerColors = listOf(
                        financeColors.expense,
                        financeColors.income,
                        financeColors.savings
                    ),
                    activeContentColors = listOf(
                        financeColors.onExpense,
                        financeColors.onIncome,
                        financeColors.onSavings
                    )
                )
            }

            // Interactive Donut Chart Card
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "${selectedType.label} ${stringResource(R.string.analytics_distribution_suffix)}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        InteractiveCategoryDonutChart(
                            breakdowns = activeBreakdowns,
                            currencySymbol = currency,
                            emptyTitle = "No ${selectedType.label.lowercase()} records",
                            emptySubtitle = "Entries logged as ${selectedType.label} will appear here automatically.",
                            selectedCategoryId = drillDownCategory?.id,
                            onCategorySelected = { cat ->
                                drillDownCategory = cat
                                showCategorySheet = cat != null
                            }
                        )

                        AnimatedVisibility(
                            visible = drillDownCategory != null && categoryDrillDownTransactions.isNotEmpty(),
                            enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()) +
                                expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
                            exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                                shrinkVertically(MaterialTheme.motionScheme.defaultSpatialSpec())
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .testTag("analytics_donut_drilldown")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${drillDownCategory?.name.orEmpty()} (${categoryDrillDownTransactions.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(
                                            onClick = { showCategorySheet = true },
                                            modifier = Modifier.testTag("analytics_open_drilldown_sheet")
                                        ) {
                                            Text(
                                                stringResource(
                                                    R.string.analytics_view_all_entries,
                                                    categoryDrillDownTransactions.size
                                                )
                                            )
                                        }
                                        TextButton(onClick = {
                                            drillDownCategory = null
                                            showCategorySheet = false
                                        }) {
                                            Text("Clear")
                                        }
                                    }
                                }
                                categoryDrillDownTransactions.take(4).forEach { tx ->
                                    TransactionRowCard(
                                        item = tx,
                                        currencySymbol = currency,
                                        onClick = { onEditTransaction(tx.transaction) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Ranked Category Breakdown Rows (tap any bar to drill down)
            if (activeBreakdowns.isNotEmpty()) {
                item {
                    Text(
                        text = "Top ${selectedType.label} Categories",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(activeBreakdowns.indices.toList(), key = { activeBreakdowns[it].category.id }) { idx ->
                    val breakdown = activeBreakdowns[idx]
                    val isSelected = drillDownCategory?.id == breakdown.category.id
                    CategoryBreakdownBarRow(
                        breakdown = breakdown,
                        slotIndex = idx,
                        currencySymbol = currency,
                        isSelected = isSelected,
                        onClick = {
                            if (isSelected) {
                                showCategorySheet = true
                            } else {
                                drillDownCategory = breakdown.category
                                showCategorySheet = true
                            }
                        },
                        modifier = Modifier.animateItem(
                            fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                            placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                        )
                    )
                }
            }

            // 6-Month Cash-Flow Trends
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.analytics_six_month_flow),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        CashFlowTrendCanvasChart(
                            points = uiState.cashFlowTrend,
                            currencySymbol = currency,
                            onPointSelected = { pt ->
                                drillDownMonthPoint = if (
                                    drillDownMonthPoint?.year == pt.year &&
                                    drillDownMonthPoint?.month == pt.month
                                ) {
                                    null
                                } else {
                                    pt
                                }
                            }
                        )

                        AnimatedVisibility(
                            visible = drillDownMonthPoint != null && trendDrillDownTransactions.isNotEmpty(),
                            enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()) +
                                expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
                            exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                                shrinkVertically(MaterialTheme.motionScheme.defaultSpatialSpec())
                        ) {
                            val pt = drillDownMonthPoint
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .testTag("analytics_trend_drilldown")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (pt != null) {
                                            "Activity · ${Formatters.formatMonthYear(pt.year, pt.month)} (${trendDrillDownTransactions.size})"
                                        } else {
                                            "Month Activity"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(onClick = { drillDownMonthPoint = null }) {
                                        Text("Clear")
                                    }
                                }
                                trendDrillDownTransactions.take(8).forEach { tx ->
                                    TransactionRowCard(
                                        item = tx,
                                        currencySymbol = currency,
                                        onClick = { onEditTransaction(tx.transaction) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val activeSheetCategory = drillDownCategory
    if (showCategorySheet && activeSheetCategory != null) {
        val activeSlot = activeBreakdowns.indexOfFirst { it.category.id == activeSheetCategory.id }
        CategoryDrillDownBottomSheet(
            category = activeSheetCategory,
            slotIndex = activeSlot,
            periodLabel = Formatters.formatMonthYear(uiState.selectedMonth.year, uiState.selectedMonth.month),
            transactions = categoryDrillDownTransactions,
            currencySymbol = currency,
            onDismiss = { showCategorySheet = false },
            onEditTransaction = { tx ->
                showCategorySheet = false
                onEditTransaction(tx)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDrillDownBottomSheet(
    category: Category,
    slotIndex: Int,
    periodLabel: String,
    transactions: List<TransactionWithCategory>,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onEditTransaction: (Transaction) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = category.resolvedAccentColor(slotIndex)
    val total = remember(transactions) { transactions.sumOf { it.transaction.amount } }
    val numericFont = LocalNumericFontFamily.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = CornerExtraLargeIncreasedDp, topEnd = CornerExtraLargeIncreasedDp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
                .testTag("analytics_drilldown_modal"),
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
                            .size(44.dp)
                            .clip(RoundedCornerShape(innerCornerRadius(CornerExtraLargeIncreasedDp, 20.dp)))
                            .background(accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = CategoryIconMapper.iconFor(category.iconKey),
                            contentDescription = category.name,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$periodLabel · ${transactions.size} ${if (transactions.size == 1) "entry" else "entries"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Formatters.formatMoney(total, currencySymbol),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = numericFont,
                            fontWeight = FontWeight.Bold
                        ),
                        color = accent
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close"
                        )
                    }
                }
            }

            if (transactions.isEmpty()) {
                Text(
                    text = "No entries recorded for this category in $periodLabel.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(transactions, key = { it.transaction.id }) { item ->
                        TransactionRowCard(
                            item = item,
                            currencySymbol = currencySymbol,
                            onClick = { onEditTransaction(item.transaction) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CategoryBreakdownBarRow(
    breakdown: CategoryBreakdown,
    slotIndex: Int,
    currencySymbol: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val numericFont = LocalNumericFontFamily.current
    val catColor = breakdown.category.resolvedAccentColor(slotIndex)
    val animatedProgress by animateFloatAsState(
        targetValue = (breakdown.percentage / 100f).coerceIn(0f, 1f),
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "category_progress"
    )
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "category_row_container"
    )
    val outerRadius = CornerLargeIncreasedDp
    val innerIconRadius = innerCornerRadius(outerRadius, 14.dp)

    Surface(
        shape = RoundedCornerShape(outerRadius),
        color = containerColor,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(outerRadius))
            .then(
                if (isSelected) {
                    Modifier.border(1.5.dp, catColor, RoundedCornerShape(outerRadius))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .testTag("analytics_category_bar_${breakdown.category.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(innerIconRadius))
                        .background(catColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = CategoryIconMapper.iconFor(breakdown.category.iconKey),
                        contentDescription = breakdown.category.name,
                        tint = catColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = breakdown.category.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${breakdown.transactionCount} ${if (breakdown.transactionCount == 1) "entry" else "entries"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Formatters.formatMoney(breakdown.totalAmount, currencySymbol),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = numericFont,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "${String.format(java.util.Locale.US, "%.1f", breakdown.percentage)}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = catColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                color = catColor,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}
