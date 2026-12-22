package com.rootlocalghost.finflow.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.rootlocalghost.finflow.domain.model.CategoryBudget

@Entity(
    tableName = "budgets",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["categoryId"], unique = true)]
)
data class Budget(
    @PrimaryKey
    val categoryId: Long,
    val monthlyLimit: Double,
    val warningThresholdPercent: Int = 80,
    val updatedAt: Long = System.currentTimeMillis()
)

fun Budget.toDomain(): CategoryBudget = CategoryBudget(
    categoryId = categoryId,
    monthlyLimit = monthlyLimit,
    warningThresholdPercent = warningThresholdPercent,
    updatedAt = updatedAt
)

fun CategoryBudget.toEntity(): Budget = Budget(
    categoryId = categoryId,
    monthlyLimit = monthlyLimit,
    warningThresholdPercent = warningThresholdPercent,
    updatedAt = updatedAt
)
