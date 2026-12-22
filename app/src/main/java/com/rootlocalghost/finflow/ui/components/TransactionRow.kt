package com.rootlocalghost.finflow.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.model.TransactionWithCategory
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.ui.theme.CornerFullShape
import com.rootlocalghost.finflow.ui.theme.CornerLargeIncreasedDp
import com.rootlocalghost.finflow.ui.theme.CornerLargeIncreasedShape
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import com.rootlocalghost.finflow.ui.theme.FinFlowSpacing
import com.rootlocalghost.finflow.ui.theme.LocalFinanceColors
import com.rootlocalghost.finflow.ui.theme.LocalNumericFontFamily
import com.rootlocalghost.finflow.ui.theme.innerCornerShape
import com.rootlocalghost.finflow.ui.theme.resolvedAccentColor
import com.rootlocalghost.finflow.ui.viewmodel.YearMonthSelection

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MonthSelectorBar(
    selectedMonth: YearMonthSelection,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpCurrentMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CornerFullShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPreviousMonth,
                modifier = Modifier.testTag("previous_month_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Previous month",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .heightIn(min = FinFlowSpacing.minTouchTarget)
                    .clip(CornerFullShape)
                    .clickable(onClick = onJumpCurrentMonth)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("current_month_label")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                AnimatedContent(
                    targetState = Formatters.formatMonthYear(selectedMonth.year, selectedMonth.month),
                    transitionSpec = { fadeIn(animationSpec = effectsSpec) togetherWith fadeOut(animationSpec = effectsSpec) },
                    label = "month_label_transition"
                ) { label ->
                    Text(
                        text = label,
                        style = FinFlowEmphasizedType.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            IconButton(
                onClick = onNextMonth,
                modifier = Modifier.testTag("next_month_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Next month",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun TransactionRowCard(
    item: TransactionWithCategory,
    currencySymbol: String,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current
    val numericFont = LocalNumericFontFamily.current
    val catColor = item.category.resolvedAccentColor()

    val amountColor = when (item.transaction.type) {
        TransactionType.INCOME -> financeColors.income
        TransactionType.EXPENSE -> financeColors.expense
        TransactionType.SAVINGS -> financeColors.savings
    }
    val signedAmount = when (item.transaction.type) {
        TransactionType.INCOME -> "+${Formatters.formatMoney(item.transaction.amount, currencySymbol)}"
        TransactionType.EXPENSE -> "-${Formatters.formatMoney(item.transaction.amount, currencySymbol)}"
        TransactionType.SAVINGS -> Formatters.formatMoney(item.transaction.amount, currencySymbol)
    }

    val rowPadding = FinFlowSpacing.md
    val iconShape = innerCornerShape(CornerLargeIncreasedDp, rowPadding)

    Surface(
        onClick = onClick,
        shape = CornerLargeIncreasedShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
            .fillMaxWidth()
            .testTag("transaction_item_${item.transaction.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = rowPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(iconShape)
                    .background(catColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = CategoryIconMapper.iconFor(item.category.iconKey),
                    contentDescription = item.category.name,
                    tint = catColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.category.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = buildString {
                    if (item.transaction.note.isNotBlank()) {
                        append(item.transaction.note)
                        append(" · ")
                    }
                    if (item.transaction.originalCurrencyCode != null && item.transaction.originalAmount != null) {
                        append("${item.transaction.originalCurrencyCode} ${Formatters.formatMoney(item.transaction.originalAmount, "").trim()}")
                        append(" · ")
                    }
                    append(Formatters.formatTimeChip(item.transaction.timestamp))
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = signedAmount,
                    style = FinFlowEmphasizedType.titleMedium.copy(
                        fontFamily = numericFont
                    ),
                    color = amountColor
                )
                Text(
                    text = if (item.transaction.refundOfTransactionId != null) {
                        "Refund"
                    } else {
                        item.transaction.type.label
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (onDelete != null) {
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_transaction_${item.transaction.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete transaction",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
