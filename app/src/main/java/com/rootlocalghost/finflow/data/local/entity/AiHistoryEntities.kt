package com.rootlocalghost.finflow.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ai_memory_facts",
    indices = [
        Index(value = ["category"]),
        Index(value = ["createdAt"])
    ]
)
data class AiMemoryFactEntity(
    @PrimaryKey
    val id: String,
    val text: String,
    val category: String = "general",
    val source: String = "user",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "ai_chat_messages",
    indices = [
        Index(value = ["timestamp"])
    ]
)
data class AiChatMessageEntity(
    @PrimaryKey
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val executedActionsJson: String = "[]",
    val metaBadge: String? = null
)

@Entity(
    tableName = "ai_pinned_cards",
    indices = [
        Index(value = ["updatedAt"])
    ]
)
data class AiPinnedCardEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val markdown: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
