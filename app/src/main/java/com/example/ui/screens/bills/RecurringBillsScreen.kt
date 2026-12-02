package com.example.ui.screens.bills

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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.Category
import com.example.domain.model.RecurringBill
import com.example.domain.model.RecurringBillWithCategory
import com.example.domain.model.TransactionType
import com.example.domain.util.Formatters
import com.example.ui.components.CategoryIconMapper
import com.example.ui.components.ExpressiveAnimatedCardSurface
import com.example.ui.components.ExpressiveConnectedButtonGroup
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.LocalNumericFontFamily
import com.example.ui.theme.resolvedAccentColor
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun RecurringBillsScreen(
    bills: List<RecurringBillWithCategory>,
    categories: List<Category>,
    currencySymbol: String,
    onSaveBill: (
        id: Long,
        title: String,
        amount: Double,
        categoryId: Long,
        dueDayOfMonth: Int,
        note: String,
        autoLogEnabled: Boolean,
        isActive: Boolean
    ) -> Unit,
    onToggleActive: (RecurringBill) -> Unit,
    onToggleAutoLog: (RecurringBill) -> Unit,
    onDeleteBill: (RecurringBill) -> Unit,
    onLogNow: (RecurringBill) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val numericFont = LocalNumericFontFamily.current
    val financeColors = LocalFinanceColors.current
    val expenseCategories = remember(categories) {
        categories.filter { it.type == TransactionType.EXPENSE }
    }
    val activeBills = remember(bills) { bills.filter { it.bill.isActive } }
    val autoBills = remember(bills) { bills.filter { it.bill.isActive && it.bill.autoLogEnabled } }
    val monthlyCommitted = remember(activeBills) { activeBills.sumOf { it.bill.amount } }
    val autoEnabledCount = autoBills.size
    val currentYearMonth = remember {
        val cal = Calendar.getInstance()
        String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    var selectedFilterIndex by remember { mutableIntStateOf(0) } // 0 = All, 1 = Active, 2 = Auto-log
    val displayedBills = when (selectedFilterIndex) {
        1 -> activeBills
        2 -> autoBills
        else -> bills
    }
    var showEditorDialog by remember { mutableStateOf(false) }
    var editingBill by remember { mutableStateOf<RecurringBill?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("recurring_bills_screen"),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = 124.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("bills_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Recurring Bills",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Fixed monthly obligations & auto-logging",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Button(
                        onClick = {
                            editingBill = null
                            showEditorDialog = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("add_recurring_bill_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Bill")
                    }
                }
            }

            // Monthly Committed Animated Hero Card
            item {
                ExpressiveAnimatedCardSurface(
                    shape = RoundedCornerShape(28.dp),
                    gradientColors = listOf(
                        MaterialTheme.colorScheme.tertiary,
                        MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("recurring_bills_summary_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Monthly Committed",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = Formatters.formatMoney(monthlyCommitted, currencySymbol),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = numericFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "${activeBills.size} active · $autoEnabledCount auto-logging",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.18f),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.EventRepeat,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (bills.isNotEmpty()) {
                item {
                    ExpressiveConnectedButtonGroup(
                        options = listOf(
                            "All (${bills.size})",
                            "Active (${activeBills.size})",
                            "Auto-log (${autoBills.size})"
                        ),
                        selectedIndex = selectedFilterIndex,
                        onSelect = { selectedFilterIndex = it },
                        tagPrefix = "bills_filter"
                    )
                }
            }

            if (displayedBills.isEmpty()) {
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
                                        imageVector = Icons.Rounded.AutoMode,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Text(
                                text = when {
                                    bills.isEmpty() -> "No recurring bills yet"
                                    selectedFilterIndex == 1 -> "No active bills"
                                    else -> "No auto-logging bills"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = when {
                                    bills.isEmpty() -> "Add rent, utilities, internet, or subscriptions so FinFlow auto-logs them on their due day."
                                    selectedFilterIndex == 1 -> "Enable a paused bill or add a new recurring obligation."
                                    else -> "Turn on Auto-log on any active bill to automate monthly tracking."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (bills.isEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                FilledTonalButton(
                                    onClick = {
                                        editingBill = null
                                        showEditorDialog = true
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("empty_add_bill_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Add First Bill")
                                }
                            }
                        }
                    }
                }
            } else {
                items(displayedBills, key = { it.bill.id }) { item ->
                    val bill = item.bill
                    val cat = item.category
                    val accent = cat.resolvedAccentColor()
                    val loggedThisMonth = bill.lastLoggedYearMonth == currentYearMonth
                    val statusBadgeBg by animateColorAsState(
                        targetValue = if (loggedThisMonth) {
                            financeColors.incomeContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        label = "bill_status_bg_${bill.id}"
                    )

                    // Quiet tonal card: 24dp outer radius - 16dp padding = 8dp optical nested radius
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem(
                                fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                            )
                            .testTag("recurring_bill_card_${bill.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = CategoryIconMapper.iconFor(cat.iconKey),
                                            contentDescription = cat.name,
                                            tint = accent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = bill.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = cat.name,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = accent,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "· Due day ${bill.dueDayOfMonth}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = Formatters.formatMoney(bill.amount, currencySymbol),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = numericFont,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = financeColors.expense
                                )
                            }

                            if (bill.note.isNotBlank()) {
                                Text(
                                    text = bill.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FlowRow(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = statusBadgeBg
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (loggedThisMonth) {
                                                    Icons.Rounded.CheckCircle
                                                } else {
                                                    Icons.Rounded.Schedule
                                                },
                                                contentDescription = null,
                                                tint = if (loggedThisMonth) {
                                                    financeColors.onIncomeContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (loggedThisMonth) {
                                                    "Logged this month"
                                                } else {
                                                    "Scheduled day ${bill.dueDayOfMonth}"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (loggedThisMonth) {
                                                    financeColors.onIncomeContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    AnimatedVisibility(
                                        visible = !bill.isActive,
                                        enter = expandVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) +
                                            fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
                                        exit = shrinkVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) +
                                            fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec())
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHighest
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PauseCircleOutline,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Paused",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = {
                                            editingBill = bill
                                            showEditorDialog = true
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("edit_bill_${bill.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit ${bill.title}",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteBill(bill) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("delete_bill_${bill.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete ${bill.title}",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Active",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Switch(
                                        checked = bill.isActive,
                                        onCheckedChange = { onToggleActive(bill) },
                                        modifier = Modifier.testTag("bill_active_switch_${bill.id}")
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Auto-log",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Switch(
                                        checked = bill.autoLogEnabled,
                                        onCheckedChange = { onToggleAutoLog(bill) },
                                        enabled = bill.isActive,
                                        modifier = Modifier.testTag("bill_autolog_switch_${bill.id}")
                                    )
                                }
                            }

                            FilledTonalButton(
                                onClick = { onLogNow(bill) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("log_bill_now_${bill.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Log Expense Now")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditorDialog) {
        RecurringBillEditorDialog(
            initialBill = editingBill,
            expenseCategories = expenseCategories,
            currencySymbol = currencySymbol,
            onDismiss = { showEditorDialog = false },
            onSave = { title, amount, categoryId, dueDay, note, autoLog ->
                onSaveBill(
                    editingBill?.id ?: 0L,
                    title,
                    amount,
                    categoryId,
                    dueDay,
                    note,
                    autoLog,
                    editingBill?.isActive ?: true
                )
                showEditorDialog = false
            }
        )
    }
}

@Composable
private fun RecurringBillEditorDialog(
    initialBill: RecurringBill?,
    expenseCategories: List<Category>,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        amount: Double,
        categoryId: Long,
        dueDay: Int,
        note: String,
        autoLog: Boolean
    ) -> Unit
) {
    var title by remember { mutableStateOf(initialBill?.title.orEmpty()) }
    var amountText by remember {
        mutableStateOf(
            if (initialBill != null && initialBill.amount > 0.0) initialBill.amount.toBigDecimal().stripTrailingZeros().toPlainString() else ""
        )
    }
    var selectedCategoryId by remember {
        mutableStateOf(initialBill?.categoryId ?: expenseCategories.firstOrNull()?.id ?: 0L)
    }
    var dueDay by remember { mutableIntStateOf(initialBill?.dueDayOfMonth ?: 1) }
    var note by remember { mutableStateOf(initialBill?.note.orEmpty()) }
    var autoLog by remember { mutableStateOf(initialBill?.autoLogEnabled ?: true) }

    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialBill == null) "New Recurring Bill" else "Edit Recurring Bill")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 48) title = it },
                    label = { Text("Bill Name (e.g. Internet, Rent)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bill_title_input")
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        if (raw.all { it.isDigit() || it == '.' } && raw.count { it == '.' } <= 1) {
                            amountText = raw.take(12)
                        }
                    },
                    label = { Text("Amount ($currencySymbol)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bill_amount_input")
                )

                Text(
                    text = "Expense Category",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(expenseCategories, key = { it.id }) { cat ->
                        val selected = cat.id == selectedCategoryId
                        val accent = cat.resolvedAccentColor()
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .then(
                                    if (selected) {
                                        Modifier.border(
                                            1.5.dp,
                                            accent,
                                            RoundedCornerShape(12.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { selectedCategoryId = cat.id }
                                .testTag("bill_category_chip_${cat.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = CategoryIconMapper.iconFor(cat.iconKey),
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Due Day of Month",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Day $dueDay",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = dueDay.toFloat(),
                        onValueChange = { dueDay = it.roundToInt().coerceIn(1, 31) },
                        valueRange = 1f..31f,
                        steps = 29,
                        modifier = Modifier.testTag("bill_due_day_slider")
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 80) note = it },
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Auto-log expense on due day",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = autoLog,
                        onCheckedChange = { autoLog = it },
                        modifier = Modifier.testTag("bill_dialog_autolog_switch")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(title.trim(), parsedAmount, selectedCategoryId, dueDay, note.trim(), autoLog)
                },
                enabled = title.isNotBlank() && parsedAmount > 0.0 && selectedCategoryId != 0L,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_recurring_bill_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}
