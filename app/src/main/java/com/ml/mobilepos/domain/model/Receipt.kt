package com.ml.mobilepos.domain.model

import com.ml.mobilepos.data.database.entities.TransactionItem

data class Receipt(
    val transactionId: String,
    val businessName: String,
    val businessAddress: String,
    val businessPhone: String,
    val items: List<TransactionItem>,
    val totalAmount: Double,
    val timestamp: Long,
    val formattedDate: String
)