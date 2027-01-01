package com.rootlocalghost.finflow

import com.rootlocalghost.finflow.domain.model.ExpensePlan
import com.rootlocalghost.finflow.domain.model.ExpensePlanItem
import com.rootlocalghost.finflow.domain.model.ExpensePlanItemWithActual
import com.rootlocalghost.finflow.domain.model.ExpensePlanWithActuals
import com.rootlocalghost.finflow.domain.model.PlanBucket
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpensePlanCalculationTest {

    @Test
    fun calculatesPlannedVsActualTotalsAndOverBudgetFlag() {
        val plan = ExpensePlan(
            id = 1,
            title = "January Plan",
            yearMonth = "2027-01",
            totalBudgetAmount = 10_000.0,
            items = listOf(
                ExpensePlanItem(label = "Food", bucket = PlanBucket.NEEDS, plannedAmount = 4_000.0),
                ExpensePlanItem(label = "Savings", bucket = PlanBucket.SAVINGS, plannedAmount = 6_000.0)
            )
        )
        val withActuals = ExpensePlanWithActuals(
            plan = plan,
            items = listOf(
                ExpensePlanItemWithActual(plan.items[0], actualAmount = 4_500.0),
                ExpensePlanItemWithActual(plan.items[1], actualAmount = 3_000.0)
            )
        )

        assertEquals(10_000.0, withActuals.totalPlanned, 0.01)
        assertEquals(7_500.0, withActuals.totalActual, 0.01)
        assertEquals(2_500.0, withActuals.totalRemaining, 0.01)
        assertTrue(withActuals.items[0].isOverBudget)
        assertFalse(withActuals.items[1].isOverBudget)
    }
}
