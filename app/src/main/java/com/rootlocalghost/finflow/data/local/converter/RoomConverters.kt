package com.rootlocalghost.finflow.data.local.converter

import androidx.room.TypeConverter
import com.rootlocalghost.finflow.domain.model.DebtDirection
import com.rootlocalghost.finflow.domain.model.IncomeFrequency
import com.rootlocalghost.finflow.domain.model.TransactionType

class RoomConverters {

    @TypeConverter
    fun fromTransactionType(type: TransactionType): String = type.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType =
        runCatching { TransactionType.valueOf(value) }.getOrDefault(TransactionType.EXPENSE)

    @TypeConverter
    fun fromDebtDirection(direction: DebtDirection): String = direction.name

    @TypeConverter
    fun toDebtDirection(value: String): DebtDirection =
        runCatching { DebtDirection.valueOf(value) }.getOrDefault(DebtDirection.OWED_BY_OTHERS)

    @TypeConverter
    fun fromIncomeFrequency(frequency: IncomeFrequency): String = frequency.name

    @TypeConverter
    fun toIncomeFrequency(value: String): IncomeFrequency =
        runCatching { IncomeFrequency.valueOf(value) }.getOrDefault(IncomeFrequency.MONTHLY)
}
