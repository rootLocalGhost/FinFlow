package com.rootlocalghost.finflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.rootlocalghost.finflow.domain.model.Category
import com.rootlocalghost.finflow.domain.model.TransactionType

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val iconKey: String,
    val colorHex: Long,
    val type: TransactionType,
    val isDefault: Boolean = false
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    iconKey = iconKey,
    colorHex = colorHex,
    type = type,
    isDefault = isDefault
)

fun Category.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    iconKey = iconKey,
    colorHex = colorHex,
    type = type,
    isDefault = isDefault
)
