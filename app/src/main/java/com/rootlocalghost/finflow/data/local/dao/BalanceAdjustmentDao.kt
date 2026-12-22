package com.rootlocalghost.finflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rootlocalghost.finflow.data.local.entity.BalanceAdjustmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BalanceAdjustmentDao {

    @Query("SELECT * FROM balance_adjustments ORDER BY timestamp DESC, id DESC")
    fun observeAllAdjustments(): Flow<List<BalanceAdjustmentEntity>>

    @Query("SELECT * FROM balance_adjustments ORDER BY timestamp DESC")
    suspend fun getAllAdjustmentsOnce(): List<BalanceAdjustmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdjustment(adjustment: BalanceAdjustmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdjustments(adjustments: List<BalanceAdjustmentEntity>)

    @Query("DELETE FROM balance_adjustments WHERE id = :id")
    suspend fun deleteAdjustmentById(id: Long)

    @Query("DELETE FROM balance_adjustments")
    suspend fun deleteAllAdjustments()
}
