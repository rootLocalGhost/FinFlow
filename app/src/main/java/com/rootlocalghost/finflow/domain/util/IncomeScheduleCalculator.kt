package com.rootlocalghost.finflow.domain.util

import com.rootlocalghost.finflow.domain.model.IncomeCycleStatus
import com.rootlocalghost.finflow.domain.model.IncomeFrequency
import com.rootlocalghost.finflow.domain.model.IncomeSource
import com.rootlocalghost.finflow.domain.model.IncomeSourcePayment
import com.rootlocalghost.finflow.domain.model.IncomeSourceStatusSummary
import java.util.Calendar

object IncomeScheduleCalculator {

    fun ordinalDay(day: Int): String {
        val d = day.coerceIn(1, 31)
        val suffix = when {
            d in 11..13 -> "th"
            d % 10 == 1 -> "st"
            d % 10 == 2 -> "nd"
            d % 10 == 3 -> "rd"
            else -> "th"
        }
        return "$d$suffix"
    }

    fun formatWindowLabel(startDay: Int, endDay: Int, frequency: IncomeFrequency): String {
        val s = startDay.coerceIn(1, 31)
        val e = endDay.coerceIn(s, 31)
        val dayRange = if (s == e) ordinalDay(s) else "${ordinalDay(s)} – ${ordinalDay(e)}"
        return when (frequency) {
            IncomeFrequency.MONTHLY -> "$dayRange monthly"
            IncomeFrequency.BIWEEKLY -> "Biweekly ($dayRange)"
            IncomeFrequency.WEEKLY -> "Weekly"
            IncomeFrequency.CUSTOM -> "Window: $dayRange"
        }
    }

    fun summarizeSource(
        source: IncomeSource,
        allPayments: List<IncomeSourcePayment>,
        year: Int,
        month: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): IncomeSourceStatusSummary {
        val (monthStart, monthEnd) = Formatters.monthRangeMillis(year, month)
        val sourcePayments = allPayments
            .filter { it.sourceId == source.id }
            .sortedByDescending { it.receivedAt }
        val cyclePayments = sourcePayments.filter { it.receivedAt in monthStart until monthEnd }
        val receivedThisMonth = cyclePayments.sumOf { it.amount }
        val varianceAmount = receivedThisMonth - source.expectedAmount

        val startDay = source.expectedStartDay.coerceIn(1, 31)
        val endDay = source.expectedEndDay.coerceIn(startDay, 31)
        val windowLabel = formatWindowLabel(startDay, endDay, source.frequency)

        val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val curYear = nowCal.get(Calendar.YEAR)
        val curMonth = nowCal.get(Calendar.MONTH)
        val todayDay = nowCal.get(Calendar.DAY_OF_MONTH)
        val maxDayInSelectedMonth = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)

        val effectiveStart = startDay.coerceAtMost(maxDayInSelectedMonth)
        val effectiveEnd = endDay.coerceAtMost(maxDayInSelectedMonth)

        val daysUntilNextWindow = when (source.frequency) {
            IncomeFrequency.WEEKLY -> computeDaysUntilPeriodicWindow(
                periodDays = 7,
                latestPaymentMillis = sourcePayments.firstOrNull()?.receivedAt,
                nowCal = nowCal
            )
            IncomeFrequency.BIWEEKLY -> computeDaysUntilPeriodicWindow(
                periodDays = 14,
                latestPaymentMillis = sourcePayments.firstOrNull()?.receivedAt,
                nowCal = nowCal
            )
            IncomeFrequency.MONTHLY, IncomeFrequency.CUSTOM -> computeDaysUntilNextWindow(
                effectiveStart = startDay,
                nowCal = nowCal,
                hasReceivedCurrentCycle = cyclePayments.isNotEmpty() && curYear == year && curMonth == month
            )
        }

        val status = when {
            !source.isActive -> IncomeCycleStatus.PAUSED
            source.frequency == IncomeFrequency.WEEKLY || source.frequency == IncomeFrequency.BIWEEKLY -> {
                val periodDays = if (source.frequency == IncomeFrequency.WEEKLY) 7 else 14
                val latest = cyclePayments.firstOrNull()
                when {
                    latest != null -> {
                        val daysSince = daysBetweenMidnights(latest.receivedAt, nowMillis)
                        if (year == curYear && month == curMonth && daysSince >= periodDays) {
                            IncomeCycleStatus.IN_WINDOW
                        } else {
                            IncomeCycleStatus.RECEIVED_ON_TIME
                        }
                    }
                    year < curYear || (year == curYear && month < curMonth) -> IncomeCycleStatus.OVERDUE
                    year > curYear || (year == curYear && month > curMonth) -> IncomeCycleStatus.UPCOMING
                    else -> IncomeCycleStatus.IN_WINDOW
                }
            }
            cyclePayments.isNotEmpty() -> {
                val latestCal = Calendar.getInstance().apply { timeInMillis = cyclePayments.first().receivedAt }
                val paidDay = latestCal.get(Calendar.DAY_OF_MONTH)
                when {
                    paidDay < effectiveStart -> IncomeCycleStatus.RECEIVED_EARLY
                    paidDay > effectiveEnd -> IncomeCycleStatus.RECEIVED_LATE
                    else -> IncomeCycleStatus.RECEIVED_ON_TIME
                }
            }
            year < curYear || (year == curYear && month < curMonth) -> IncomeCycleStatus.OVERDUE
            year > curYear || (year == curYear && month > curMonth) -> IncomeCycleStatus.UPCOMING
            todayDay < effectiveStart -> IncomeCycleStatus.UPCOMING
            todayDay in effectiveStart..effectiveEnd -> IncomeCycleStatus.IN_WINDOW
            else -> IncomeCycleStatus.OVERDUE
        }

        return IncomeSourceStatusSummary(
            source = source,
            cyclePayments = cyclePayments,
            receivedThisMonth = receivedThisMonth,
            varianceAmount = varianceAmount,
            cycleStatus = status,
            windowLabel = windowLabel,
            daysUntilNextWindow = daysUntilNextWindow
        )
    }

    private fun computeDaysUntilNextWindow(
        effectiveStart: Int,
        nowCal: Calendar,
        hasReceivedCurrentCycle: Boolean
    ): Int {
        val todayDay = nowCal.get(Calendar.DAY_OF_MONTH)
        val target = Calendar.getInstance().apply {
            timeInMillis = nowCal.timeInMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (hasReceivedCurrentCycle || todayDay > effectiveStart) {
                add(Calendar.MONTH, 1)
            }
            val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
            set(Calendar.DAY_OF_MONTH, effectiveStart.coerceAtMost(maxDay))
        }
        val todayMidnight = Calendar.getInstance().apply {
            timeInMillis = nowCal.timeInMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMillis = target.timeInMillis - todayMidnight.timeInMillis
        return Math.round(diffMillis / (24.0 * 60.0 * 60.0 * 1000.0)).toInt().coerceAtLeast(0)
    }

    private fun computeDaysUntilPeriodicWindow(
        periodDays: Int,
        latestPaymentMillis: Long?,
        nowCal: Calendar
    ): Int {
        if (latestPaymentMillis == null) return 0
        val nextCal = Calendar.getInstance().apply {
            timeInMillis = latestPaymentMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, periodDays)
        }
        val todayMidnight = Calendar.getInstance().apply {
            timeInMillis = nowCal.timeInMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMillis = nextCal.timeInMillis - todayMidnight.timeInMillis
        return Math.round(diffMillis / (24.0 * 60.0 * 60.0 * 1000.0)).toInt().coerceAtLeast(0)
    }

    private fun daysBetweenMidnights(fromMillis: Long, toMillis: Long): Int {
        val fromCal = Calendar.getInstance().apply {
            timeInMillis = fromMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val toCal = Calendar.getInstance().apply {
            timeInMillis = toMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMillis = toCal.timeInMillis - fromCal.timeInMillis
        return Math.round(diffMillis / (24.0 * 60.0 * 60.0 * 1000.0)).toInt().coerceAtLeast(0)
    }
}
