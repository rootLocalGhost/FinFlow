package com.rootlocalghost.finflow.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.rootlocalghost.finflow.FinFlowApplication
import com.rootlocalghost.finflow.MainActivity
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.util.Formatters
import kotlinx.coroutines.flow.first
import java.util.Calendar

data class FinFlowWidgetSnapshot(
    val monthLabel: String,
    val netBalanceFormatted: String,
    val incomeFormatted: String,
    val expenseFormatted: String,
    val isPositive: Boolean
)

class FinFlowGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = loadSnapshot(context)
        provideContent {
            GlanceTheme {
                FinFlowWidgetContent(
                    context = context,
                    snapshot = snapshot
                )
            }
        }
    }

    private suspend fun loadSnapshot(context: Context): FinFlowWidgetSnapshot {
        val app = context.applicationContext as FinFlowApplication
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val (startMillis, endMillis) = Formatters.monthRangeMillis(year, month)

        val prefs = app.preferencesDataStore.getPreferencesOnce()
        val allTxs = app.repository.allTransactions.first()
        val allAdj = app.repository.allBalanceAdjustments.first()

        val priorTxs = allTxs.filter { it.transaction.timestamp < startMillis }
        val priorAdj = allAdj.filter { it.timestamp < startMillis }.sumOf { it.deltaAmount }
        val priorIncome = priorTxs.filter { it.transaction.type == TransactionType.INCOME }.sumOf { it.transaction.amount }
        val priorExpense = priorTxs.filter { it.transaction.type == TransactionType.EXPENSE }.sumOf { it.transaction.amount }
        val priorSavings = priorTxs.filter { it.transaction.type == TransactionType.SAVINGS }.sumOf { it.transaction.amount }
        val openingBalance = (priorIncome - priorExpense - priorSavings) + priorAdj

        val txs = allTxs.filter { it.transaction.timestamp in startMillis until endMillis }
        val adjustments = allAdj.filter { it.timestamp in startMillis until endMillis }.sumOf { it.deltaAmount }

        val income = txs.filter { it.transaction.type == TransactionType.INCOME }
            .sumOf { it.transaction.amount }
        val expense = txs.filter { it.transaction.type == TransactionType.EXPENSE }
            .sumOf { it.transaction.amount }
        val savings = txs.filter { it.transaction.type == TransactionType.SAVINGS }
            .sumOf { it.transaction.amount }
        val netBalance = openingBalance + (income - expense - savings) + adjustments

        return FinFlowWidgetSnapshot(
            monthLabel = Formatters.formatMonthYear(year, month),
            netBalanceFormatted = Formatters.formatMoney(netBalance, prefs.currencySymbol),
            incomeFormatted = Formatters.formatCompactMoney(income, prefs.currencySymbol),
            expenseFormatted = Formatters.formatCompactMoney(expense, prefs.currencySymbol),
            isPositive = netBalance >= 0.0
        )
    }

    companion object {
        suspend fun requestUpdate(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context.applicationContext)
                val ids = manager.getGlanceIds(FinFlowGlanceWidget::class.java)
                val widget = FinFlowGlanceWidget()
                ids.forEach { glanceId ->
                    widget.update(context.applicationContext, glanceId)
                }
            }
        }
    }
}

@Composable
private fun FinFlowWidgetContent(
    context: Context,
    snapshot: FinFlowWidgetSnapshot
) {
    val openAppIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val quickLogIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(MainActivity.EXTRA_OPEN_QUICK_LOG, true)
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.surfaceVariant)
            .cornerRadius(20.dp)
            .clickable(actionStartActivity(openAppIntent))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "FinFlow · ${snapshot.monthLabel}",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = snapshot.netBalanceFormatted,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }

            Row(
                modifier = GlanceModifier
                    .background(GlanceTheme.colors.primary)
                    .cornerRadius(14.dp)
                    .clickable(actionStartActivity(quickLogIntent))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "+ Log",
                    style = TextStyle(
                        color = GlanceTheme.colors.onPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .background(GlanceTheme.colors.primaryContainer)
                    .cornerRadius(12.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Income",
                    style = TextStyle(
                        color = GlanceTheme.colors.onPrimaryContainer,
                        fontSize = 10.sp
                    )
                )
                Text(
                    text = snapshot.incomeFormatted,
                    style = TextStyle(
                        color = GlanceTheme.colors.onPrimaryContainer,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .background(GlanceTheme.colors.tertiaryContainer)
                    .cornerRadius(12.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Expense",
                    style = TextStyle(
                        color = GlanceTheme.colors.onTertiaryContainer,
                        fontSize = 10.sp
                    )
                )
                Text(
                    text = snapshot.expenseFormatted,
                    style = TextStyle(
                        color = GlanceTheme.colors.onTertiaryContainer,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

class FinFlowGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FinFlowGlanceWidget()
}
