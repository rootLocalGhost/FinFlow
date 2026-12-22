package com.rootlocalghost.finflow.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.rootlocalghost.finflow.domain.model.Transaction
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.model.TransactionWithCategory

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["categoryId"]),
        Index(value = ["timestamp"]),
        Index(value = ["type"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val amount: Double,
    val type: TransactionType,
    val categoryId: Long,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val refundOfTransactionId: Long? = null,
    val originalCurrencyCode: String? = null,
    val originalAmount: Double? = null,
    val exchangeRate: Double? = null
)

data class TransactionWithCategoryEntity(
    @Embedded val transaction: TransactionEntity,
    @Relation(
        parentColumn = "categoryId",
        entityColumn = "id"
    )
    val category: CategoryEntity
)

fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    amount = amount,
    type = type,
    categoryId = categoryId,
    note = note,
    timestamp = timestamp,
    createdAt = createdAt,
    refundOfTransactionId = refundOfTransactionId,
    originalCurrencyCode = originalCurrencyCode,
    originalAmount = originalAmount,
    exchangeRate = exchangeRate
)

fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    amount = amount,
    type = type,
    categoryId = categoryId,
    note = note,
    timestamp = timestamp,
    createdAt = createdAt,
    refundOfTransactionId = refundOfTransactionId,
    originalCurrencyCode = originalCurrencyCode,
    originalAmount = originalAmount,
    exchangeRate = exchangeRate
)

fun TransactionWithCategoryEntity.toDomain(): TransactionWithCategory = TransactionWithCategory(
    transaction = transaction.toDomain(),
    category = category.toDomain()
)
