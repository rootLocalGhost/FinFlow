package com.example.ui.screens.income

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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.domain.model.IncomeCycleStatus
import com.example.domain.model.IncomeFrequency
import com.example.domain.model.IncomeSource
import com.example.domain.model.IncomeSourceStatusSummary
import com.example.domain.util.Formatters
import com.example.domain.util.IncomeScheduleCalculator
import com.example.ui.components.ExpressiveConnectedButtonGroup
import com.example.ui.components.ExpressiveHeroSummaryCard
import com.example.ui.components.ExpressiveMetricBentoTile
import com.example.ui.components.ExpressiveScreenHeader
import com.example.ui.theme.ExpressiveBadgeBurst
import com.example.ui.theme.ExpressiveBadgeClover
import com.example.ui.theme.ExpressiveBadgeScallop
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.LocalNumericFontFamily
import com.example.ui.theme.readableOnWhite
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun IncomeSourcesScreen(
    summaries: List<IncomeSourceStatusSummary>,
    totalExpectedMonthly: Double,
    totalReceivedThisMonth: Double,
    currencySymbol: String,
    selectedMonthLabel: String,
    onSaveIncomeSource: (
        id: Long,
        name: String,
        expectedAmount: Double,
        startDay: Int,
        endDay: Int,
        frequency: IncomeFrequency,
        note: String,
        isActive: Boolean
    ) -> Unit,
    onDeleteIncomeSource: (IncomeSource) -> Unit,
    onLogPayment: (source: IncomeSource, amount: Double, receivedAt: Long, note: String, alsoLogToLedger: Boolean) -> Unit,
    onDeletePayment: (paymentId: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current

    var selectedFilterIndex by remember { mutableIntStateOf(0) } // 0 = All, 1 = Active, 2 = Paused
    var showSourceSheet by remember { mutableStateOf(false) }
    var editingSource by remember { mutableStateOf<IncomeSource?>(null) }
    var loggingSource by remember { mutableStateOf<IncomeSource?>(null) }

    val activeSummaries = remember(summaries) { summaries.filter { it.source.isActive } }
    val pausedSummaries = remember(summaries) { summaries.filter { !it.source.isActive } }
    val displayedSummaries = when (selectedFilterIndex) {
        1 -> activeSummaries
        2 -> pausedSummaries
        else -> summaries
    }

    val progress = if (totalExpectedMonthly > 0.0) {
        (totalReceivedThisMonth / totalExpectedMonthly).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "income_sources_progress"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("income_sources_screen"),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = 124.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ExpressiveScreenHeader(
                    title = "Income",
                    subtitle = "$selectedMonthLabel · ${activeSummaries.size} active sources"
                )
            }

            // Compact Unified Expressive Animated Hero Card on top
            item {
                ExpressiveHeroSummaryCard(
                    title = "Monthly Inflows",
                    primaryValue = Formatters.formatMoney(totalReceivedThisMonth, currencySymbol, true),
                    icon = Icons.Rounded.AccountBalanceWallet,
                    badgeText = "${summaries.count { it.source.isActive }} active",
                    subtitle = if (totalExpectedMonthly > 0.0) {
                        "of ${Formatters.formatMoney(totalExpectedMonthly, currencySymbol)} expected"
                    } else null,
                    monthLabel = selectedMonthLabel,
                    compact = true,
                    modifier = Modifier.testTag("income_sources_hero_card"),
                    extraContent = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (totalExpectedMonthly > 0.0) {
                                LinearProgressIndicator(
                                    progress = { animatedProgress },
                                    color = Color.White,
                                    trackColor = Color.White.copy(alpha = 0.25f),
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(CircleShape)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                            Button(
                                onClick = {
                                    editingSource = null
                                    showSourceSheet = true
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = readableOnWhite(MaterialTheme.colorScheme.primary)
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .testTag("add_income_source_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Source", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                )
            }

            if (summaries.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExpressiveMetricBentoTile(
                            label = "All",
                            value = Formatters.formatCompactMoney(totalExpectedMonthly, currencySymbol),
                            subtitle = "${summaries.size} sources",
                            icon = Icons.Rounded.Schedule,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            accentColor = MaterialTheme.colorScheme.secondary,
                            badgeShape = ExpressiveBadgeScallop,
                            selected = selectedFilterIndex == 0,
                            compact = true,
                            onClick = { selectedFilterIndex = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("income_filter_0")
                        )
                        ExpressiveMetricBentoTile(
                            label = "Active",
                            value = Formatters.formatCompactMoney(totalReceivedThisMonth, currencySymbol),
                            subtitle = "${activeSummaries.size} streams",
                            icon = Icons.Rounded.Payments,
                            containerColor = financeColors.incomeContainer,
                            contentColor = financeColors.onIncomeContainer,
                            accentColor = financeColors.income,
                            badgeShape = ExpressiveBadgeBurst,
                            selected = selectedFilterIndex == 1,
                            compact = true,
                            onClick = { selectedFilterIndex = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("income_filter_1")
                        )
                        ExpressiveMetricBentoTile(
                            label = "Paused",
                            value = "${pausedSummaries.size}",
                            subtitle = "on hold",
                            icon = Icons.Rounded.PauseCircleOutline,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            accentColor = MaterialTheme.colorScheme.primary,
                            badgeShape = ExpressiveBadgeClover,
                            selected = selectedFilterIndex == 2,
                            compact = true,
                            onClick = { selectedFilterIndex = 2 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("income_filter_2")
                        )
                    }
                }
            }

            if (displayedSummaries.isEmpty()) {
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
                                        imageVector = Icons.Rounded.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Text(
                                text = when {
                                    summaries.isEmpty() -> "No income sources configured"
                                    selectedFilterIndex == 1 -> "No active income sources"
                                    else -> "No paused income sources"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = when {
                                    summaries.isEmpty() -> "Add salary, freelance retainers, or rent payouts with flexible date windows (like 1st–5th) and log payments whenever they land."
                                    selectedFilterIndex == 1 -> "Resume a paused source or add a new income stream."
                                    else -> "Paused income sources will appear here."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(displayedSummaries, key = { it.source.id }) { summary ->
                    IncomeSourceCard(
                        summary = summary,
                        currencySymbol = currencySymbol,
                        incomeColor = financeColors.income,
                        incomeContainer = financeColors.incomeContainer,
                        onIncomeContainer = financeColors.onIncomeContainer,
                        onEdit = {
                            editingSource = summary.source
                            showSourceSheet = true
                        },
                        onLogPayment = { loggingSource = summary.source },
                        onDelete = { onDeleteIncomeSource(summary.source) },
                        onDeletePayment = onDeletePayment,
                        modifier = Modifier.animateItem(
                            fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                            placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                        )
                    )
                }
            }
        }
    }

    if (showSourceSheet) {
        AddEditIncomeSourceSheet(
            editing = editingSource,
            currencySymbol = currencySymbol,
            onDismiss = { showSourceSheet = false },
            onSave = { name, expected, startDay, endDay, freq, note, active ->
                onSaveIncomeSource(
                    editingSource?.id ?: 0L,
                    name,
                    expected,
                    startDay,
                    endDay,
                    freq,
                    note,
                    active
                )
                showSourceSheet = false
            }
        )
    }

    loggingSource?.let { target ->
        LogIncomePaymentSheet(
            source = target,
            currencySymbol = currencySymbol,
            onDismiss = { loggingSource = null },
            onConfirm = { amount, receivedAt, note, alsoLogToLedger ->
                onLogPayment(target, amount, receivedAt, note, alsoLogToLedger)
                loggingSource = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun IncomeSourceCard(
    summary: IncomeSourceStatusSummary,
    currencySymbol: String,
    incomeColor: Color,
    incomeContainer: Color,
    onIncomeContainer: Color,
    onEdit: () -> Unit,
    onLogPayment: () -> Unit,
    onDelete: () -> Unit,
    onDeletePayment: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val source = summary.source
    val numericFont = LocalNumericFontFamily.current
    var showHistory by remember { mutableStateOf(false) }

    val (badgeBg, badgeFg, statusIcon) = when (summary.cycleStatus) {
        IncomeCycleStatus.RECEIVED_ON_TIME,
        IncomeCycleStatus.RECEIVED_EARLY -> Triple(incomeContainer, onIncomeContainer, Icons.Rounded.CheckCircle)
        IncomeCycleStatus.RECEIVED_LATE -> Triple(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            Icons.Rounded.History
        )
        IncomeCycleStatus.IN_WINDOW -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            Icons.Rounded.Schedule
        )
        IncomeCycleStatus.OVERDUE -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            Icons.Rounded.WarningAmber
        )
        IncomeCycleStatus.UPCOMING -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            Icons.Rounded.CalendarMonth
        )
        IncomeCycleStatus.PAUSED -> Triple(
            MaterialTheme.colorScheme.surfaceContainerHighest,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Rounded.PauseCircleOutline
        )
    }

    // Quiet tonal card: 24dp outer radius - 16dp padding = 8dp optical nested radius
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onEdit)
            .testTag("income_source_card_${source.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FlowRow(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = source.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = badgeBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = statusIcon,
                                    contentDescription = null,
                                    tint = badgeFg,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = summary.cycleStatus.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badgeFg,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = summary.windowLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Formatters.formatMoney(source.expectedAmount, currencySymbol),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = numericFont,
                            fontWeight = FontWeight.Bold
                        ),
                        color = incomeColor
                    )
                    Text(
                        text = "expected",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (summary.receivedThisMonth > 0.0 || summary.cyclePayments.isNotEmpty()) {
                val varianceText = when {
                    summary.varianceAmount > 0.5 ->
                        "+${Formatters.formatMoney(summary.varianceAmount, currencySymbol)} above expected"
                    summary.varianceAmount < -0.5 ->
                        "-${Formatters.formatMoney(-summary.varianceAmount, currencySymbol)} short of expected"
                    else -> "Matched expected payout"
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Received: ${Formatters.formatMoney(summary.receivedThisMonth, currencySymbol)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = varianceText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (summary.varianceAmount >= -0.5) incomeColor else MaterialTheme.colorScheme.error
                        )
                    }
                }
            } else if (source.note.isNotBlank()) {
                Text(
                    text = source.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onLogPayment,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("log_income_payment_${source.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Payments,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Payout")
                }

                if (summary.cyclePayments.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { showHistory = !showHistory },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("${summary.cyclePayments.size} log${if (summary.cyclePayments.size == 1) "" else "s"}")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (showHistory) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle payout logs",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("delete_income_source_${source.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete income source",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(
                visible = showHistory && summary.cyclePayments.isNotEmpty(),
                enter = expandVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) +
                    fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
                exit = shrinkVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) +
                    fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec())
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    summary.cyclePayments.forEach { payment ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${Formatters.formatMoney(payment.amount, currencySymbol)} · ${Formatters.formatDateChip(payment.receivedAt)}",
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
                            IconButton(
                                onClick = { onDeletePayment(payment.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete payout entry",
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditIncomeSourceSheet(
    editing: IncomeSource?,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        expectedAmount: Double,
        startDay: Int,
        endDay: Int,
        frequency: IncomeFrequency,
        note: String,
        isActive: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
    var amountText by remember(editing) {
        mutableStateOf(
            editing?.expectedAmount?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var frequency by remember(editing) { mutableStateOf(editing?.frequency ?: IncomeFrequency.MONTHLY) }
    var dayRange by remember(editing) {
        mutableStateOf(
            (editing?.expectedStartDay ?: 1).toFloat()..(editing?.expectedEndDay ?: 5).toFloat()
        )
    }
    var note by remember(editing) { mutableStateOf(editing?.note ?: "") }
    var isActive by remember(editing) { mutableStateOf(editing?.isActive ?: true) }

    val startDay = dayRange.start.roundToInt().coerceIn(1, 31)
    val endDay = dayRange.endInclusive.roundToInt().coerceIn(startDay, 31)
    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0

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
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (editing == null) "New Income Source" else "Edit Income Source",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 40) name = it },
                label = { Text("Source Name (e.g. Primary Salary, Tutoring)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("income_source_name_input")
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { raw ->
                    if (raw.all { it.isDigit() || it == '.' } && raw.count { it == '.' } <= 1) {
                        amountText = raw.take(12)
                    }
                },
                label = { Text("Expected Payout ($currencySymbol)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("income_source_amount_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Payout Cadence",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ExpressiveConnectedButtonGroup(
                    options = IncomeFrequency.entries.map { it.label },
                    selectedIndex = IncomeFrequency.entries.indexOf(frequency),
                    onSelect = { frequency = IncomeFrequency.entries[it] },
                    tagPrefix = "income_freq"
                )
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Expected Payout Window",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = IncomeScheduleCalculator.formatWindowLabel(startDay, endDay, frequency),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Slide to set the flexible date range (e.g., 1st–5th of month)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    RangeSlider(
                        value = dayRange,
                        onValueChange = { dayRange = it },
                        valueRange = 1f..31f,
                        steps = 29
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 100) note = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (editing != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Active source",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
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
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        onSave(name, parsedAmount, startDay, endDay, frequency, note, isActive)
                    },
                    enabled = name.trim().isNotEmpty() && parsedAmount > 0.0,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("save_income_source_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (editing == null) "Save Source" else "Update", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogIncomePaymentSheet(
    source: IncomeSource,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, receivedAt: Long, note: String, alsoLogToLedger: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember(source) {
        val def = source.expectedAmount
        mutableStateOf(if (def % 1.0 == 0.0) def.toLong().toString() else def.toString())
    }
    var receivedAt by remember(source) { mutableLongStateOf(System.currentTimeMillis()) }
    var note by remember(source) { mutableStateOf("") }
    var alsoLogToLedger by remember(source) { mutableStateOf(true) }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0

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
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Log Payout · ${source.name}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Expected ${Formatters.formatMoney(source.expectedAmount, currencySymbol)} · log actual date even outside the window",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { raw ->
                    if (raw.all { it.isDigit() || it == '.' } && raw.count { it == '.' } <= 1) {
                        amountText = raw.take(12)
                    }
                },
                label = { Text("Actual Received Amount ($currencySymbol)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("log_income_amount_input")
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showDatePicker = true }
                    .testTag("log_income_date_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Select received date",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Received Date",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = Formatters.formatDateChip(receivedAt),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 100) note = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { alsoLogToLedger = !alsoLogToLedger },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Add to main ledger & balance",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Creates an Income transaction automatically",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = alsoLogToLedger,
                    onCheckedChange = { alsoLogToLedger = it }
                )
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
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = { onConfirm(parsedAmount, receivedAt, note, alsoLogToLedger) },
                    enabled = parsedAmount > 0.0,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("confirm_log_income_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Payout", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = receivedAt)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { receivedAt = it }
                        showDatePicker = false
                    }
                ) { Text("Done") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
