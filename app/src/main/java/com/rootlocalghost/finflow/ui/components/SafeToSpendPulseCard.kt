package com.rootlocalghost.finflow.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.domain.model.MonthSummary
import com.rootlocalghost.finflow.domain.model.RecurringBillWithCategory
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeShape
import com.rootlocalghost.finflow.ui.theme.CornerFullShape
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import com.rootlocalghost.finflow.ui.theme.FinFlowSpacing
import com.rootlocalghost.finflow.ui.theme.LocalFinanceColors
import com.rootlocalghost.finflow.ui.theme.LocalNumericFontFamily
import com.rootlocalghost.finflow.ui.viewmodel.YearMonthSelection
import java.util.Calendar
import java.util.Locale
import kotlin.math.max

private enum class PaceStatus(
    val label: String,
    val icon: ImageVector
) {
    AHEAD("Ahead of Pace", Icons.AutoMirrored.Rounded.TrendingDown),
    ON_TRACK("On Pace", Icons.Rounded.Speed),
    TIGHT("Tight Pace", Icons.AutoMirrored.Rounded.TrendingUp),
    OVER("Over Budget", Icons.Rounded.WarningAmber)
}

/**
 * Material 3 Expressive "Safe-to-Spend & Monthly Pace" pulse card.
 *
 * Calculates daily discretionary allowance for the remaining days of the selected month,
 * compares spending velocity against elapsed calendar days, and expands on tap to reveal
 * upcoming unpaid bills and daily budget breakdown.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SafeToSpendPulseCard(
    selectedMonth: YearMonthSelection,
    monthSummary: MonthSummary,
    recurringBills: List<RecurringBillWithCategory>,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current
    val numericFont = LocalNumericFontFamily.current
    val motionScheme = MaterialTheme.motionScheme
    val sizeSpatialSpec = motionScheme.defaultSpatialSpec<IntSize>()
    val floatSpatialSpec = motionScheme.defaultSpatialSpec<Float>()
    val fastEffectsSpec = motionScheme.fastEffectsSpec<Color>()

    var expanded by rememberSaveable { mutableStateOf(false) }

    val paceMetrics = remember(selectedMonth, monthSummary, recurringBills) {
        val now = Calendar.getInstance()
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedMonth.year)
            set(Calendar.MONTH, selectedMonth.month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val totalDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
        val isCurrentMonth = now.get(Calendar.YEAR) == selectedMonth.year &&
            now.get(Calendar.MONTH) == selectedMonth.month
        val isPastMonth = selectedMonth.year < now.get(Calendar.YEAR) ||
            (selectedMonth.year == now.get(Calendar.YEAR) && selectedMonth.month < now.get(Calendar.MONTH))

        val elapsedDays = when {
            isCurrentMonth -> now.get(Calendar.DAY_OF_MONTH).coerceIn(1, totalDays)
            isPastMonth -> totalDays
            else -> 1
        }
        val remainingDays = when {
            isCurrentMonth -> (totalDays - elapsedDays + 1).coerceAtLeast(1)
            isPastMonth -> 1
            else -> totalDays
        }

        val selectedYearMonthKey = String.format(
            Locale.US,
            "%04d-%02d",
            selectedMonth.year,
            selectedMonth.month + 1
        )
        val unpaidBillsTotal = recurringBills
            .filter { it.bill.isActive && it.bill.lastLoggedYearMonth != selectedYearMonthKey }
            .sumOf { it.bill.amount }

        val availablePool = monthSummary.netBalance - unpaidBillsTotal
        val dailySafe = if (isPastMonth) availablePool else availablePool / remainingDays

        val spendableBase = max(
            monthSummary.totalIncome + monthSummary.openingBalance + monthSummary.balanceAdjustments - monthSummary.totalSavings,
            monthSummary.totalExpense
        ).coerceAtLeast(1.0)

        val spendRatio = (monthSummary.totalExpense / spendableBase).toFloat().coerceIn(0f, 1.25f)
        val timeRatio = (elapsedDays.toFloat() / totalDays.toFloat()).coerceIn(0.05f, 1f)

        val status = when {
            availablePool < 0.0 -> PaceStatus.OVER
            spendRatio > timeRatio + 0.15f -> PaceStatus.TIGHT
            spendRatio < timeRatio - 0.10f -> PaceStatus.AHEAD
            else -> PaceStatus.ON_TRACK
        }

        Triple(
            Triple(dailySafe, unpaidBillsTotal, remainingDays),
            Triple(elapsedDays, totalDays, spendRatio.coerceIn(0f, 1f)),
            Pair(timeRatio, status)
        )
    }

    val (dailySafe, unpaidBillsTotal, remainingDays) = paceMetrics.first
    val (elapsedDays, totalDays, spendProgress) = paceMetrics.second
    val (timeProgress, status) = paceMetrics.third

    val statusColor by animateColorAsState(
        targetValue = when (status) {
            PaceStatus.AHEAD, PaceStatus.ON_TRACK -> financeColors.income
            PaceStatus.TIGHT -> financeColors.warning
            PaceStatus.OVER -> financeColors.expense
        },
        animationSpec = fastEffectsSpec,
        label = "pulse_status_color"
    )
    val statusContainer by animateColorAsState(
        targetValue = when (status) {
            PaceStatus.AHEAD, PaceStatus.ON_TRACK -> financeColors.incomeContainer
            PaceStatus.TIGHT -> MaterialTheme.colorScheme.tertiaryContainer
            PaceStatus.OVER -> financeColors.expenseContainer
        },
        animationSpec = fastEffectsSpec,
        label = "pulse_status_container"
    )
    val statusOnContainer by animateColorAsState(
        targetValue = when (status) {
            PaceStatus.AHEAD, PaceStatus.ON_TRACK -> financeColors.onIncomeContainer
            PaceStatus.TIGHT -> MaterialTheme.colorScheme.onTertiaryContainer
            PaceStatus.OVER -> financeColors.onExpenseContainer
        },
        animationSpec = fastEffectsSpec,
        label = "pulse_status_on_container"
    )

    val animatedSpendProgress by animateFloatAsState(
        targetValue = spendProgress,
        animationSpec = floatSpatialSpec,
        label = "pulse_spend_progress"
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = floatSpatialSpec,
        label = "pulse_chevron_rotation"
    )

    val dailyFormatted = Formatters.formatMoney(dailySafe.coerceAtLeast(0.0), currencySymbol)

    Surface(
        shape = CornerExtraLargeShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = sizeSpatialSpec)
            .clip(CornerExtraLargeShape)
            .clickable(
                role = Role.Button,
                onClickLabel = if (expanded) "Collapse daily pace details" else "Expand daily pace details"
            ) { expanded = !expanded }
            .semantics {
                contentDescription = "Safe to spend $dailyFormatted per day, ${status.label}"
            }
            .testTag("safe_to_spend_pulse_card")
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
                            .size(42.dp)
                            .clip(ExpressiveBadgeScallop)
                            .background(statusContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = status.icon,
                            contentDescription = null,
                            tint = statusOnContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Daily Safe-to-Spend",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (dailySafe < 0.0) "-${Formatters.formatMoney(-dailySafe, currencySymbol)}" else dailyFormatted,
                                style = FinFlowEmphasizedType.headlineSmall.copy(fontFamily = numericFont),
                                color = if (dailySafe < 0.0) financeColors.expense else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "/ day",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(FinFlowSpacing.xs)
                ) {
                    Surface(
                        shape = CornerFullShape,
                        color = statusContainer
                    ) {
                        Text(
                            text = status.label,
                            style = FinFlowEmphasizedType.labelSmall,
                            color = statusOnContainer,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .heightIn(min = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = if (expanded) "Collapse" else "Expand",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.graphicsLayer { rotationZ = chevronRotation }
                        )
                    }
                }
            }

            // Dual-indicator pace bar: fill = spent ratio, tick = month elapsed ratio
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CornerFullShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedSpendProgress.coerceIn(0.02f, 1f))
                            .clip(CornerFullShape)
                            .background(statusColor)
                    )
                    // Elapsed month marker
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(timeProgress.coerceIn(0.04f, 0.98f))
                            .fillMaxHeight(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Day $elapsedDays of $totalDays",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$remainingDays ${if (remainingDays == 1) "day" else "days"} left",
                        style = FinFlowEmphasizedType.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = sizeSpatialSpec) + fadeIn(),
                exit = shrinkVertically(animationSpec = sizeSpatialSpec) + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.sm)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    PulseBreakdownRow(
                        label = "Current Net Balance",
                        value = Formatters.formatMoney(monthSummary.netBalance, currencySymbol),
                        numericFont = numericFont
                    )
                    PulseBreakdownRow(
                        label = "Pending Recurring Bills",
                        value = if (unpaidBillsTotal > 0.0) "-${Formatters.formatMoney(unpaidBillsTotal, currencySymbol)}" else Formatters.formatMoney(0.0, currencySymbol),
                        numericFont = numericFont,
                        valueColor = if (unpaidBillsTotal > 0.0) financeColors.warning else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    PulseBreakdownRow(
                        label = "Remaining Discretionary Pool",
                        value = Formatters.formatMoney(monthSummary.netBalance - unpaidBillsTotal, currencySymbol),
                        numericFont = numericFont,
                        valueColor = if ((monthSummary.netBalance - unpaidBillsTotal) >= 0.0) financeColors.income else financeColors.expense
                    )
                }
            }
        }
    }
}

@Composable
private fun PulseBreakdownRow(
    label: String,
    value: String,
    numericFont: androidx.compose.ui.text.font.FontFamily,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = FinFlowEmphasizedType.labelLarge.copy(fontFamily = numericFont),
            color = valueColor
        )
    }
}
