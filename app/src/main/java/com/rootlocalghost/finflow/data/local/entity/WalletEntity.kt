package com.rootlocalghost.finflow.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.rootlocalghost.finflow.domain.model.Wallet
import com.rootlocalghost.finflow.domain.model.WalletTransfer
import com.rootlocalghost.finflow.domain.model.WalletType

@Entity(
    tableName = "wallets",
    indices = [
        Index(value = ["isDefault"]),
        Index(value = ["isArchived"])
    ]
)
data class WalletEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val type: String = WalletType.CASH.name,
    val initialBalance: Double = 0.0,
    val colorHex: Long = 0xFFB8F229L,
    val iconKey: String = "account_balance_wallet",
    val isDefault: Boolean = false,
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "wallet_transfers",
    foreignKeys = [
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["fromWalletId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["toWalletId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["fromWalletId"]),
        Index(value = ["toWalletId"]),
        Index(value = ["timestamp"])
    ]
)
data class WalletTransferEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val fromWalletId: Long,
    val toWalletId: Long,
    val amount: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

fun WalletEntity.toDomain(): Wallet = Wallet(
    id = id,
    name = name,
    type = runCatching { WalletType.valueOf(type) }.getOrDefault(WalletType.CASH),
    initialBalance = initialBalance,
    colorHex = colorHex,
    iconKey = iconKey,
    isDefault = isDefault,
    isArchived = isArchived,
    createdAt = createdAt
)

fun Wallet.toEntity(): WalletEntity = WalletEntity(
    id = id,
    name = name.trim(),
    type = type.name,
    initialBalance = initialBalance,
    colorHex = colorHex,
    iconKey = iconKey,
    isDefault = isDefault,
    isArchived = isArchived,
    createdAt = createdAt
)

fun WalletTransferEntity.toDomain(): WalletTransfer = WalletTransfer(
    id = id,
    fromWalletId = fromWalletId,
    toWalletId = toWalletId,
    amount = amount,
    note = note,
    timestamp = timestamp
)

fun WalletTransfer.toEntity(): WalletTransferEntity = WalletTransferEntity(
    id = id,
    fromWalletId = fromWalletId,
    toWalletId = toWalletId,
    amount = amount.coerceAtLeast(0.0),
    note = note.trim(),
    timestamp = timestamp
)
