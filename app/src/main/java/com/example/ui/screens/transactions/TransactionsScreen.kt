package com.example.ui.screens.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.domain.util.Formatters
import com.example.ui.components.ExpressiveAnimatedCardSurface
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.CornerExtraLargeDp
import com.example.ui.theme.CornerLargeIncreasedDp
import com.example.ui.theme.LocalNumericFontFamily
import com.example.ui.viewmodel.FinFlowUiState

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TransactionsScreen(
    uiState: FinFlowUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpCurrentMonth: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onFilterTypeChange: (TransactionType?) -> Unit,
    onEditTransaction: (Transaction) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val currency = uiState.preferences.currencySymbol
    val filtered = uiState.filteredLedgerTransactions

    val groupedByDay = remember(filtered) {
        filtered.groupBy { Formatters.formatDayHeader(it.transaction.timestamp) }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("transactions_screen"),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Transaction Ledger",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Full history & search",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("transactions_settings_gear")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings"
                            )
                        }
                    }

                    MonthSelectorBar(
                        selectedMonth = uiState.selectedMonth,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth,
                        onJumpCurrentMonth = onJumpCurrentMonth
                    )

                    val heroStart = MaterialTheme.colorScheme.primary
                    val heroEnd = MaterialTheme.colorScheme.tertiary
                    val isLightHero = (heroStart.luminance() + heroEnd.luminance()) * 0.5f > 0.45f
                    val heroContent = if (isLightHero) Color(0xFF111318) else Color.White
                    val heroSecondaryContent = heroContent.copy(alpha = 0.82f)

                    ExpressiveAnimatedCardSurface(
                        shape = RoundedCornerShape(CornerExtraLargeDp),
                        gradientColors = listOf(heroStart, heroEnd)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Account Balance",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = heroSecondaryContent
                                )
                                Text(
                                    text = Formatters.formatMoney(uiState.monthSummary.netBalance, currency),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = LocalNumericFontFamily.current,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = heroContent
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${filtered.size} entries",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = heroContent
                                )
                                val carryText = if (uiState.monthSummary.openingBalance != 0.0) {
                                    "Carried ${Formatters.formatCompactMoney(uiState.monthSummary.openingBalance, currency, showSign = true)}"
                                } else {
                                    "Spent ${Formatters.formatCompactMoney(uiState.monthSummary.totalExpense, currency)}"
                                }
                                Text(
                                    text = carryText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = heroSecondaryContent
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("Search by category or note...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search"
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search"
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(CornerLargeIncreasedDp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ledger_search_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = uiState.ledgerFilterType == null,
                                onClick = { onFilterTypeChange(null) },
                                label = { Text("All (${uiState.monthTransactions.size})") },
                                modifier = Modifier.testTag("filter_chip_all")
                            )
                        }
                        items(TransactionType.entries) { type ->
                            val count = uiState.monthTransactions.count { it.transaction.type == type }
                            FilterChip(
                                selected = uiState.ledgerFilterType == type,
                                onClick = {
                                    onFilterTypeChange(if (uiState.ledgerFilterType == type) null else type)
                                },
                                label = { Text("${type.label} ($count)") },
                                modifier = Modifier.testTag("filter_chip_${type.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (groupedByDay.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(CornerExtraLargeDp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = "No matching entries",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Try adjusting your filter or tap Quick Log to add a new transaction.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                groupedByDay.forEach { (dayLabel, entries) ->
                    item(key = "header_$dayLabel") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, start = 4.dp, end = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dayLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${entries.size} ${if (entries.size == 1) "item" else "items"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    items(entries, key = { it.transaction.id }) { item ->
                        TransactionRowCard(
                            item = item,
                            currencySymbol = currency,
                            onClick = { onEditTransaction(item.transaction) },
                            onDelete = { onDeleteTransaction(item.transaction) },
                            modifier = Modifier.animateItem(
                                fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                            )
                        )
                    }
                }
            }
        }
    }
}
