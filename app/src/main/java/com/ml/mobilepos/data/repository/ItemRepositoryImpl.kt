package com.ml.mobilepos.data.repository

import com.ml.mobilepos.data.database.dao.ItemDao
import com.ml.mobilepos.data.database.entities.Item
import com.ml.mobilepos.domain.repository.ItemRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ItemRepositoryImpl @Inject constructor(
    private val itemDao: ItemDao
) : ItemRepository {

    override fun getAllItems(): Flow<List<Item>> {
        return itemDao.getAllItems()
    }

    override suspend fun getItemById(id: String): Item? {
        return try {
            itemDao.getItemById(id)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getItemByQrCode(qrCode: String): Item? {
        return try {
            itemDao.getItemByQrCode(qrCode)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun insertItem(item: Item) {
        try {
            val updatedItem = item.copy(
                updatedAt = System.currentTimeMillis()
            )
            itemDao.insertItem(updatedItem)
        } catch (e: Exception) {
            throw Exception("Failed to insert item: ${e.message}")
        }
    }

    override suspend fun updateItem(item: Item) {
        try {
            val updatedItem = item.copy(
                updatedAt = System.currentTimeMillis()
            )
            itemDao.updateItem(updatedItem)
        } catch (e: Exception) {
            throw Exception("Failed to update item: ${e.message}")
        }
    }

    override suspend fun deleteItem(item: Item) {
        try {
            itemDao.deleteItem(item)
        } catch (e: Exception) {
            throw Exception("Failed to delete item: ${e.message}")
        }
    }

    override fun getLowStockItems(threshold: Int): Flow<List<Item>> {
        return itemDao.getLowStockItems(threshold)
    }

    override fun searchItems(query: String): Flow<List<Item>> {
        return itemDao.searchItems(query)
    }

    override suspend fun updateItemQuantity(itemId: String, newQuantity: Int): Boolean {
        return try {
            val item = itemDao.getItemById(itemId)
            if (item != null) {
                val updatedItem = item.copy(
                    quantity = newQuantity,
                    updatedAt = System.currentTimeMillis()
                )
                itemDao.updateItem(updatedItem)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun reduceItemQuantity(itemId: String, quantity: Int): Boolean {
        return try {
            val item = itemDao.getItemById(itemId)
            if (item != null && item.quantity >= quantity) {
                itemDao.reduceItemQuantity(itemId, quantity, System.currentTimeMillis())
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
}