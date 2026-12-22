package com.rootlocalghost.finflow.domain.util

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {

    private val currencyFormat = DecimalFormat("#,##0.##")
    private val fullCurrencyFormat = DecimalFormat("#,##0.00")

    fun formatMoney(
        amount: Double,
        symbol: String,
        showSign: Boolean = false,
        alwaysShowDecimals: Boolean = false
    ): String {
        val formatter = if (alwaysShowDecimals) fullCurrencyFormat else currencyFormat
        val formatted = formatter.format(abs(amount))
        val prefix = when {
            amount < 0 -> "-$symbol"
            showSign && amount > 0 -> "+$symbol"
            else -> symbol
        }
        return "$prefix$formatted"
    }

    fun formatCompactMoney(amount: Double, symbol: String, showSign: Boolean = false): String {
        val absVal = abs(amount)
        val sign = when {
            amount < 0 -> "-"
            showSign && amount > 0 -> "+"
            else -> ""
        }
        return when {
            absVal >= 1_000_000 -> "$sign$symbol${String.format(Locale.US, "%.1fM", absVal / 1_000_000)}"
            absVal >= 10_000 -> "$sign$symbol${String.format(Locale.US, "%.1fK", absVal / 1_000)}"
            absVal >= 1_000 -> "$sign$symbol${String.format(Locale.US, "%.1fK", absVal / 1_000)}"
            else -> "$sign$symbol${currencyFormat.format(absVal)}"
        }
    }

    fun formatMonthYear(year: Int, month: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }

    fun formatShortMonth(year: Int, month: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time)
    }

    fun formatDayHeader(timestamp: Long): String {
        val target = Calendar.getInstance().apply { timeInMillis = timestamp }
        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

        return when {
            isSameDay(target, today) -> "Today"
            isSameDay(target, yesterday) -> "Yesterday"
            target.get(Calendar.YEAR) == today.get(Calendar.YEAR) ->
                SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(timestamp))
            else ->
                SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timestamp))
        }
    }

    fun formatDateChip(timestamp: Long): String {
        val target = Calendar.getInstance().apply { timeInMillis = timestamp }
        val today = Calendar.getInstance()
        return if (isSameDay(target, today)) {
            "Today"
        } else {
            SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timestamp))
        }
    }

    fun formatTimeChip(timestamp: Long): String {
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))
    }

    fun formatHourMinute(hourOfDay: Int, minute: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hourOfDay)
            set(Calendar.MINUTE, minute)
        }
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(cal.time)
    }

    fun monthRangeMillis(year: Int, month: Int): Pair<Long, Long> {
        val start = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val end = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MONTH, 1)
        }.timeInMillis

        return start to end
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }
}
