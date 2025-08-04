package com.ml.mobilepos.domain.repository

import com.ml.mobilepos.data.database.entities.Item
import kotlinx.coroutines.flow.Flow

interface ItemRepository {
    fun getAllItems(): Flow<List<Item>>
    suspend fun getItemById(id: String): Item?
    suspend fun getItemByQrCode(qrCode: String): Item?
    suspend fun insertItem(item: Item)
    suspend fun updateItem(item: Item)
    suspend fun deleteItem(item: Item)
    fun getLowStockItems(threshold: Int = 5): Flow<List<Item>>
    fun searchItems(query: String): Flow<List<Item>>
    suspend fun updateItemQuantity(itemId: String, newQuantity: Int): Boolean
    suspend fun reduceItemQuantity(itemId: String, quantity: Int): Boolean
}