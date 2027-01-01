package com.rootlocalghost.finflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.rootlocalghost.finflow.data.local.entity.ExpensePlanEntity
import com.rootlocalghost.finflow.data.local.entity.ExpensePlanItemEntity
import com.rootlocalghost.finflow.data.local.entity.ExpensePlanWithItemsDb
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpensePlanDao {

    @Transaction
    @Query("SELECT * FROM expense_plans ORDER BY isActive DESC, updatedAt DESC")
    fun observeAllPlansWithItems(): Flow<List<ExpensePlanWithItemsDb>>

    @Transaction
    @Query("SELECT * FROM expense_plans WHERE isActive = 1 ORDER BY updatedAt DESC LIMIT 1")
    fun observeActivePlanWithItems(): Flow<ExpensePlanWithItemsDb?>

    @Transaction
    @Query("SELECT * FROM expense_plans WHERE isActive = 1 ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getActivePlanWithItemsOnce(): ExpensePlanWithItemsDb?

    @Transaction
    @Query("SELECT * FROM expense_plans WHERE id = :planId LIMIT 1")
    suspend fun getPlanWithItemsById(planId: Long): ExpensePlanWithItemsDb?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: ExpensePlanEntity): Long

    @Update
    suspend fun updatePlan(plan: ExpensePlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<ExpensePlanItemEntity>)

    @Query("DELETE FROM expense_plan_items WHERE planId = :planId")
    suspend fun deleteItemsForPlan(planId: Long)

    @Query("UPDATE expense_plans SET isActive = 0 WHERE id != :activePlanId")
    suspend fun deactivateOtherPlans(activePlanId: Long)

    @Query("UPDATE expense_plans SET isActive = 1, updatedAt = :updatedAt WHERE id = :planId")
    suspend fun markPlanActive(planId: Long, updatedAt: Long)

    @Query("UPDATE expense_plans SET isActive = 0, updatedAt = :updatedAt WHERE id = :planId")
    suspend fun deactivatePlan(planId: Long, updatedAt: Long)

    @Query("UPDATE expense_plans SET isApplied = 1, updatedAt = :updatedAt WHERE id = :planId")
    suspend fun markPlanApplied(planId: Long, updatedAt: Long)

    @Query("DELETE FROM expense_plans WHERE id = :planId")
    suspend fun deletePlanById(planId: Long)

    @Transaction
    @Query("SELECT * FROM expense_plans ORDER BY isActive DESC, updatedAt DESC")
    suspend fun getAllPlansWithItemsOnce(): List<ExpensePlanWithItemsDb>

    @Query("DELETE FROM expense_plans")
    suspend fun deleteAllPlans()

    @Transaction
    suspend fun savePlanWithItems(
        plan: ExpensePlanEntity,
        items: List<ExpensePlanItemEntity>,
        makeActive: Boolean
    ): Long {
        val savedId = if (plan.id == 0L) {
            insertPlan(plan)
        } else {
            updatePlan(plan)
            plan.id
        }
        deleteItemsForPlan(savedId)
        if (items.isNotEmpty()) {
            insertItems(items.mapIndexed { idx, item -> item.copy(id = 0L, planId = savedId, sortOrder = idx) })
        }
        if (makeActive) {
            deactivateOtherPlans(savedId)
        }
        return savedId
    }
}
