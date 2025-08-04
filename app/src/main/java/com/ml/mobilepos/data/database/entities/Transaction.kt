package com.ml.mobilepos.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.ml.mobilepos.data.database.converters.TransactionItemConverter
import java.util.UUID

@Entity(tableName = "transactions")
@TypeConverters(TransactionItemConverter::class)
data class Transaction(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val items: List<TransactionItem>,
    val totalAmount: Double,
    val timestamp: Long = System.currentTimeMillis()
)