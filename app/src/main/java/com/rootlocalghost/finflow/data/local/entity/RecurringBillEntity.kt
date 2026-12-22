package com.rootlocalghost.finflow.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.rootlocalghost.finflow.domain.model.RecurringBill
import com.rootlocalghost.finflow.domain.model.RecurringBillWithCategory

@Entity(
    tableName = "recurring_bills",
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
        Index(value = ["isActive"])
    ]
)
data class RecurringBillEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val amount: Double,
    val categoryId: Long,
    val dueDayOfMonth: Int = 1,
    val note: String = "",
    val autoLogEnabled: Boolean = true,
    val isActive: Boolean = true,
    val lastLoggedYearMonth: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class RecurringBillWithCategoryRelation(
    @Embedded val bill: RecurringBillEntity,
    @Relation(
        parentColumn = "categoryId",
        entityColumn = "id"
    )
    val category: CategoryEntity
)

fun RecurringBillEntity.toDomain(): RecurringBill = RecurringBill(
    id = id,
    title = title,
    amount = amount,
    categoryId = categoryId,
    dueDayOfMonth = dueDayOfMonth,
    note = note,
    autoLogEnabled = autoLogEnabled,
    isActive = isActive,
    lastLoggedYearMonth = lastLoggedYearMonth,
    createdAt = createdAt
)

fun RecurringBill.toEntity(): RecurringBillEntity = RecurringBillEntity(
    id = id,
    title = title,
    amount = amount,
    categoryId = categoryId,
    dueDayOfMonth = dueDayOfMonth,
    note = note,
    autoLogEnabled = autoLogEnabled,
    isActive = isActive,
    lastLoggedYearMonth = lastLoggedYearMonth,
    createdAt = createdAt
)

fun RecurringBillWithCategoryRelation.toDomain(): RecurringBillWithCategory =
    RecurringBillWithCategory(
        bill = bill.toDomain(),
        category = category.toDomain()
    )
