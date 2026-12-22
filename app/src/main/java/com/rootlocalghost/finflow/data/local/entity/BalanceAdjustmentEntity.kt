package com.rootlocalghost.finflow.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.rootlocalghost.finflow.domain.model.BalanceAdjustment

@Entity(
    tableName = "balance_adjustments",
    indices = [Index(value = ["timestamp"])]
)
data class BalanceAdjustmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val deltaAmount: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

fun BalanceAdjustmentEntity.toDomain(): BalanceAdjustment = BalanceAdjustment(
    id = id,
    deltaAmount = deltaAmount,
    note = note,
    timestamp = timestamp
)

fun BalanceAdjustment.toEntity(): BalanceAdjustmentEntity = BalanceAdjustmentEntity(
    id = id,
    deltaAmount = deltaAmount,
    note = note,
    timestamp = timestamp
)
