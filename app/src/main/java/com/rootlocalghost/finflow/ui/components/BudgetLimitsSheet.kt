package com.rootlocalghost.finflow.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.domain.model.Category
import com.rootlocalghost.finflow.domain.model.CategoryBudget
import com.rootlocalghost.finflow.domain.model.CategoryBudgetStatus
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.ui.theme.LocalFinanceColors
import com.rootlocalghost.finflow.ui.theme.LocalNumericFontFamily
import com.rootlocalghost.finflow.ui.theme.resolvedAccentColor
import kotlin.math.roundToInt

/**
 * Calm, utilitarian Dashboard card highlighting monthly category budgets,
 * automatically emphasizing categories nearing or exceeding their set limit with a progress bar.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DashboardBudgetLimitsCard(
    budgetsEnabled: Boolean,
    allBudgets: List<CategoryBudgetStatus>,
    nearingAlerts: List<CategoryBudgetStatus>,
    currencySymbol: String,
    onManageBudgets: () -> Unit,
    onHideBudgets: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!budgetsEnabled) return

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
            .fillMaxWidth()
            .testTag("dashboard_budget_card")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (nearingAlerts.isNotEmpty()) Icons.Rounded.WarningAmber else Icons.Rounded.Speed,
                        contentDescription = null,
                        tint = if (nearingAlerts.isNotEmpty()) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (nearingAlerts.isNotEmpty()) "Budget Alerts" else "Monthly Spending Limits",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when {
                                allBudgets.isEmpty() -> "Optional · Set monthly spending limits per category"
                                nearingAlerts.isNotEmpty() ->
                                    "${nearingAlerts.size} ${if (nearingAlerts.size == 1) "category" else "categories"} nearing or over limit"
                                else -> "All ${allBudgets.size} category limits on track"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (nearingAlerts.isNotEmpty()) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }

                if (allBudgets.isNotEmpty()) {
                    TextButton(
                        onClick = onManageBudgets,
                        modifier = Modifier.testTag("manage_budgets_button")
                    ) {
                        Text("Settings")
                    }
                }
            }

            if (allBudgets.isNotEmpty()) {
                val displayItems = if (nearingAlerts.isNotEmpty()) {
                    nearingAlerts.take(4)
                } else {
                    allBudgets.take(4)
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    displayItems.forEach { status ->
                        BudgetProgressItemRow(
                            status = status,
                            currencySymbol = currencySymbol,
                            onClick = onManageBudgets
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onManageBudgets,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("manage_budgets_button")
                    ) {
                        Text("Set Limits")
                    }
                    TextButton(
                        onClick = onHideBudgets,
                        modifier = Modifier.testTag("hide_optional_budgets_button")
                    ) {
                        Text("Hide")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BudgetProgressItemRow(
    status: CategoryBudgetStatus,
    currencySymbol: String,
    onClick: () -> Unit
) {
    val numericFont = LocalNumericFontFamily.current
    val financeColors = LocalFinanceColors.current
    val catColor = status.category.resolvedAccentColor()

    val barColor = when {
        status.isOverLimit -> MaterialTheme.colorScheme.error
        status.isNearingLimit -> financeColors.warning
        else -> financeColors.income
    }

    val animatedProgress by animateFloatAsState(
        targetValue = status.progressFraction.coerceIn(0f, 1f),
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "budget_progress_${status.category.id}"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(catColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = CategoryIconMapper.iconFor(status.category.iconKey),
                        contentDescription = null,
                        tint = catColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = status.category.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "${Formatters.formatCompactMoney(status.spentAmount, currencySymbol)} / ${Formatters.formatCompactMoney(status.monthlyLimit, currencySymbol)}",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = numericFont,
                    fontWeight = FontWeight.Bold
                ),
                color = if (status.isNearingLimit) barColor else MaterialTheme.colorScheme.onSurface
            )
        }

        LinearWavyProgressIndicator(
            progress = { animatedProgress },
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val statusLabel = when {
                status.isOverLimit ->
                    "Over by ${Formatters.formatMoney(-status.remainingAmount, currencySymbol)}"
                status.isNearingLimit ->
                    "Nearing limit · ${Formatters.formatMoney(status.remainingAmount, currencySymbol)} left"
                else ->
                    "${Formatters.formatMoney(status.remainingAmount, currencySymbol)} remaining"
            }
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (status.isNearingLimit) barColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${status.percentUsed}%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = numericFont,
                    fontWeight = FontWeight.Bold
                ),
                color = barColor
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetLimitsModalSheet(
    categories: List<Category>,
    existingBudgets: Map<Long, CategoryBudget>,
    spentByCategoryId: Map<Long, Double>,
    currencySymbol: String,
    onSaveBudget: (categoryId: Long, monthlyLimit: Double, warningThresholdPercent: Int) -> Unit,
    onRemoveBudget: (categoryId: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val expenseCategories = remember(categories) {
        categories.filter { it.type == TransactionType.EXPENSE }
    }
    var editingCategory by remember { mutableStateOf<Category?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = com.rootlocalghost.finflow.ui.theme.CornerExtraLargeIncreasedTopShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
                .testTag("budget_limits_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Monthly Category Budgets",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tap any expense category to set a monthly spending cap and alert threshold.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(expenseCategories, key = { it.id }) { category ->
                    val budget = existingBudgets[category.id]
                    val spent = spentByCategoryId[category.id] ?: 0.0
                    val catColor = category.resolvedAccentColor()

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { editingCategory = category }
                            .testTag("budget_category_row_${category.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                        "Limit: ${Formatters.formatMoney(budget.monthlyLimit, currencySymbol)} · Alert at ${budget.warningThresholdPercent}% · Spent ${Formatters.formatCompactMoney(spent, currencySymbol)}"
                                    } else {
                                        "No limit set · Spent ${Formatters.formatCompactMoney(spent, currencySymbol)}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (budget != null) {
                                IconButton(
                                    onClick = { onRemoveBudget(category.id) },
                                    modifier = Modifier.testTag("remove_budget_${category.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove limit",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Set limit",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editingCategory?.let { cat ->
        val existing = existingBudgets[cat.id]
        EditCategoryBudgetDialog(
            category = cat,
            existingBudget = existing,
            currencySymbol = currencySymbol,
            onDismiss = { editingCategory = null },
            onSave = { limit, threshold ->
                onSaveBudget(cat.id, limit, threshold)
                editingCategory = null
            }
        )
    }
}

@Composable
fun EditCategoryBudgetDialog(
    category: Category,
    existingBudget: CategoryBudget?,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (limit: Double, thresholdPercent: Int) -> Unit
) {
    var limitInput by remember(existingBudget) {
        mutableStateOf(
            existingBudget?.monthlyLimit?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var thresholdPercent by remember(existingBudget) {
        mutableIntStateOf(existingBudget?.warningThresholdPercent ?: 80)
    }
    val parsedLimit = limitInput.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Budget for ${category.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = limitInput,
                    onValueChange = { raw ->
                        if (raw.all { it.isDigit() || it == '.' } && raw.count { it == '.' } <= 1) {
                            limitInput = raw.take(12)
                        }
                    },
                    label = { Text("Monthly Limit ($currencySymbol)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_limit_input")
                )

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Dashboard Alert Threshold",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "$thresholdPercent%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = thresholdPercent.toFloat(),
                        onValueChange = { thresholdPercent = it.roundToInt() },
                        valueRange = 50f..95f,
                        steps = 8
                    )
                    Text(
                        text = "Highlights a warning progress bar on your dashboard once spending reaches $thresholdPercent% of this limit.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(parsedLimit, thresholdPercent) },
                enabled = parsedLimit > 0.0,
                modifier = Modifier.testTag("save_budget_limit_button")
            ) {
                Text("Save Limit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
