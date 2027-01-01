package com.rootlocalghost.finflow.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.domain.model.ExpensePlanWithActuals
import com.rootlocalghost.finflow.domain.model.PlanVisualMode
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeDp
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import com.rootlocalghost.finflow.ui.theme.FinFlowSpacing
import com.rootlocalghost.finflow.ui.theme.JetBrainsMonoFamily
import com.rootlocalghost.finflow.ui.theme.LocalFinanceColors

data class StudioTurnNote(
    val isUser: Boolean,
    val text: String,
    val badge: String? = null
)

data class MoneyStudioUiState(
    val activePlan: ExpensePlanWithActuals? = null,
    val selectedVisualMode: PlanVisualMode = PlanVisualMode.PIE,
    val proactivePromptText: String? = null,
    val isLoading: Boolean = false,
    val errorText: String? = null,
    val lastBadge: String? = null,
    val recentNotes: List<StudioTurnNote> = emptyList()
)

private val QuickStudioChips = listOf(
    "Plan my salary",
    "Next month income",
    "Move 1000 to savings",
    "What did I spend?"
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun MoneyStudioHomeCard(
    state: MoneyStudioUiState,
    currencySymbol: String,
    showTokenBadge: Boolean,
    onSendPrompt: (String) -> Unit,
    onSelectVisualMode: (PlanVisualMode) -> Unit,
    onApplyPlan: (Long) -> Unit,
    onDeletePlan: (Long) -> Unit,
    onDismissProactivePrompt: () -> Unit,
    onOpenFullChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember { mutableStateOf("") }
    val colors = MaterialTheme.colorScheme
    val planData = state.activePlan

    Surface(
        shape = RoundedCornerShape(CornerExtraLargeDp),
        color = colors.surfaceContainerLowest,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(FinFlowSpacing.cardPaddingLarge),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(ExpressiveBadgeScallop)
                        .background(colors.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Money Studio",
                        style = FinFlowEmphasizedType.titleMedium,
                        color = colors.onSurface
                    )
                    Text(
                        text = planData?.plan?.title ?: "Interactive plans, charts & replies",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (showTokenBadge && !state.lastBadge.isNullOrBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryContainer
                    ) {
                        Text(
                            text = state.lastBadge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.onPrimaryContainer,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Proactive allocation / check-in prompt banner
            if (!state.proactivePromptText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = state.proactivePromptText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onDismissProactivePrompt,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("Later", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Interactive visual plan canvas
            if (planData != null && planData.items.isNotEmpty()) {
                // View mode selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val modes = listOf(
                        PlanVisualMode.PIE to Icons.Rounded.PieChart,
                        PlanVisualMode.BAR to Icons.Rounded.BarChart,
                        PlanVisualMode.TABLE to Icons.Rounded.TableChart,
                        PlanVisualMode.REPLY to Icons.Rounded.ChatBubbleOutline
                    )
                    modes.forEach { (mode, icon) ->
                        val selected = state.selectedVisualMode == mode
                        Surface(
                            shape = if (selected) CircleShape else RoundedCornerShape(12.dp),
                            color = if (selected) colors.primary else colors.surfaceContainerLow,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 38.dp)
                                .clip(if (selected) CircleShape else RoundedCornerShape(12.dp))
                                .clickable { onSelectVisualMode(mode) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = mode.label,
                                    tint = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                AnimatedContent(
                    targetState = state.selectedVisualMode,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "money_studio_visual_mode"
                ) { mode ->
                    when (mode) {
                        PlanVisualMode.PIE -> PlanPieChartView(planData, currencySymbol)
                        PlanVisualMode.BAR -> PlanBarChartView(planData, currencySymbol)
                        PlanVisualMode.TABLE -> PlanTableView(planData, currencySymbol)
                        PlanVisualMode.REPLY -> PlanNotesView(planData, state.recentNotes)
                    }
                }

                // Plan action bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { onApplyPlan(planData.plan.id) },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (planData.plan.isApplied) "Re-apply Plan" else "Apply to Budgets",
                            maxLines = 1
                        )
                    }
                    IconButton(onClick = { onDeletePlan(planData.plan.id) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete plan",
                            tint = colors.error
                        )
                    }
                }
            } else if (state.recentNotes.isNotEmpty()) {
                PlanNotesView(null, state.recentNotes)
            }

            // Quick suggestion chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QuickStudioChips.forEach { chip ->
                    Surface(
                        shape = CircleShape,
                        color = colors.surfaceContainerLow,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(enabled = !state.isLoading) { onSendPrompt(chip) }
                    ) {
                        Text(
                            text = chip,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Error display
            if (!state.errorText.isNullOrBlank()) {
                Text(
                    text = state.errorText,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error
                )
            }

            // Multi-turn inline reply bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = {
                        Text(
                            text = if (planData != null) {
                                "Reply to adjust plan..."
                            } else {
                                "Ask for a plan or log spending..."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.outlineVariant
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            val clean = draft.trim()
                            if (clean.isNotEmpty() && !state.isLoading) {
                                onSendPrompt(clean)
                                draft = ""
                            }
                        }
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilledIconButton(
                    onClick = {
                        val clean = draft.trim()
                        if (clean.isNotEmpty() && !state.isLoading) {
                            onSendPrompt(clean)
                            draft = ""
                        }
                    },
                    enabled = !state.isLoading && draft.isNotBlank(),
                    modifier = Modifier.size(48.dp)
                ) {
                    if (state.isLoading) {
                        LoadingIndicator(modifier = Modifier.size(22.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = "Send to Money Studio"
                        )
                    }
                }
            }

            // Footer link to casual chat
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onOpenFullChat,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Open Casual Chat", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun PlanPieChartView(
    planData: ExpensePlanWithActuals,
    currencySymbol: String
) {
    val total = planData.totalPlanned.coerceAtLeast(1.0)
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(124.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(116.dp)) {
                val stroke = 20.dp.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                var startAngle = -90f
                planData.items.forEach { entry ->
                    val sweep = ((entry.item.plannedAmount / total) * 360.0).toFloat()
                    drawArc(
                        color = Color(entry.item.colorHex),
                        startAngle = startAngle,
                        sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Butt)
                    )
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "TOTAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = Formatters.formatMoney(planData.totalPlanned, currencySymbol),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.onSurface,
                    maxLines = 1
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            planData.items.take(5).forEach { entry ->
                val pct = ((entry.item.plannedAmount / total) * 100.0).toInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(entry.item.colorHex))
                    )
                    Text(
                        text = entry.item.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanBarChartView(
    planData: ExpensePlanWithActuals,
    currencySymbol: String
) {
    val colors = MaterialTheme.colorScheme
    val financeColors = LocalFinanceColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        planData.items.forEach { entry ->
            val progress = entry.progressFraction.coerceIn(0f, 1f)
            val barColor = when {
                entry.isOverBudget -> colors.error
                progress >= 0.8f -> financeColors.warning
                else -> colors.primary
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = entry.item.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${Formatters.formatMoney(entry.actualAmount, currencySymbol)} / ${Formatters.formatMoney(entry.item.plannedAmount, currencySymbol)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = if (entry.isOverBudget) colors.error else colors.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceContainerHigh)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = progress.coerceAtLeast(if (entry.actualAmount > 0.0) 0.04f else 0f))
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(barColor)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanTableView(
    planData: ExpensePlanWithActuals,
    currencySymbol: String
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceContainerLow)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text("ITEM", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(1.4f))
            Text("PLAN", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = colors.onSurfaceVariant, modifier = Modifier.weight(0.9f))
            Text("ACTUAL", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = colors.onSurfaceVariant, modifier = Modifier.weight(0.9f))
            Text("LEFT", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = colors.onSurfaceVariant, modifier = Modifier.weight(0.9f))
        }
        HorizontalDivider(color = colors.outlineVariant)
        planData.items.forEach { entry ->
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.item.label,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1.4f)
                )
                Text(
                    text = Formatters.formatMoney(entry.item.plannedAmount, currencySymbol),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                    maxLines = 1,
                    modifier = Modifier.weight(0.9f)
                )
                Text(
                    text = Formatters.formatMoney(entry.actualAmount, currencySymbol),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                    maxLines = 1,
                    modifier = Modifier.weight(0.9f)
                )
                Text(
                    text = Formatters.formatMoney(entry.remainingAmount, currencySymbol),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (entry.isOverBudget) colors.error else colors.onSurface,
                    maxLines = 1,
                    modifier = Modifier.weight(0.9f)
                )
            }
        }
    }
}

@Composable
private fun PlanNotesView(
    planData: ExpensePlanWithActuals?,
    recentNotes: List<StudioTurnNote>
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (planData != null && planData.plan.aiRationale.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = planData.plan.aiRationale,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurface,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
        recentNotes.takeLast(3).forEach { note ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (note.isUser) colors.secondaryContainer else colors.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (note.isUser) "You" else "FinFlow Studio",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = note.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface
                    )
                }
            }
        }
    }
}
