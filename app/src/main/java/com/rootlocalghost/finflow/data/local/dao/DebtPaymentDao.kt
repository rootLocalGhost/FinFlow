package com.rootlocalghost.finflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rootlocalghost.finflow.data.local.entity.DebtPaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtPaymentDao {

    @Query("SELECT * FROM debt_payments ORDER BY paidAt DESC, id DESC")
    fun observeAllPayments(): Flow<List<DebtPaymentEntity>>

    @Query("SELECT * FROM debt_payments WHERE debtId = :debtId ORDER BY paidAt DESC, id DESC")
    fun observePaymentsForDebt(debtId: Long): Flow<List<DebtPaymentEntity>>

    @Query("SELECT * FROM debt_payments ORDER BY paidAt DESC")
    suspend fun getAllPaymentsOnce(): List<DebtPaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: DebtPaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayments(payments: List<DebtPaymentEntity>)

    @Query("SELECT * FROM debt_payments WHERE debtId = :debtId ORDER BY paidAt DESC, id DESC")
    suspend fun getPaymentsForDebtOnce(debtId: Long): List<DebtPaymentEntity>

    @Query("DELETE FROM debt_payments WHERE debtId = :debtId")
    suspend fun deletePaymentsForDebt(debtId: Long)

    @Query("DELETE FROM debt_payments WHERE id = :id")
    suspend fun deletePaymentById(id: Long)

    @Query("DELETE FROM debt_payments")
    suspend fun deleteAllPayments()
}
