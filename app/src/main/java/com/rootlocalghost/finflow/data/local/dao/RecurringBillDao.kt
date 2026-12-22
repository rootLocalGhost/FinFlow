package com.rootlocalghost.finflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.rootlocalghost.finflow.data.local.entity.RecurringBillEntity
import com.rootlocalghost.finflow.data.local.entity.RecurringBillWithCategoryRelation
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringBillDao {

    @Transaction
    @Query("SELECT * FROM recurring_bills ORDER BY isActive DESC, dueDayOfMonth ASC, id ASC")
    fun observeAllBillsWithCategory(): Flow<List<RecurringBillWithCategoryRelation>>

    @Query("SELECT * FROM recurring_bills ORDER BY dueDayOfMonth ASC, id ASC")
    suspend fun getAllBillsOnce(): List<RecurringBillEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: RecurringBillEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBills(bills: List<RecurringBillEntity>)

    @Update
    suspend fun updateBill(bill: RecurringBillEntity)

    @Query("UPDATE recurring_bills SET lastLoggedYearMonth = :yearMonth WHERE id = :billId")
    suspend fun markLoggedForYearMonth(billId: Long, yearMonth: String)

    @Query("DELETE FROM recurring_bills WHERE id = :id")
    suspend fun deleteBillById(id: Long)

    @Query("DELETE FROM recurring_bills")
    suspend fun deleteAllBills()
}
