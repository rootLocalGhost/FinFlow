package com.rootlocalghost.finflow.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallSplit
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.domain.model.Transaction
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.model.TransactionWithCategory
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeIncreasedTopShape
import com.rootlocalghost.finflow.ui.theme.CornerFullShape
import com.rootlocalghost.finflow.ui.theme.CornerLargeIncreasedShape
import com.rootlocalghost.finflow.ui.theme.CornerLargeShape
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import com.rootlocalghost.finflow.ui.theme.FinFlowSpacing
import com.rootlocalghost.finflow.ui.theme.LocalFinanceColors
import com.rootlocalghost.finflow.ui.theme.LocalNumericFontFamily
import com.rootlocalghost.finflow.ui.theme.resolvedAccentColor
import java.util.Locale

/**
 * Material 3 Expressive Transaction Detail & Split Sheet.
 *
 * Displays transaction details, monthly share bar, and quick actions to Edit,
 * Delete, or Split the expense into an IOU owed by a friend.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TransactionDetailSplitSheet(
    item: TransactionWithCategory,
    monthTotalForType: Double,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onEdit: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit,
    onSplitAsDebt: (personName: String, splitAmount: Double, note: String) -> Unit,
    onRefundExpense: ((Transaction, Double, String) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financeColors = LocalFinanceColors.current
    val numericFont = LocalNumericFontFamily.current
    val sizeSpatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()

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
    val shareFraction = if (monthTotalForType > 0.0) {
        (item.transaction.amount / monthTotalForType).toFloat().coerceIn(0f, 1f)
    } else 0f

    var showSplitPanel by remember { mutableStateOf(false) }
    var showRefundPanel by remember { mutableStateOf(false) }
    var refundAmountText by remember(item.transaction.id) {
        mutableStateOf(String.format(Locale.US, "%.2f", item.transaction.amount))
    }
    var refundNote by remember { mutableStateOf("") }
    var splitPresetIndex by remember { mutableIntStateOf(0) } // 0 = 50/50, 1 = 1/3, 2 = Custom
    var friendName by remember { mutableStateOf("") }
    var customAmountText by remember(item.transaction.id) {
        mutableStateOf(String.format(Locale.US, "%.2f", item.transaction.amount / 2.0))
    }

    val splitAmount = when (splitPresetIndex) {
        0 -> item.transaction.amount / 2.0
        1 -> item.transaction.amount / 3.0
        else -> customAmountText.toDoubleOrNull() ?: 0.0
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = CornerExtraLargeIncreasedTopShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = sizeSpatialSpec)
                .padding(horizontal = FinFlowSpacing.xl)
                .navigationBarsPadding()
                .padding(bottom = FinFlowSpacing.xl)
                .testTag("transaction_detail_sheet"),
            verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.md)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FinFlowSpacing.md)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(ExpressiveBadgeScallop)
                        .background(catColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = CategoryIconMapper.iconFor(item.category.iconKey),
                        contentDescription = item.category.name,
                        tint = catColor,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.category.name,
                        style = FinFlowEmphasizedType.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${Formatters.formatDayHeader(item.transaction.timestamp)} · ${Formatters.formatTimeChip(item.transaction.timestamp)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = {
                        onDelete(item.transaction)
                        onDismiss()
                    },
                    modifier = Modifier.testTag("detail_delete_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete transaction",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Amount & Note
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = signedAmount,
                    style = FinFlowEmphasizedType.displaySmall.copy(fontFamily = numericFont),
                    color = amountColor
                )
                if (item.transaction.note.isNotBlank()) {
                    Text(
                        text = item.transaction.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Monthly Category/Type Share Bar
            if (monthTotalForType > 0.0) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Share of monthly ${item.transaction.type.label.lowercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(shareFraction * 100).toInt()}%",
                            style = FinFlowEmphasizedType.labelSmall.copy(fontFamily = numericFont),
                            color = amountColor
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CornerFullShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(shareFraction.coerceIn(0.03f, 1f))
                                .clip(CornerFullShape)
                                .background(catColor)
                        )
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FinFlowSpacing.sm)
            ) {
                FilledTonalButton(
                    onClick = {
                        onDismiss()
                        onEdit(item.transaction)
                    },
                    shape = CornerLargeIncreasedShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = FinFlowSpacing.minTouchTarget)
                        .testTag("detail_edit_button")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit", style = FinFlowEmphasizedType.labelLarge)
                }

                if (item.transaction.type == TransactionType.EXPENSE) {
                    ExpressiveButton(
                        onClick = {
                            showSplitPanel = !showSplitPanel
                            if (showSplitPanel) showRefundPanel = false
                        },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("detail_split_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.CallSplit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Split", style = FinFlowEmphasizedType.labelLarge)
                    }
                    if (onRefundExpense != null) {
                        ExpressiveTonalButton(
                            onClick = {
                                showRefundPanel = !showRefundPanel
                                if (showRefundPanel) showSplitPanel = false
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag("detail_refund_button")
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Refund", style = FinFlowEmphasizedType.labelLarge)
                        }
                    }
                }
            }

            // Inline Refund Panel
            AnimatedVisibility(
                visible = showRefundPanel && onRefundExpense != null,
                enter = expandVertically(animationSpec = sizeSpatialSpec) + fadeIn(),
                exit = shrinkVertically(animationSpec = sizeSpatialSpec) + fadeOut()
            ) {
                val parsedRefund = refundAmountText.toDoubleOrNull() ?: 0.0
                Column(verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.md)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "Record Refund / Reimbursement",
                        style = FinFlowEmphasizedType.titleSmall
                    )
                    OutlinedTextField(
                        value = refundAmountText,
                        onValueChange = { refundAmountText = it },
                        label = { Text("Refund amount ($currencySymbol)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = CornerLargeShape,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = refundNote,
                        onValueChange = { refundNote = it },
                        label = { Text("Note (optional)") },
                        singleLine = true,
                        shape = CornerLargeShape,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ExpressiveButton(
                        onClick = {
                            onRefundExpense?.invoke(item.transaction, parsedRefund, refundNote)
                            onDismiss()
                        },
                        enabled = parsedRefund > 0.0 && parsedRefund <= item.transaction.amount + 0.005,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confirm_refund_button")
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Refund", style = FinFlowEmphasizedType.labelLarge)
                    }
                }
            }

            // Inline Split Panel
            AnimatedVisibility(
                visible = showSplitPanel,
                enter = expandVertically(animationSpec = sizeSpatialSpec) + fadeIn(),
                exit = shrinkVertically(animationSpec = sizeSpatialSpec) + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.md)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "Split & Create IOU",
                        style = FinFlowEmphasizedType.titleSmall
                    )

                    ExpressiveConnectedButtonGroup(
                        options = listOf("50 / 50", "3-Way", "Custom"),
                        selectedIndex = splitPresetIndex,
                        onSelect = { splitPresetIndex = it },
                        tagPrefix = "split_preset"
                    )

                    OutlinedTextField(
                        value = friendName,
                        onValueChange = { if (it.length <= 40) friendName = it },
                        label = { Text("Friend's name") },
                        placeholder = { Text("e.g. Alex, Sam") },
                        singleLine = true,
                        shape = CornerLargeShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("split_friend_input")
                    )

                    if (splitPresetIndex == 2) {
                        OutlinedTextField(
                            value = customAmountText,
                            onValueChange = { raw ->
                                if (raw.all { it.isDigit() || it == '.' } && raw.count { it == '.' } <= 1) {
                                    customAmountText = raw.take(12)
                                }
                            },
                            label = { Text("Their share ($currencySymbol)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = CornerLargeShape,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Button(
                        onClick = {
                            val note = buildString {
                                append("Split: ${item.category.name}")
                                if (item.transaction.note.isNotBlank()) {
                                    append(" (${item.transaction.note})")
                                }
                            }
                            onSplitAsDebt(friendName.trim(), splitAmount, note)
                            onDismiss()
                        },
                        enabled = friendName.trim().isNotEmpty() && splitAmount > 0.0,
                        shape = CornerLargeIncreasedShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("confirm_split_iou_button")
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add ${Formatters.formatMoney(splitAmount, currencySymbol)} IOU",
                            style = FinFlowEmphasizedType.labelLarge
                        )
                    }
                }
            }
        }
    }
}
