package com.ml.mobilepos.domain.usecase

import com.ml.mobilepos.data.database.entities.Item
import com.ml.mobilepos.domain.repository.ItemRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.*
import javax.inject.Inject

class ManageInventoryUseCase @Inject constructor(
    private val itemRepository: ItemRepository
) {
    
    data class ItemRequest(
        val name: String,
        val category: String,
        val price: Double,
        val quantity: Int,
        val qrCode: String? = null
    )
    
    sealed class Result {
        data class Success(val item: Item) : Result()
        data class ValidationError(val field: String, val message: String) : Result()
        data class ItemNotFound(val itemId: String) : Result()
        data class Error(val message: String) : Result()
    }
    
    suspend fun createItem(request: ItemRequest): Result = withContext(Dispatchers.IO) {
        try {
            // Validate input data
            val validationResult = validateItemRequest(request)
            if (validationResult != null) {
                return@withContext validationResult
            }
            
            // Generate QR code if not provided
            val qrCode = request.qrCode ?: generateQrCode()
            
            // Create item
            val item = Item(
                id = UUID.randomUUID().toString(),
                name = request.name.trim(),
                category = request.category.trim(),
                price = request.price,
                quantity = request.quantity,
                qrCode = qrCode,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            
            // Save item
            itemRepository.insertItem(item)
            
            Result.Success(item)
            
        } catch (e: Exception) {
            Result.Error("Failed to create item: ${e.message}")
        }
    }
    
    suspend fun updateItem(itemId: String, request: ItemRequest): Result = withContext(Dispatchers.IO) {
        try {
            // Validate input data
            val validationResult = validateItemRequest(request)
            if (validationResult != null) {
                return@withContext validationResult
            }
            
            // Get existing item
            val existingItem = itemRepository.getItemById(itemId)
            if (existingItem == null) {
                return@withContext Result.ItemNotFound(itemId)
            }
            
            // Update item
            val updatedItem = existingItem.copy(
                name = request.name.trim(),
                category = request.category.trim(),
                price = request.price,
                quantity = request.quantity,
                qrCode = request.qrCode ?: existingItem.qrCode,
                updatedAt = System.currentTimeMillis()
            )
            
            // Save updated item
            itemRepository.updateItem(updatedItem)
            
            Result.Success(updatedItem)
            
        } catch (e: Exception) {
            Result.Error("Failed to update item: ${e.message}")
        }
    }
    
    suspend fun deleteItem(itemId: String): Result = withContext(Dispatchers.IO) {
        try {
            val item = itemRepository.getItemById(itemId)
            if (item == null) {
                return@withContext Result.ItemNotFound(itemId)
            }
            
            itemRepository.deleteItem(item)
            Result.Success(item)
            
        } catch (e: Exception) {
            Result.Error("Failed to delete item: ${e.message}")
        }
    }
    
    suspend fun updateItemQuantity(itemId: String, newQuantity: Int): Result = withContext(Dispatchers.IO) {
        try {
            if (newQuantity < 0) {
                return@withContext Result.ValidationError("quantity", "Quantity cannot be negative")
            }
            
            val success = itemRepository.updateItemQuantity(itemId, newQuantity)
            if (success) {
                val updatedItem = itemRepository.getItemById(itemId)
                if (updatedItem != null) {
                    Result.Success(updatedItem)
                } else {
                    Result.ItemNotFound(itemId)
                }
            } else {
                Result.ItemNotFound(itemId)
            }
            
        } catch (e: Exception) {
            Result.Error("Failed to update item quantity: ${e.message}")
        }
    }
    
    fun getAllItems(): Flow<List<Item>> {
        return itemRepository.getAllItems()
    }
    
    fun getLowStockItems(threshold: Int = 5): Flow<List<Item>> {
        return itemRepository.getLowStockItems(threshold)
    }
    
    fun searchItems(query: String): Flow<List<Item>> {
        return itemRepository.searchItems(query)
    }
    
    suspend fun getItemById(itemId: String): Item? {
        return itemRepository.getItemById(itemId)
    }
    
    private fun validateItemRequest(request: ItemRequest): Result.ValidationError? {
        if (request.name.isBlank()) {
            return Result.ValidationError("name", "Item name is required")
        }
        
        if (request.category.isBlank()) {
            return Result.ValidationError("category", "Category is required")
        }
        
        if (request.price <= 0) {
            return Result.ValidationError("price", "Price must be greater than 0")
        }
        
        if (request.quantity < 0) {
            return Result.ValidationError("quantity", "Quantity cannot be negative")
        }
        
        return null
    }
    
    private fun generateQrCode(): String {
        // Generate a unique QR code string
        return "QR_${UUID.randomUUID().toString().replace("-", "").uppercase()}"
    }
}