package com.rootlocalghost.finflow.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.rootlocalghost.finflow.domain.model.DebtDirection
import com.rootlocalghost.finflow.domain.model.DebtOwed

@Entity(
    tableName = "debts",
    indices = [
        Index(value = ["direction"]),
        Index(value = ["isSettled"]),
        Index(value = ["createdAt"])
    ]
)
data class Debt(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val personName: String,
    val totalAmount: Double,
    val paidAmount: Double = 0.0,
    val direction: DebtDirection = DebtDirection.OWED_BY_OTHERS,
    val note: String = "",
    val dueDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isSettled: Boolean = false
)

fun Debt.toDomain(): DebtOwed = DebtOwed(
    id = id,
    personName = personName,
    totalAmount = totalAmount,
    paidAmount = paidAmount,
    direction = direction,
    note = note,
    dueDate = dueDate,
    createdAt = createdAt,
    isSettled = isSettled
)

fun DebtOwed.toEntity(): Debt = Debt(
    id = id,
    personName = personName,
    totalAmount = totalAmount,
    paidAmount = paidAmount,
    direction = direction,
    note = note,
    dueDate = dueDate,
    createdAt = createdAt,
    isSettled = isSettled
)
