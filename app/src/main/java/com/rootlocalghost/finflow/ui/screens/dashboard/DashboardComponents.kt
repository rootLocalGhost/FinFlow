package com.rootlocalghost.finflow.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.ui.components.ExpressiveConnectedButtonGroup
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeIncreasedTopShape
import com.rootlocalghost.finflow.ui.theme.CornerLargeIncreasedDp
import com.rootlocalghost.finflow.ui.theme.CornerLargeIncreasedShape
import com.rootlocalghost.finflow.ui.theme.CornerLargeShape
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import com.rootlocalghost.finflow.ui.theme.FinFlowSpacing
import com.rootlocalghost.finflow.ui.theme.LocalFinanceColors
import com.rootlocalghost.finflow.ui.theme.LocalNumericFontFamily
import com.rootlocalghost.finflow.ui.theme.innerCornerShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddBalanceAdjustmentSheet(
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (deltaAmount: Double, note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financeColors = LocalFinanceColors.current
    var modeIndex by remember { mutableIntStateOf(0) } // 0 = Add Funds, 1 = Subtract Correction
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0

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
                .padding(bottom = FinFlowSpacing.xl)
                .testTag("add_balance_sheet"),
            verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.md)
        ) {
            Text(
                text = "Adjust Wallet Balance",
                style = FinFlowEmphasizedType.headlineSmall
            )
            Text(
                text = "Inject starting cash or untracked funds directly into Current Balance without creating a formal income transaction.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ExpressiveConnectedButtonGroup(
                options = listOf("Add Funds (+)", "Deduct (-)"),
                selectedIndex = modeIndex,
                onSelect = { modeIndex = it },
                activeContainerColors = listOf(financeColors.income, financeColors.expense),
                activeContentColors = listOf(financeColors.onIncome, financeColors.onExpense),
                tagPrefix = "balance_adjust_mode"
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
                shape = CornerLargeShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_balance_amount_input")
            )

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 80) note = it },
                label = { Text("Reason (optional)") },
                placeholder = { Text("e.g. Opening wallet cash, reconciliation") },
                singleLine = true,
                shape = CornerLargeShape,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                        val signedDelta = if (modeIndex == 0) parsedAmount else -parsedAmount
                        onSave(signedDelta, note)
                    },
                    enabled = parsedAmount > 0.0,
                    shape = CornerLargeIncreasedShape,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("confirm_add_balance_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Apply Adjustment", style = FinFlowEmphasizedType.labelLarge)
                }
            }
        }
    }
}

@Composable
internal fun MetricPillarTile(
    title: String,
    amount: String,
    icon: ImageVector,
    accent: Color,
    container: Color,
    onContainer: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val numericFont = LocalNumericFontFamily.current
    val outerRadius = CornerLargeIncreasedDp
    val innerShape = innerCornerShape(outerRadius, FinFlowSpacing.md)
    Surface(
        shape = CornerLargeIncreasedShape,
        color = container,
        modifier = modifier
            .heightIn(min = FinFlowSpacing.minTouchTarget)
            .clip(CornerLargeIncreasedShape)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(FinFlowSpacing.md),
            verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(innerShape)
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(17.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = onContainer.copy(alpha = 0.85f)
                )
                Text(
                    text = amount,
                    style = FinFlowEmphasizedType.titleMedium.copy(
                        fontFamily = numericFont
                    ),
                    color = onContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
