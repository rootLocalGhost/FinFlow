package com.rootlocalghost.finflow.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.rootlocalghost.finflow.domain.model.IncomeSourcePayment

@Entity(
    tableName = "income_source_payments",
    foreignKeys = [
        ForeignKey(
            entity = IncomeSourceEntity::class,
            parentColumns = ["id"],
            childColumns = ["sourceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sourceId"]),
        Index(value = ["receivedAt"])
    ]
)
data class IncomeSourcePaymentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val sourceId: Long,
    val amount: Double,
    val receivedAt: Long = System.currentTimeMillis(),
    val note: String = "",
    val linkedTransactionId: Long? = null
)

fun IncomeSourcePaymentEntity.toDomain(): IncomeSourcePayment = IncomeSourcePayment(
    id = id,
    sourceId = sourceId,
    amount = amount,
    receivedAt = receivedAt,
    note = note,
    linkedTransactionId = linkedTransactionId
)

fun IncomeSourcePayment.toEntity(): IncomeSourcePaymentEntity = IncomeSourcePaymentEntity(
    id = id,
    sourceId = sourceId,
    amount = amount,
    receivedAt = receivedAt,
    note = note,
    linkedTransactionId = linkedTransactionId
)
