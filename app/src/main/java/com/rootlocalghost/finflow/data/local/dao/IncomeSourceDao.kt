package com.rootlocalghost.finflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.rootlocalghost.finflow.data.local.entity.IncomeSourceEntity
import com.rootlocalghost.finflow.data.local.entity.IncomeSourcePaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IncomeSourceDao {

    @Query("SELECT * FROM income_sources ORDER BY isActive DESC, expectedStartDay ASC, name ASC")
    fun observeAllSources(): Flow<List<IncomeSourceEntity>>

    @Query("SELECT * FROM income_sources ORDER BY id ASC")
    suspend fun getAllSourcesOnce(): List<IncomeSourceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSource(source: IncomeSourceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSources(sources: List<IncomeSourceEntity>)

    @Update
    suspend fun updateSource(source: IncomeSourceEntity)

    @Query("DELETE FROM income_sources WHERE id = :id")
    suspend fun deleteSourceById(id: Long)

    @Query("DELETE FROM income_sources")
    suspend fun deleteAllSources()

    @Query("SELECT * FROM income_source_payments ORDER BY receivedAt DESC, id DESC")
    fun observeAllPayments(): Flow<List<IncomeSourcePaymentEntity>>

    @Query("SELECT * FROM income_source_payments ORDER BY receivedAt DESC")
    suspend fun getAllPaymentsOnce(): List<IncomeSourcePaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: IncomeSourcePaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayments(payments: List<IncomeSourcePaymentEntity>)

    @Query("SELECT * FROM income_source_payments WHERE id = :id LIMIT 1")
    suspend fun getPaymentByIdOnce(id: Long): IncomeSourcePaymentEntity?

    @Query("SELECT * FROM income_source_payments WHERE sourceId = :sourceId")
    suspend fun getPaymentsForSourceOnce(sourceId: Long): List<IncomeSourcePaymentEntity>

    @Query("DELETE FROM income_source_payments WHERE id = :id")
    suspend fun deletePaymentById(id: Long)

    @Query("DELETE FROM income_source_payments")
    suspend fun deleteAllPayments()
}
