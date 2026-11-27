package com.example.ui.screens.settings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.Category
import com.example.domain.model.CategoryBudget
import com.example.domain.model.CategoryBudgetStatus
import com.example.domain.model.TransactionType
import com.example.domain.util.Formatters
import com.example.ui.components.CategoryIconMapper
import com.example.ui.components.EditCategoryBudgetDialog
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.LocalNumericFontFamily
import com.example.ui.theme.resolvedAccentColor

/**
 * Dedicated Settings screen for optional category-specific monthly spending limits.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BudgetSettingsScreen(
    budgetsEnabled: Boolean,
    categories: List<Category>,
    existingBudgets: Map<Long, CategoryBudget>,
    budgetStatuses: List<CategoryBudgetStatus>,
    spentByCategoryId: Map<Long, Double>,
    currencySymbol: String,
    onToggleBudgetsEnabled: (Boolean) -> Unit,
    onSaveBudget: (categoryId: Long, monthlyLimit: Double, warningThresholdPercent: Int) -> Unit,
    onRemoveBudget: (categoryId: Long) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val numericFont = LocalNumericFontFamily.current
    val financeColors = LocalFinanceColors.current
    val expenseCategories = remember(categories) {
        categories.filter { it.type == TransactionType.EXPENSE }
    }
    var editingCategory by remember { mutableStateOf<Category?>(null) }

    val totalLimit = remember(budgetStatuses) { budgetStatuses.sumOf { it.monthlyLimit } }
    val totalSpentInBudgeted = remember(budgetStatuses) { budgetStatuses.sumOf { it.spentAmount } }
    val aggregateFraction = if (totalLimit > 0.0) {
        (totalSpentInBudgeted / totalLimit).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedAggregateProgress by animateFloatAsState(
        targetValue = aggregateFraction,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "budget_settings_aggregate_progress"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("budget_settings_screen"),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = 124.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header with Back button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("budget_settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Settings"
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "Monthly Budget Limits",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Optional per-category monthly spending caps",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Optional feature master toggle card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Show on Dashboard (Optional)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (budgetsEnabled) {
                                    "Progress bars appear on your dashboard for budgeted categories"
                                } else {
                                    "Hidden from dashboard · Your saved limits remain preserved"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Switch(
                            checked = budgetsEnabled,
                            onCheckedChange = onToggleBudgetsEnabled,
                            modifier = Modifier.testTag("budget_settings_enabled_switch")
                        )
                    }
                }
            }

            // Aggregate progress overview if any limits are defined
            if (budgetStatuses.isNotEmpty()) {
                item {
                    val overAggregate = totalSpentInBudgeted > totalLimit
                    val barColor = if (overAggregate) MaterialTheme.colorScheme.error else financeColors.income

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total Budgeted (${budgetStatuses.size} categories)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${Formatters.formatCompactMoney(totalSpentInBudgeted, currencySymbol)} / ${Formatters.formatCompactMoney(totalLimit, currencySymbol)}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = numericFont,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = barColor
                                )
                            }
                            LinearProgressIndicator(
                                progress = { animatedAggregateProgress },
                                color = barColor,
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
            }

            item {
                Text(
                    text = "Expense Categories (Leave blank for no limit)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(expenseCategories, key = { it.id }) { category ->
                val budget = existingBudgets[category.id]
                val spent = spentByCategoryId[category.id] ?: 0.0
                val catColor = category.resolvedAccentColor()
                val progress = if (budget != null && budget.monthlyLimit > 0.0) {
                    (spent / budget.monthlyLimit).toFloat().coerceIn(0f, 1f)
                } else {
                    0f
                }
                val isOver = budget != null && spent > budget.monthlyLimit
                val isNear = budget != null && (progress * 100f).toInt() >= budget.warningThresholdPercent
                val barColor = when {
                    isOver -> MaterialTheme.colorScheme.error
                    isNear -> financeColors.warning
                    else -> financeColors.income
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { editingCategory = category }
                        .testTag("budget_settings_category_${category.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(catColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = CategoryIconMapper.iconFor(category.iconKey),
                                    contentDescription = null,
                                    tint = catColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (budget != null) {
                                        "Limit: ${Formatters.formatMoney(budget.monthlyLimit, currencySymbol)} · Alert at ${budget.warningThresholdPercent}%"
                                    } else {
                                        "No limit set · Spent ${Formatters.formatCompactMoney(spent, currencySymbol)} this month"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (budget != null) {
                                IconButton(
                                    onClick = { onRemoveBudget(category.id) },
                                    modifier = Modifier.testTag("budget_settings_remove_${category.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove monthly limit",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Set monthly limit",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        if (budget != null) {
                            LinearProgressIndicator(
                                progress = { progress },
                                color = barColor,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }
        }
    }

    editingCategory?.let { cat ->
        EditCategoryBudgetDialog(
            category = cat,
            existingBudget = existingBudgets[cat.id],
            currencySymbol = currencySymbol,
            onDismiss = { editingCategory = null },
            onSave = { limit, threshold ->
                onSaveBudget(cat.id, limit, threshold)
                if (!budgetsEnabled) {
                    onToggleBudgetsEnabled(true)
                }
                editingCategory = null
            }
        )
    }
}
