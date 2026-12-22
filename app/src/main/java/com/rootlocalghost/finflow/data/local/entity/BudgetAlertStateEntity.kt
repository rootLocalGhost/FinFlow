package com.rootlocalghost.finflow.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "budget_alert_states",
    primaryKeys = ["categoryId", "yearMonth"],
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["categoryId"]),
        Index(value = ["yearMonth"])
    ]
)
data class BudgetAlertStateEntity(
    val categoryId: Long,
    val yearMonth: String,
    val lastNotifiedRank: Int = 0, // 0 = NONE, 1 = WARNING_80, 2 = EXCEEDED_100
    val updatedAt: Long = System.currentTimeMillis()
)
