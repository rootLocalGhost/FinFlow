package com.rootlocalghost.finflow

import com.rootlocalghost.finflow.domain.model.IncomeFrequency
import com.rootlocalghost.finflow.domain.model.IncomeSource
import com.rootlocalghost.finflow.domain.util.IncomeScheduleCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class IncomeScheduleProjectionTest {

    @Test
    fun projectsActiveMonthlyAndWeeklySourcesAndExcludesPaused() {
        val sources = listOf(
            IncomeSource(id = 1, name = "Salary", expectedAmount = 30_000.0, expectedStartDay = 1, expectedEndDay = 5, frequency = IncomeFrequency.MONTHLY, isActive = true),
            IncomeSource(id = 2, name = "Tutoring", expectedAmount = 2_000.0, expectedStartDay = 1, expectedEndDay = 1, frequency = IncomeFrequency.WEEKLY, isActive = true),
            IncomeSource(id = 3, name = "Old Gig", expectedAmount = 10_000.0, isActive = false)
        )

        val projection = IncomeScheduleCalculator.projectMonthIncome(
            sources = sources,
            allPayments = emptyList(),
            targetYear = 2027,
            targetMonth = Calendar.JANUARY
        )

        assertEquals(2, projection.items.size)
        assertTrue(projection.items.none { it.sourceName == "Old Gig" })
        // Jan 2027 has 31 days -> weekly starting day 1 gives 5 occurrences (1, 8, 15, 22, 29)
        assertEquals(40_000.0, projection.totalProjectedIncome, 0.01)
    }
}
