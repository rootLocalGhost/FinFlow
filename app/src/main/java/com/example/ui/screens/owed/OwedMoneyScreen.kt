package com.example.ui.screens.owed

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.DebtDirection
import com.example.domain.model.DebtOwed
import com.example.domain.model.DebtPayment
import com.example.domain.util.CalculatorEngine
import com.example.domain.util.Formatters
import com.example.ui.components.ExpressiveAnimatedCardSurface
import com.example.ui.components.ExpressiveConnectedButtonGroup
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.LocalNumericFontFamily

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OwedMoneyScreen(
    debts: List<DebtOwed>,
    debtPaymentsByDebtId: Map<Long, List<DebtPayment>>,
    totalOwedToMe: Double,
    totalIOweOthers: Double,
    currencySymbol: String,
    onSaveDebt: (
        id: Long,
        personName: String,
        totalAmount: Double,
        paidAmount: Double,
        direction: DebtDirection,
        note: String,
        dueDate: Long?
    ) -> Unit,
    onRecordPayment: (DebtOwed, Double, String) -> Unit,
    onReopenDebt: (DebtOwed) -> Unit,
    onDeleteDebt: (DebtOwed) -> Unit,
    modifier: Modifier = Modifier
) {
    val numericFont = LocalNumericFontFamily.current
    val financeColors = LocalFinanceColors.current
    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0 = Owed to Me, 1 = I Owe, 2 = Settled
    var showAddEditSheet by remember { mutableStateOf(false) }
    var editingDebt by remember { mutableStateOf<DebtOwed?>(null) }
    var payingDebt by remember { mutableStateOf<DebtOwed?>(null) }

    val owedToMeList = remember(debts) {
        debts.filter { !it.isSettled && it.direction == DebtDirection.OWED_BY_OTHERS }
    }
    val iOweList = remember(debts) {
        debts.filter { !it.isSettled && it.direction == DebtDirection.OWED_TO_OTHERS }
    }
    val settledDebts = remember(debts) { debts.filter { it.isSettled } }

    val displayed = when (selectedTabIndex) {
        0 -> owedToMeList
        1 -> iOweList
        else -> settledDebts
    }
    val netBalance = totalOwedToMe - totalIOweOthers

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("owed_money_screen"),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = 124.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Debts & IOUs",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Track partial payments, repayment history & receivables",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Single Expressive Animated Hero Card
            item {
                ExpressiveAnimatedCardSurface(
                    shape = RoundedCornerShape(28.dp),
                    gradientColors = listOf(
                        MaterialTheme.colorScheme.tertiary,
                        MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("owed_hero_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Net Debt Position",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                val totalActive = owedToMeList.size + iOweList.size
                                Text(
                                    text = "$totalActive active",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        val formattedNet = when {
                            netBalance > 0.0 -> "+${Formatters.formatMoney(netBalance, currencySymbol, true)}"
                            netBalance < 0.0 -> "-${Formatters.formatMoney(-netBalance, currencySymbol, true)}"
                            else -> Formatters.formatMoney(0.0, currencySymbol, true)
                        }
                        Text(
                            text = formattedNet,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = numericFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("total_owed_amount_text")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Optical nested radius: 28dp outer - 20dp padding = 8dp (12dp on M3 scale)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text(
                                        text = "Owed to Me",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = Formatters.formatCompactMoney(totalOwedToMe, currencySymbol),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = numericFont,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text(
                                        text = "I Owe",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = Formatters.formatCompactMoney(totalIOweOthers, currencySymbol),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = numericFont,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                editingDebt = null
                                showAddEditSheet = true
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("add_person_owed_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Add Debt Record",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Expressive Connected ButtonGroup Filter
            item {
                ExpressiveConnectedButtonGroup(
                    options = listOf(
                        "Owed to Me (${owedToMeList.size})",
                        "I Owe (${iOweList.size})",
                        "Settled (${settledDebts.size})"
                    ),
                    selectedIndex = selectedTabIndex,
                    onSelect = { selectedTabIndex = it },
                    activeContainerColors = listOf(
                        financeColors.income,
                        financeColors.expense,
                        MaterialTheme.colorScheme.primary
                    ),
                    tagPrefix = "owed_filter"
                )
            }

            if (displayed.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Text(
                                text = when (selectedTabIndex) {
                                    0 -> "Nobody owes you right now"
                                    1 -> "You don't owe anyone right now"
                                    else -> "No settled records yet"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = when (selectedTabIndex) {
                                    0 -> "Tap \"Add Debt Record\" whenever someone borrows money or splits a bill with you."
                                    1 -> "Tap \"Add Debt Record\" and choose \"I Owe\" to track balances you need to repay."
                                    else -> "Completed repayments will appear here for your reference."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(displayed, key = { it.id }) { debt ->
                    val history = debtPaymentsByDebtId[debt.id].orEmpty()
                    DebtOwedItemCard(
                        debt = debt,
                        paymentHistory = history,
                        currencySymbol = currencySymbol,
                        onEdit = {
                            editingDebt = debt
                            showAddEditSheet = true
                        },
                        onRecordPayment = { payingDebt = debt },
                        onReopen = { onReopenDebt(debt) },
                        onDelete = { onDeleteDebt(debt) },
                        modifier = Modifier.animateItem(
                            fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                            placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                        )
                    )
                }
            }
        }
    }

    if (showAddEditSheet) {
        val defaultDirection = if (selectedTabIndex == 1) {
            DebtDirection.OWED_TO_OTHERS
        } else {
            DebtDirection.OWED_BY_OTHERS
        }
        AddEditDebtBottomSheet(
            editing = editingDebt,
            defaultDirection = defaultDirection,
            currencySymbol = currencySymbol,
            onDismiss = { showAddEditSheet = false },
            onSave = { name, total, paid, direction, note, dueDate ->
                onSaveDebt(
                    editingDebt?.id ?: 0L,
                    name,
                    total,
                    paid,
                    direction,
                    note,
                    dueDate
                )
                showAddEditSheet = false
            }
        )
    }

    payingDebt?.let { target ->
        RecordPaymentBottomSheet(
            debt = target,
            currencySymbol = currencySymbol,
            onDismiss = { payingDebt = null },
            onConfirm = { amount, note ->
                onRecordPayment(target, amount, note)
                payingDebt = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun DebtOwedItemCard(
    debt: DebtOwed,
    paymentHistory: List<DebtPayment>,
    currencySymbol: String,
    onEdit: () -> Unit,
    onRecordPayment: () -> Unit,
    onReopen: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val numericFont = LocalNumericFontFamily.current
    val financeColors = LocalFinanceColors.current
    val isReceivable = debt.direction == DebtDirection.OWED_BY_OTHERS
    val accentColor = if (isReceivable) financeColors.income else financeColors.expense
    val badgeBg = if (isReceivable) financeColors.incomeContainer else financeColors.expenseContainer
    val badgeFg = if (isReceivable) financeColors.onIncomeContainer else financeColors.onExpenseContainer

    var showHistory by remember { mutableStateOf(false) }

    val animatedProgress by animateFloatAsState(
        targetValue = debt.repaidFraction,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "debt_repaid_${debt.id}"
    )

    // Quiet tonal card: 24dp outer radius - 16dp padding = 8dp optical nested radius
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onEdit)
            .testTag("debt_card_${debt.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = debt.personName.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = debt.personName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = badgeBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isReceivable) {
                                        Icons.AutoMirrored.Rounded.CallReceived
                                    } else {
                                        Icons.AutoMirrored.Rounded.CallMade
                                    },
                                    contentDescription = null,
                                    tint = badgeFg,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (isReceivable) "Owes you" else "You owe",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badgeFg,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (debt.isSettled) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = financeColors.incomeContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = financeColors.onIncomeContainer,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Settled",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = financeColors.onIncomeContainer,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        } else if (debt.isOverdue()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Overdue",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    val meta = buildString {
                        if (debt.note.isNotBlank()) {
                            append(debt.note)
                        }
                        if (debt.dueDate != null) {
                            if (isNotEmpty()) append(" · ")
                            append("Due ${Formatters.formatDateChip(debt.dueDate)}")
                        }
                        if (isEmpty()) {
                            append("Added ${Formatters.formatDateChip(debt.createdAt)}")
                        }
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Formatters.formatMoney(
                            amount = if (debt.isSettled) debt.totalAmount else debt.remainingAmount,
                            symbol = currencySymbol
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = numericFont,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (debt.isSettled) financeColors.income else accentColor
                    )
                    Text(
                        text = if (debt.isSettled) "settled" else "remaining",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (debt.paidAmount > 0.0) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        color = if (debt.isSettled) financeColors.income else accentColor,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "${if (isReceivable) "Received" else "Repaid"} ${Formatters.formatMoney(debt.paidAmount, currencySymbol)} of ${Formatters.formatMoney(debt.totalAmount, currencySymbol)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!debt.isSettled) {
                    FilledTonalButton(
                        onClick = onRecordPayment,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("record_payment_${debt.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Record Payment", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    OutlinedButton(
                        onClick = onReopen,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reopen", style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (paymentHistory.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { showHistory = !showHistory },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${paymentHistory.size}")
                        Icon(
                            imageVector = if (showHistory) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle payment history",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("delete_debt_${debt.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete record",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(
                visible = showHistory && paymentHistory.isNotEmpty(),
                enter = expandVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) +
                    fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
                exit = shrinkVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) +
                    fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec())
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    paymentHistory.forEach { payment ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = Formatters.formatDateChip(payment.paidAt),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (payment.note.isNotBlank()) {
                                    Text(
                                        text = payment.note,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = Formatters.formatMoney(payment.amount, currencySymbol),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = numericFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = accentColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddEditDebtBottomSheet(
    editing: DebtOwed?,
    defaultDirection: DebtDirection,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        total: Double,
        paid: Double,
        direction: DebtDirection,
        note: String,
        dueDate: Long?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financeColors = LocalFinanceColors.current
    var direction by remember(editing, defaultDirection) {
        mutableStateOf(editing?.direction ?: defaultDirection)
    }
    var personName by remember(editing) { mutableStateOf(editing?.personName ?: "") }
    var amountText by remember(editing) {
        mutableStateOf(
            editing?.totalAmount?.let { CalculatorEngine.formatResult(it) } ?: ""
        )
    }
    var note by remember(editing) { mutableStateOf(editing?.note ?: "") }
    var dueDate by remember(editing) { mutableStateOf(editing?.dueDate) }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedTotal = amountText.toDoubleOrNull() ?: 0.0
    val isReceivable = direction == DebtDirection.OWED_BY_OTHERS

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
                .testTag("add_edit_debt_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = when {
                    editing != null -> "Edit Debt Record"
                    isReceivable -> "Who Owes You?"
                    else -> "Who Do You Owe?"
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            ExpressiveConnectedButtonGroup(
                options = listOf("Owed to Me", "I Owe"),
                selectedIndex = if (isReceivable) 0 else 1,
                onSelect = { idx ->
                    direction = if (idx == 0) DebtDirection.OWED_BY_OTHERS else DebtDirection.OWED_TO_OTHERS
                },
                activeContainerColors = listOf(financeColors.income, financeColors.expense),
                tagPrefix = "debt_direction"
            )

            OutlinedTextField(
                value = personName,
                onValueChange = { if (it.length <= 40) personName = it },
                label = { Text("Person's Name") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("debt_person_name_input")
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { raw ->
                    if (raw.all { it.isDigit() || it == '.' } && raw.count { it == '.' } <= 1) {
                        amountText = raw.take(12)
                    }
                },
                label = {
                    Text(if (isReceivable) "Amount Owed to You ($currencySymbol)" else "Amount You Owe ($currencySymbol)")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("debt_amount_input")
            )

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 100) note = it },
                label = { Text("Reason / Note (optional)") },
                placeholder = { Text("e.g. Dinner split, rent advance") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("debt_note_input")
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showDatePicker = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = "Select due date",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = dueDate?.let { "Due: ${Formatters.formatDateChip(it)}" }
                                ?: "Set Due Date (Optional)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    if (dueDate != null) {
                        TextButton(
                            onClick = { dueDate = null },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Clear")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) { Text("Cancel") }

                Button(
                    onClick = {
                        onSave(
                            personName,
                            parsedTotal,
                            editing?.paidAmount ?: 0.0,
                            direction,
                            note,
                            dueDate
                        )
                    },
                    enabled = personName.trim().isNotEmpty() && parsedTotal > 0.0,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("save_debt_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (editing == null) "Save Record" else "Update", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dueDate ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dueDate = state.selectedDateMillis
                        showDatePicker = false
                    }
                ) { Text("Done") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordPaymentBottomSheet(
    debt: DebtOwed,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isReceivable = debt.direction == DebtDirection.OWED_BY_OTHERS
    var paymentInput by remember(debt) {
        mutableStateOf(CalculatorEngine.formatResult(debt.remainingAmount))
    }
    var paymentNote by remember(debt) { mutableStateOf("") }
    val parsed = paymentInput.toDoubleOrNull() ?: 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
                .testTag("record_payment_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isReceivable) "Record Payment from ${debt.personName}" else "Record Repayment to ${debt.personName}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Remaining balance: ${Formatters.formatMoney(debt.remainingAmount, currencySymbol)} (paid ${Formatters.formatMoney(debt.paidAmount, currencySymbol)} of ${Formatters.formatMoney(debt.totalAmount, currencySymbol)})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val ratios = listOf(0.25, 0.5, 1.0)
            val selectedPresetIndex = ratios.indexOfFirst { ratio ->
                kotlin.math.abs(parsed - (debt.remainingAmount * ratio)) < 0.01
            }
            ExpressiveConnectedButtonGroup(
                options = listOf("25%", "50%", "Full"),
                selectedIndex = selectedPresetIndex,
                onSelect = { idx ->
                    val target = debt.remainingAmount * ratios[idx]
                    paymentInput = CalculatorEngine.formatResult(target)
                },
                tagPrefix = "payment_preset"
            )

            OutlinedTextField(
                value = paymentInput,
                onValueChange = { raw ->
                    if (raw.all { it.isDigit() || it == '.' } && raw.count { it == '.' } <= 1) {
                        paymentInput = raw.take(12)
                    }
                },
                label = {
                    Text(if (isReceivable) "Partial or Full Amount Received ($currencySymbol)" else "Partial or Full Amount Paid ($currencySymbol)")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("partial_payment_amount_input")
            )

            OutlinedTextField(
                value = paymentNote,
                onValueChange = { if (it.length <= 80) paymentNote = it },
                label = { Text("Payment Note (optional)") },
                placeholder = { Text("e.g. bKash transfer, cash partial") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) { Text("Cancel") }

                Button(
                    onClick = { onConfirm(parsed, paymentNote) },
                    enabled = parsed > 0.0,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("confirm_record_payment_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Payment", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
