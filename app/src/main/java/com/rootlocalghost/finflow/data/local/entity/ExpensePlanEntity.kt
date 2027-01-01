package com.rootlocalghost.finflow.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.rootlocalghost.finflow.domain.model.ExpensePlan
import com.rootlocalghost.finflow.domain.model.ExpensePlanItem
import com.rootlocalghost.finflow.domain.model.PlanBucket
import com.rootlocalghost.finflow.domain.model.PlanVisualMode

@Entity(
    tableName = "expense_plans",
    indices = [
        Index(value = ["yearMonth"]),
        Index(value = ["isActive"])
    ]
)
data class ExpensePlanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val yearMonth: String,
    val totalBudgetAmount: Double,
    val sourceNote: String = "",
    val aiRationale: String = "",
    val visualMode: String = PlanVisualMode.PIE.name,
    val isApplied: Boolean = false,
    val isActive: Boolean = true,
    val refinementCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "expense_plan_items",
    foreignKeys = [
        ForeignKey(
            entity = ExpensePlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["planId"]),
        Index(value = ["categoryId"])
    ]
)
data class ExpensePlanItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val planId: Long,
    val label: String,
    val bucket: String = PlanBucket.NEEDS.name,
    val plannedAmount: Double,
    val categoryId: Long? = null,
    val colorHex: Long = 0xFFB8F229L,
    val sortOrder: Int = 0
)

data class ExpensePlanWithItemsDb(
    @Embedded val plan: ExpensePlanEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "planId"
    )
    val items: List<ExpensePlanItemEntity>
)

fun ExpensePlanItemEntity.toDomain(): ExpensePlanItem = ExpensePlanItem(
    id = id,
    planId = planId,
    label = label,
    bucket = runCatching { PlanBucket.valueOf(bucket) }.getOrDefault(PlanBucket.NEEDS),
    plannedAmount = plannedAmount,
    categoryId = categoryId,
    colorHex = colorHex,
    sortOrder = sortOrder
)

fun ExpensePlanItem.toEntity(planIdOverride: Long = planId): ExpensePlanItemEntity = ExpensePlanItemEntity(
    id = id,
    planId = planIdOverride,
    label = label.trim(),
    bucket = bucket.name,
    plannedAmount = plannedAmount.coerceAtLeast(0.0),
    categoryId = categoryId,
    colorHex = colorHex,
    sortOrder = sortOrder
)

fun ExpensePlanWithItemsDb.toDomain(): ExpensePlan = ExpensePlan(
    id = plan.id,
    title = plan.title,
    yearMonth = plan.yearMonth,
    totalBudgetAmount = plan.totalBudgetAmount,
    sourceNote = plan.sourceNote,
    aiRationale = plan.aiRationale,
    visualMode = runCatching { PlanVisualMode.valueOf(plan.visualMode) }.getOrDefault(PlanVisualMode.PIE),
    isApplied = plan.isApplied,
    isActive = plan.isActive,
    refinementCount = plan.refinementCount,
    createdAt = plan.createdAt,
    updatedAt = plan.updatedAt,
    items = items.sortedBy { it.sortOrder }.map { it.toDomain() }
)

fun ExpensePlan.toEntity(): ExpensePlanEntity = ExpensePlanEntity(
    id = id,
    title = title.trim(),
    yearMonth = yearMonth,
    totalBudgetAmount = totalBudgetAmount.coerceAtLeast(0.0),
    sourceNote = sourceNote.trim(),
    aiRationale = aiRationale.trim(),
    visualMode = visualMode.name,
    isApplied = isApplied,
    isActive = isActive,
    refinementCount = refinementCount,
    createdAt = createdAt,
    updatedAt = updatedAt
)
