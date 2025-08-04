package com.ml.mobilepos.data.database.entities

data class TransactionItem(
    val itemId: String,
    val itemName: String,
    val price: Double,
    val quantity: Int,
    val subtotal: Double = price * quantity
)