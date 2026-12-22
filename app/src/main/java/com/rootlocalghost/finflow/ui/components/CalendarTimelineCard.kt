package com.rootlocalghost.finflow.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.domain.model.RecurringBillWithCategory
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.model.TransactionWithCategory
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeShape
import com.rootlocalghost.finflow.ui.theme.CornerFullShape
import com.rootlocalghost.finflow.ui.theme.CornerMediumShape
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import com.rootlocalghost.finflow.ui.theme.FinFlowSpacing
import com.rootlocalghost.finflow.ui.theme.LocalFinanceColors
import com.rootlocalghost.finflow.ui.theme.LocalNumericFontFamily
import com.rootlocalghost.finflow.ui.viewmodel.YearMonthSelection
import java.util.Calendar
import java.util.Locale

private data class DayMarkerSummary(
    val hasExpense: Boolean = false,
    val hasIncome: Boolean = false,
    val hasSavings: Boolean = false,
    val billsDue: List<RecurringBillWithCategory> = emptyList(),
    val netDayDelta: Double = 0.0
)

/**
 * Interactive Material 3 Expressive monthly calendar & recurring-bill timeline.
 *
 * Displays daily transaction activity dots (income, expense, savings) alongside
 * recurring bill due-date markers. Tapping a day filters or highlights that day's activity.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CalendarTimelineCard(
    selectedMonth: YearMonthSelection,
    transactions: List<TransactionWithCategory>,
    recurringBills: List<RecurringBillWithCategory>,
    selectedDayOfMonth: Int?,
    onSelectDay: (Int?) -> Unit,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current
    val numericFont = LocalNumericFontFamily.current
    val motionScheme = MaterialTheme.motionScheme
    val fastEffectsSpec = motionScheme.fastEffectsSpec<Color>()
    val sizeSpatialSpec = motionScheme.defaultSpatialSpec<IntSize>()

    val calendarInfo = remember(selectedMonth) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedMonth.year)
            set(Calendar.MONTH, selectedMonth.month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val firstDayOffset = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY // 0..6
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val now = Calendar.getInstance()
        val todayInMonth = if (now.get(Calendar.YEAR) == selectedMonth.year &&
            now.get(Calendar.MONTH) == selectedMonth.month
        ) now.get(Calendar.DAY_OF_MONTH) else null
        Triple(firstDayOffset, daysInMonth, todayInMonth)
    }

    val (firstDayOffset, daysInMonth, todayInMonth) = calendarInfo

    val dayMarkers = remember(selectedMonth, transactions, recurringBills, daysInMonth) {
        val map = mutableMapOf<Int, DayMarkerSummary>()
        val cal = Calendar.getInstance()
        transactions.forEach { item ->
            cal.timeInMillis = item.transaction.timestamp
            if (cal.get(Calendar.YEAR) == selectedMonth.year &&
                cal.get(Calendar.MONTH) == selectedMonth.month
            ) {
                val day = cal.get(Calendar.DAY_OF_MONTH)
                val prev = map[day] ?: DayMarkerSummary()
                map[day] = when (item.transaction.type) {
                    TransactionType.EXPENSE -> prev.copy(
                        hasExpense = true,
                        netDayDelta = prev.netDayDelta - item.transaction.amount
                    )
                    TransactionType.INCOME -> prev.copy(
                        hasIncome = true,
                        netDayDelta = prev.netDayDelta + item.transaction.amount
                    )
                    TransactionType.SAVINGS -> prev.copy(hasSavings = true)
                }
            }
        }
        recurringBills.filter { it.bill.isActive }.forEach { billItem ->
            val clampedDay = billItem.bill.dueDayOfMonth.coerceIn(1, daysInMonth)
            val prev = map[clampedDay] ?: DayMarkerSummary()
            map[clampedDay] = prev.copy(billsDue = prev.billsDue + billItem)
        }
        map
    }

    val selectedYearMonthKey = remember(selectedMonth) {
        String.format(Locale.US, "%04d-%02d", selectedMonth.year, selectedMonth.month + 1)
    }

    val weekdayLabels = listOf("S", "M", "T", "W", "T", "F", "S")
    val totalCells = firstDayOffset + daysInMonth
    val weekRows = (totalCells + 6) / 7

    Surface(
        shape = CornerExtraLargeShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
            .fillMaxWidth()
            .testTag("calendar_timeline_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FinFlowSpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.md)
        ) {
            // Legend & Clear button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(FinFlowSpacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(color = financeColors.income, label = "Income")
                    LegendDot(color = financeColors.expense, label = "Spend")
                    LegendDot(color = financeColors.warning, label = "Bill Due")
                }
                if (selectedDayOfMonth != null) {
                    Surface(
                        onClick = { onSelectDay(null) },
                        shape = CornerFullShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "All Days",
                            style = FinFlowEmphasizedType.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Weekday header
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdayLabels.forEach { day ->
                    Text(
                        text = day,
                        style = FinFlowEmphasizedType.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Calendar Grid
            Column(verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.xs)) {
                for (row in 0 until weekRows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(FinFlowSpacing.xs)
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNum = cellIndex - firstDayOffset + 1
                            if (dayNum in 1..daysInMonth) {
                                val marker = dayMarkers[dayNum]
                                val isSelected = selectedDayOfMonth == dayNum
                                val isToday = todayInMonth == dayNum
                                val bgColor by animateColorAsState(
                                    targetValue = when {
                                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                                        isToday -> MaterialTheme.colorScheme.surfaceContainerHigh
                                        else -> Color.Transparent
                                    },
                                    animationSpec = fastEffectsSpec,
                                    label = "cal_day_bg_$dayNum"
                                )
                                val textColor by animateColorAsState(
                                    targetValue = when {
                                        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                        isToday -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    animationSpec = fastEffectsSpec,
                                    label = "cal_day_fg_$dayNum"
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = FinFlowSpacing.minTouchTarget)
                                        .clip(CornerMediumShape)
                                        .background(bgColor)
                                        .then(
                                            if (isToday && !isSelected) {
                                                Modifier.border(
                                                    width = 1.dp,
                                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                                    shape = CornerMediumShape
                                                )
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable {
                                            onSelectDay(if (isSelected) null else dayNum)
                                        }
                                        .semantics {
                                            selected = isSelected
                                            role = Role.Tab
                                            contentDescription = "Day $dayNum"
                                        }
                                        .testTag("calendar_day_$dayNum"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            style = if (isSelected || isToday) {
                                                FinFlowEmphasizedType.labelMedium
                                            } else {
                                                MaterialTheme.typography.labelMedium
                                            },
                                            color = textColor
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.height(6.dp)
                                        ) {
                                            if (marker?.hasIncome == true) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(financeColors.income)
                                                )
                                            }
                                            if (marker?.hasExpense == true) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(financeColors.expense)
                                                )
                                            }
                                            if (marker != null && marker.billsDue.isNotEmpty()) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(financeColors.warning)
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(FinFlowSpacing.minTouchTarget)
                                )
                            }
                        }
                    }
                }
            }

            // Selected Day Bills Timeline Strip
            val selectedMarker = selectedDayOfMonth?.let { dayMarkers[it] }
            AnimatedVisibility(
                visible = selectedMarker != null && selectedMarker.billsDue.isNotEmpty(),
                enter = expandVertically(animationSpec = sizeSpatialSpec) + fadeIn(),
                exit = shrinkVertically(animationSpec = sizeSpatialSpec) + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.sm)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "Bills Due on Day $selectedDayOfMonth",
                        style = FinFlowEmphasizedType.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    selectedMarker?.billsDue?.forEach { billItem ->
                        val isPaid = billItem.bill.lastLoggedYearMonth == selectedYearMonthKey
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(FinFlowSpacing.sm),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EventRepeat,
                                    contentDescription = null,
                                    tint = if (isPaid) financeColors.income else financeColors.warning,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = billItem.bill.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(FinFlowSpacing.sm)
                            ) {
                                Text(
                                    text = Formatters.formatMoney(billItem.bill.amount, currencySymbol),
                                    style = FinFlowEmphasizedType.labelMedium.copy(fontFamily = numericFont),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = CornerFullShape,
                                    color = if (isPaid) financeColors.incomeContainer else MaterialTheme.colorScheme.tertiaryContainer
                                ) {
                                    Text(
                                        text = if (isPaid) "Logged" else "Due",
                                        style = FinFlowEmphasizedType.labelSmall,
                                        color = if (isPaid) financeColors.onIncomeContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
