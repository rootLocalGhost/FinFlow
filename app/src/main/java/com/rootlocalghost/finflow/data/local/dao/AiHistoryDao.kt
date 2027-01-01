package com.rootlocalghost.finflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rootlocalghost.finflow.data.local.entity.AiChatMessageEntity
import com.rootlocalghost.finflow.data.local.entity.AiMemoryFactEntity
import com.rootlocalghost.finflow.data.local.entity.AiPinnedCardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AiHistoryDao {

    @Query("SELECT * FROM ai_memory_facts ORDER BY createdAt DESC")
    fun observeMemoryFacts(): Flow<List<AiMemoryFactEntity>>

    @Query("SELECT * FROM ai_memory_facts ORDER BY createdAt DESC")
    suspend fun getMemoryFactsOnce(): List<AiMemoryFactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemoryFact(fact: AiMemoryFactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemoryFacts(facts: List<AiMemoryFactEntity>)

    @Query("DELETE FROM ai_memory_facts WHERE id = :id")
    suspend fun deleteMemoryFact(id: String)

    @Query("DELETE FROM ai_memory_facts")
    suspend fun deleteAllMemoryFacts()

    @Query("SELECT * FROM ai_chat_messages ORDER BY timestamp ASC")
    suspend fun getChatMessagesOnce(): List<AiChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChatMessages(messages: List<AiChatMessageEntity>)

    @Query("DELETE FROM ai_chat_messages")
    suspend fun deleteAllChatMessages()

    @Query("SELECT * FROM ai_pinned_cards ORDER BY updatedAt DESC")
    fun observePinnedCards(): Flow<List<AiPinnedCardEntity>>

    @Query("SELECT * FROM ai_pinned_cards ORDER BY updatedAt DESC")
    suspend fun getPinnedCardsOnce(): List<AiPinnedCardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPinnedCard(card: AiPinnedCardEntity)

    @Query("DELETE FROM ai_pinned_cards WHERE id = :id")
    suspend fun deletePinnedCard(id: String)

    @Query("DELETE FROM ai_pinned_cards")
    suspend fun deleteAllPinnedCards()
}
