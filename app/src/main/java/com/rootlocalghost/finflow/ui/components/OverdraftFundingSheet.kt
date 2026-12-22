package com.rootlocalghost.finflow.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.ui.theme.LocalFinanceColors
import com.rootlocalghost.finflow.ui.viewmodel.OverdraftFundingSource
import com.rootlocalghost.finflow.ui.viewmodel.PendingOverdraftPrompt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverdraftFundingBottomSheet(
    prompt: PendingOverdraftPrompt,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onResolve: (source: OverdraftFundingSource, borrowerName: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financeColors = LocalFinanceColors.current
    var showBorrowerInput by remember { mutableStateOf(false) }
    var borrowerName by remember { mutableStateOf("") }

    val shortfallText = Formatters.formatMoney(prompt.shortfallAmount, currencySymbol)
    val canUseSavings = prompt.availableSavings > 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = com.rootlocalghost.finflow.ui.theme.CornerExtraLargeIncreasedTopShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
                .testTag("overdraft_funding_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = financeColors.expenseContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = financeColors.expense
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Where did the extra $shortfallText come from?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "\"${prompt.actionTitle}\" will push your balance to ${Formatters.formatMoney(prompt.projectedBalance, currencySymbol)}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (canUseSavings) {
                val drawAmount = prompt.shortfallAmount.coerceAtMost(prompt.availableSavings)
                OverdraftOptionCard(
                    title = "Draw from Savings",
                    subtitle = "Use ${Formatters.formatMoney(drawAmount, currencySymbol)} of your ${Formatters.formatMoney(prompt.availableSavings, currencySymbol)} saved",
                    icon = Icons.Rounded.Savings,
                    containerColor = financeColors.savingsContainer,
                    contentColor = financeColors.onSavingsContainer,
                    accentColor = financeColors.savings,
                    onClick = { onResolve(OverdraftFundingSource.FROM_SAVINGS, "") },
                    testTag = "overdraft_from_savings"
                )
            }

            OverdraftOptionCard(
                title = "Cash / Unlogged Income",
                subtitle = "Record $shortfallText as Income so your ledger stays balanced",
                icon = Icons.Rounded.ArrowDownward,
                containerColor = financeColors.incomeContainer,
                contentColor = financeColors.onIncomeContainer,
                accentColor = financeColors.income,
                onClick = { onResolve(OverdraftFundingSource.LOG_INCOME, "") },
                testTag = "overdraft_log_income"
            )

            OverdraftOptionCard(
                title = "Borrowed Money (Add to I Owe)",
                subtitle = "Track $shortfallText as a debt you owe someone",
                icon = Icons.Rounded.Group,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                accentColor = MaterialTheme.colorScheme.secondary,
                onClick = { showBorrowerInput = !showBorrowerInput },
                testTag = "overdraft_borrowed"
            )

            AnimatedVisibility(visible = showBorrowerInput) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = borrowerName,
                        onValueChange = { if (it.length <= 60) borrowerName = it },
                        label = { Text("Who did you borrow from?") },
                        placeholder = { Text("e.g. Alex, Credit Card") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onResolve(OverdraftFundingSource.BORROWED_DEBT, borrowerName) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Record Borrowed Funds & Save", fontWeight = FontWeight.Bold)
                    }
                }
            }

            OverdraftOptionCard(
                title = "External / Starting Balance",
                subtitle = "Add a $shortfallText balance adjustment (cash on hand)",
                icon = Icons.Rounded.AccountBalanceWallet,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                accentColor = MaterialTheme.colorScheme.primary,
                onClick = { onResolve(OverdraftFundingSource.EXTERNAL_BALANCE, "") },
                testTag = "overdraft_external_balance"
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Cancel")
                }
                TextButton(
                    onClick = { onResolve(OverdraftFundingSource.SKIP_ALLOW_NEGATIVE, "") },
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("overdraft_skip")
                ) {
                    Text("Skip & Allow Negative", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun OverdraftOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.18f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.85f)
                )
            }
        }
    }
}
