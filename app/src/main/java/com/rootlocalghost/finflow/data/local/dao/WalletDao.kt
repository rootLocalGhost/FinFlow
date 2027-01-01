package com.rootlocalghost.finflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.rootlocalghost.finflow.data.local.entity.WalletEntity
import com.rootlocalghost.finflow.data.local.entity.WalletTransferEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {

    @Query("SELECT * FROM wallets WHERE isArchived = 0 ORDER BY isDefault DESC, createdAt ASC")
    fun observeActiveWallets(): Flow<List<WalletEntity>>

    @Query("SELECT * FROM wallets ORDER BY isDefault DESC, createdAt ASC")
    fun observeAllWallets(): Flow<List<WalletEntity>>

    @Query("SELECT * FROM wallets ORDER BY isDefault DESC, createdAt ASC")
    suspend fun getAllWalletsOnce(): List<WalletEntity>

    @Query("SELECT COUNT(*) FROM wallets")
    suspend fun getWalletCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallet(wallet: WalletEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallets(wallets: List<WalletEntity>)

    @Update
    suspend fun updateWallet(wallet: WalletEntity)

    @Query("UPDATE wallets SET isDefault = CASE WHEN id = :walletId THEN 1 ELSE 0 END")
    suspend fun setDefaultWallet(walletId: Long)

    @Query("DELETE FROM wallets WHERE id = :walletId")
    suspend fun deleteWalletById(walletId: Long)

    @Query("DELETE FROM wallets")
    suspend fun deleteAllWallets()

    @Query("SELECT * FROM wallet_transfers ORDER BY timestamp DESC")
    fun observeAllTransfers(): Flow<List<WalletTransferEntity>>

    @Query("SELECT * FROM wallet_transfers ORDER BY timestamp DESC")
    suspend fun getAllTransfersOnce(): List<WalletTransferEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransfer(transfer: WalletTransferEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransfers(transfers: List<WalletTransferEntity>)

    @Query("DELETE FROM wallet_transfers WHERE id = :transferId")
    suspend fun deleteTransferById(transferId: Long)

    @Query("DELETE FROM wallet_transfers")
    suspend fun deleteAllTransfers()
}
