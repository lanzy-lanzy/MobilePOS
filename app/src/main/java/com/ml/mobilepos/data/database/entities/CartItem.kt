package com.ml.mobilepos.data.database.entities

data class CartItem(
    val item: Item,
    val quantity: Int,
    val subtotal: Double = item.price * quantity
)