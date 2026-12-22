package com.rootlocalghost.finflow.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.rootlocalghost.finflow.domain.model.IncomeFrequency
import com.rootlocalghost.finflow.domain.model.IncomeSource

@Entity(
    tableName = "income_sources",
    indices = [Index(value = ["isActive"]), Index(value = ["createdAt"])]
)
data class IncomeSourceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val expectedAmount: Double,
    val expectedStartDay: Int = 1,
    val expectedEndDay: Int = 5,
    val frequency: IncomeFrequency = IncomeFrequency.MONTHLY,
    val note: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

fun IncomeSourceEntity.toDomain(): IncomeSource = IncomeSource(
    id = id,
    name = name,
    expectedAmount = expectedAmount,
    expectedStartDay = expectedStartDay,
    expectedEndDay = expectedEndDay,
    frequency = frequency,
    note = note,
    isActive = isActive,
    createdAt = createdAt
)

fun IncomeSource.toEntity(): IncomeSourceEntity = IncomeSourceEntity(
    id = id,
    name = name,
    expectedAmount = expectedAmount,
    expectedStartDay = expectedStartDay,
    expectedEndDay = expectedEndDay,
    frequency = frequency,
    note = note,
    isActive = isActive,
    createdAt = createdAt
)
