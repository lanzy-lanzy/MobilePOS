package com.ml.mobilepos.data.database.dao

import androidx.room.*
import com.ml.mobilepos.data.database.entities.Item
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    
    @Query("SELECT * FROM items ORDER BY name ASC")
    fun getAllItems(): Flow<List<Item>>
    
    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getItemById(id: String): Item?
    
    @Query("SELECT * FROM items WHERE qrCode = :qrCode")
    suspend fun getItemByQrCode(qrCode: String): Item?
    
    @Query("SELECT * FROM items WHERE name LIKE '%' || :searchQuery || '%' OR category LIKE '%' || :searchQuery || '%' ORDER BY name ASC")
    fun searchItems(searchQuery: String): Flow<List<Item>>
    
    @Query("SELECT * FROM items WHERE category = :category ORDER BY name ASC")
    fun getItemsByCategory(category: String): Flow<List<Item>>
    
    @Query("SELECT * FROM items WHERE quantity <= :threshold ORDER BY quantity ASC")
    fun getLowStockItems(threshold: Int = 5): Flow<List<Item>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: Item)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<Item>)
    
    @Update
    suspend fun updateItem(item: Item)
    
    @Delete
    suspend fun deleteItem(item: Item)
    
    @Query("DELETE FROM items WHERE id = :id")
    suspend fun deleteItemById(id: String)
    
    @Query("UPDATE items SET quantity = quantity - :soldQuantity, updatedAt = :timestamp WHERE id = :itemId")
    suspend fun reduceItemQuantity(itemId: String, soldQuantity: Int, timestamp: Long = System.currentTimeMillis())
    
    @Query("SELECT COUNT(*) FROM items")
    suspend fun getItemCount(): Int
    
    @Query("SELECT DISTINCT category FROM items ORDER BY category ASC")
    fun getAllCategories(): Flow<List<String>>
}