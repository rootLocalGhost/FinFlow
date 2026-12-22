package com.rootlocalghost.finflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rootlocalghost.finflow.data.local.entity.BudgetAlertStateEntity

@Dao
interface BudgetAlertStateDao {

    @Query("SELECT * FROM budget_alert_states WHERE categoryId = :categoryId AND yearMonth = :yearMonth LIMIT 1")
    suspend fun getState(categoryId: Long, yearMonth: String): BudgetAlertStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertState(state: BudgetAlertStateEntity)

    @Query("DELETE FROM budget_alert_states")
    suspend fun deleteAllStates()
}
