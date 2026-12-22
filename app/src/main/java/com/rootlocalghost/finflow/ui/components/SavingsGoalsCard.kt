package com.rootlocalghost.finflow.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.domain.model.SavingsGoal
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeIncreasedTopShape
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeShape
import com.rootlocalghost.finflow.ui.theme.CornerFullShape
import com.rootlocalghost.finflow.ui.theme.CornerLargeIncreasedShape
import com.rootlocalghost.finflow.ui.theme.CornerLargeShape
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeBurst
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import com.rootlocalghost.finflow.ui.theme.FinFlowSpacing
import com.rootlocalghost.finflow.ui.theme.LocalFinanceColors
import com.rootlocalghost.finflow.ui.theme.LocalNumericFontFamily

private val GoalIconChoices: List<Pair<String, ImageVector>> = listOf(
    "savings" to Icons.Rounded.Savings,
    "shield" to Icons.Rounded.Shield,
    "flight" to Icons.Rounded.Flight,
    "home" to Icons.Rounded.Home,
    "devices" to Icons.Rounded.Devices,
    "school" to Icons.Rounded.School
)

private fun goalIconFor(key: String): ImageVector =
    GoalIconChoices.firstOrNull { it.first == key }?.second ?: Icons.Rounded.Savings

/**
 * Material 3 Expressive Savings Goals / Envelopes card with animated progress rings,
 * one-tap funding, and goal creation/editing sheets.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SavingsGoalsCard(
    goals: List<SavingsGoal>,
    currencySymbol: String,
    onUpsertGoal: (SavingsGoal) -> Unit,
    onContributeGoal: (goalId: Long, amount: Double, alsoLogSavingsTx: Boolean) -> Unit,
    onDeleteGoal: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current
    val numericFont = LocalNumericFontFamily.current
    var editingGoal by remember { mutableStateOf<SavingsGoal?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var contributingGoal by remember { mutableStateOf<SavingsGoal?>(null) }

    val totalSaved = remember(goals) { goals.sumOf { it.currentAmount } }

    Surface(
        shape = CornerExtraLargeShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
            .fillMaxWidth()
            .testTag("savings_goals_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FinFlowSpacing.cardPaddingLarge),
            verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(FinFlowSpacing.md),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(ExpressiveBadgeBurst)
                            .background(financeColors.savingsContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Savings,
                            contentDescription = null,
                            tint = financeColors.onSavingsContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Savings Goals",
                            style = FinFlowEmphasizedType.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (goals.isEmpty()) {
                                "Create envelopes for targets"
                            } else {
                                "${goals.size} ${if (goals.size == 1) "goal" else "goals"} · ${Formatters.formatCompactMoney(totalSaved, currencySymbol)} saved"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                FilledTonalButton(
                    onClick = {
                        editingGoal = null
                        showCreateSheet = true
                    },
                    shape = CornerFullShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = FinFlowSpacing.minTouchTarget)
                        .testTag("add_savings_goal_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Goal", style = FinFlowEmphasizedType.labelMedium)
                }
            }

            if (goals.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.md)) {
                    goals.forEach { goal ->
                        SavingsGoalRow(
                            goal = goal,
                            currencySymbol = currencySymbol,
                            numericFont = numericFont,
                            onRowClick = {
                                editingGoal = goal
                                showCreateSheet = true
                            },
                            onFundClick = { contributingGoal = goal }
                        )
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        SavingsGoalEditorSheet(
            existing = editingGoal,
            currencySymbol = currencySymbol,
            onDismiss = { showCreateSheet = false },
            onSave = { goal ->
                onUpsertGoal(goal)
                showCreateSheet = false
            },
            onDelete = editingGoal?.let { existing ->
                {
                    onDeleteGoal(existing.id)
                    showCreateSheet = false
                }
            }
        )
    }

    contributingGoal?.let { target ->
        ContributeGoalSheet(
            goal = target,
            currencySymbol = currencySymbol,
            onDismiss = { contributingGoal = null },
            onContribute = { amount, alsoLog ->
                onContributeGoal(target.id, amount, alsoLog)
                contributingGoal = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SavingsGoalRow(
    goal: SavingsGoal,
    currencySymbol: String,
    numericFont: androidx.compose.ui.text.font.FontFamily,
    onRowClick: () -> Unit,
    onFundClick: () -> Unit
) {
    val financeColors = LocalFinanceColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = goal.progress,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "goal_progress_${goal.id}"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val ringColor = if (goal.progress >= 1f) financeColors.income else financeColors.savings

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CornerLargeShape)
            .clickable(onClick = onRowClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FinFlowSpacing.md)
    ) {
        Box(
            modifier = Modifier.size(50.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(50.dp)) {
                val strokeWidth = 4.dp.toPx()
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(ExpressiveBadgeScallop)
                    .background(financeColors.savingsContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = goalIconFor(goal.iconKey),
                    contentDescription = null,
                    tint = financeColors.onSavingsContainer,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = goal.title,
                    style = FinFlowEmphasizedType.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (goal.targetDateLabel.isNotBlank()) {
                    Surface(
                        shape = CornerFullShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = goal.targetDateLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = "${Formatters.formatCompactMoney(goal.currentAmount, currencySymbol)} of ${Formatters.formatCompactMoney(goal.targetAmount, currencySymbol)} · ${(goal.progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = numericFont),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        FilledTonalButton(
            onClick = onFundClick,
            shape = CornerFullShape,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier
                .heightIn(min = FinFlowSpacing.minTouchTarget)
                .testTag("fund_goal_${goal.id}")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(2.dp))
            Text("Fund", style = FinFlowEmphasizedType.labelMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SavingsGoalEditorSheet(
    existing: SavingsGoal?,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (SavingsGoal) -> Unit,
    onDelete: (() -> Unit)?
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var targetText by remember(existing) {
        mutableStateOf(existing?.targetAmount?.takeIf { it > 0 }?.toBigDecimal()?.stripTrailingZeros()?.toPlainString() ?: "")
    }
    var currentText by remember(existing) {
        mutableStateOf(existing?.currentAmount?.takeIf { it > 0 }?.toBigDecimal()?.stripTrailingZeros()?.toPlainString() ?: "")
    }
    var targetDateLabel by remember(existing) { mutableStateOf(existing?.targetDateLabel.orEmpty()) }
    var iconKey by remember(existing) { mutableStateOf(existing?.iconKey ?: "savings") }

    val parsedTarget = targetText.toDoubleOrNull() ?: 0.0
    val parsedCurrent = currentText.toDoubleOrNull() ?: 0.0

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
                .padding(bottom = FinFlowSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existing == null) "New Savings Goal" else "Edit Savings Goal",
                    style = FinFlowEmphasizedType.headlineSmall
                )
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete goal",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FinFlowSpacing.sm)
            ) {
                GoalIconChoices.forEach { (key, icon) ->
                    val selected = iconKey == key
                    Surface(
                        onClick = { iconKey = key },
                        shape = ExpressiveBadgeScallop,
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.size(FinFlowSpacing.minTouchTarget)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = key,
                                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 40) title = it },
                label = { Text("Goal name") },
                placeholder = { Text("e.g. Emergency Fund, Japan Trip") },
                singleLine = true,
                shape = CornerLargeShape,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FinFlowSpacing.sm)
            ) {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { raw ->
                        if (raw.all { it.isDigit() || it == '.' } && raw.count { it == '.' } <= 1) {
                            targetText = raw.take(12)
                        }
                    },
                    label = { Text("Target ($currencySymbol)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = CornerLargeShape,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = currentText,
                    onValueChange = { raw ->
                        if (raw.all { it.isDigit() || it == '.' } && raw.count { it == '.' } <= 1) {
                            currentText = raw.take(12)
                        }
                    },
                    label = { Text("Saved ($currencySymbol)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = CornerLargeShape,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = targetDateLabel,
                onValueChange = { if (it.length <= 24) targetDateLabel = it },
                label = { Text("Target date (optional)") },
                placeholder = { Text("e.g. Dec 2026") },
                singleLine = true,
                shape = CornerLargeShape,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FinFlowSpacing.sm)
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
                        onSave(
                            SavingsGoal(
                                id = existing?.id ?: 0L,
                                title = title.trim(),
                                targetAmount = parsedTarget,
                                currentAmount = parsedCurrent,
                                iconKey = iconKey,
                                targetDateLabel = targetDateLabel.trim(),
                                createdAt = existing?.createdAt ?: System.currentTimeMillis()
                            )
                        )
                    },
                    enabled = title.trim().isNotEmpty() && parsedTarget > 0.0,
                    shape = CornerLargeIncreasedShape,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (existing == null) "Create Goal" else "Save Goal", style = FinFlowEmphasizedType.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContributeGoalSheet(
    goal: SavingsGoal,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onContribute: (amount: Double, alsoLogSavingsTx: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf("") }
    var alsoLogTx by remember { mutableStateOf(true) }
    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val quickAmounts = listOf(100, 500, 1000, 5000)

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
                .padding(bottom = FinFlowSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.md)
        ) {
            Text(
                text = "Fund ${goal.title}",
                style = FinFlowEmphasizedType.headlineSmall
            )
            Text(
                text = "${Formatters.formatMoney(goal.currentAmount, currencySymbol)} saved of ${Formatters.formatMoney(goal.targetAmount, currencySymbol)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FinFlowSpacing.sm)
            ) {
                quickAmounts.forEach { preset ->
                    FilledTonalButton(
                        onClick = { amountText = preset.toString() },
                        shape = CornerFullShape,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = FinFlowSpacing.minTouchTarget)
                    ) {
                        Text("+$preset", style = FinFlowEmphasizedType.labelSmall)
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { raw ->
                    if (raw.all { it.isDigit() || it == '.' } && raw.count { it == '.' } <= 1) {
                        amountText = raw.take(12)
                    }
                },
                label = { Text("Contribution ($currencySymbol)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = CornerLargeShape,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = FinFlowSpacing.md)) {
                    Text("Log to Savings Ledger", style = FinFlowEmphasizedType.titleSmall)
                    Text(
                        text = "Also record this transfer in this month's ledger",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ExpressiveSwitch(checked = alsoLogTx, onCheckedChange = { alsoLogTx = it })
            }

            ExpressiveButton(
                onClick = { onContribute(parsedAmount, alsoLogTx) },
                enabled = parsedAmount > 0.0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add to Goal", style = FinFlowEmphasizedType.labelLarge)
            }
        }
    }
}
