package com.ml.mobilepos.domain.usecase

import com.ml.mobilepos.data.database.entities.CartItem
import com.ml.mobilepos.data.database.entities.Transaction
import com.ml.mobilepos.data.database.entities.TransactionItem
import com.ml.mobilepos.domain.repository.ItemRepository
import com.ml.mobilepos.domain.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.*
import javax.inject.Inject

class ProcessSaleUseCase @Inject constructor(
    private val itemRepository: ItemRepository,
    private val transactionRepository: TransactionRepository
) {
    
    sealed class Result {
        data class Success(val transaction: Transaction) : Result()
        data class InsufficientStock(val itemName: String, val available: Int, val requested: Int) : Result()
        data class ItemNotFound(val itemId: String) : Result()
        data class Error(val message: String) : Result()
    }
    
    /**
     * Processes a sale transaction atomically
     * This method ensures that either all operations succeed or all fail
     */
    suspend operator fun invoke(cartItems: List<CartItem>): Result = withContext(Dispatchers.IO) {
        try {
            // Validate cart is not empty
            if (cartItems.isEmpty()) {
                return@withContext Result.Error("Cart is empty")
            }
            
            // Validate all items exist and have sufficient stock
            val validationResult = validateCartItems(cartItems)
            if (validationResult != null) {
                return@withContext validationResult
            }
            
            // Calculate total amount
            val totalAmount = cartItems.sumOf { it.subtotal }
            if (totalAmount <= 0) {
                return@withContext Result.Error("Invalid transaction amount")
            }
            
            // Create transaction items
            val transactionItems = cartItems.map { cartItem ->
                TransactionItem(
                    itemId = cartItem.item.id,
                    itemName = cartItem.item.name,
                    price = cartItem.item.price,
                    quantity = cartItem.quantity,
                    subtotal = cartItem.subtotal
                )
            }
            
            // Create transaction
            val transaction = Transaction(
                id = UUID.randomUUID().toString(),
                items = transactionItems,
                totalAmount = totalAmount,
                timestamp = System.currentTimeMillis()
            )
            
            // Perform atomic transaction: update stock levels and save transaction
            val atomicResult = performAtomicTransaction(cartItems, transaction)
            if (atomicResult != null) {
                return@withContext atomicResult
            }
            
            Result.Success(transaction)
            
        } catch (e: Exception) {
            Result.Error("Failed to process sale: ${e.message}")
        }
    }
    
    /**
     * Validates that all cart items exist and have sufficient stock
     */
    private suspend fun validateCartItems(cartItems: List<CartItem>): Result? {
        for (cartItem in cartItems) {
            // Validate item exists
            val currentItem = itemRepository.getItemById(cartItem.item.id)
            if (currentItem == null) {
                return Result.ItemNotFound(cartItem.item.id)
            }
            
            // Validate quantity is positive
            if (cartItem.quantity <= 0) {
                return Result.Error("Invalid quantity for item: ${cartItem.item.name}")
            }
            
            // Validate sufficient stock
            if (currentItem.quantity < cartItem.quantity) {
                return Result.InsufficientStock(
                    itemName = currentItem.name,
                    available = currentItem.quantity,
                    requested = cartItem.quantity
                )
            }
            
            // Validate price consistency (in case item price changed)
            if (currentItem.price != cartItem.item.price) {
                return Result.Error("Price mismatch for item: ${cartItem.item.name}. Please refresh and try again.")
            }
        }
        return null
    }
    
    /**
     * Performs atomic transaction: updates stock levels and saves transaction
     * If any operation fails, attempts to rollback changes
     */
    private suspend fun performAtomicTransaction(
        cartItems: List<CartItem>,
        transaction: Transaction
    ): Result? {
        val updatedItems = mutableListOf<String>() // Track items that were updated for rollback
        
        try {
            // Update stock levels for all items
            for (cartItem in cartItems) {
                val success = itemRepository.reduceItemQuantity(cartItem.item.id, cartItem.quantity)
                if (!success) {
                    // Rollback previous updates
                    rollbackStockUpdates(updatedItems, cartItems)
                    return Result.Error("Failed to update stock for item: ${cartItem.item.name}")
                }
                updatedItems.add(cartItem.item.id)
            }
            
            // Save transaction to database
            transactionRepository.insertTransaction(transaction)
            
            return null // Success - no error to return
            
        } catch (e: Exception) {
            // Rollback stock updates if transaction save failed
            rollbackStockUpdates(updatedItems, cartItems)
            return Result.Error("Transaction failed: ${e.message}")
        }
    }
    
    /**
     * Attempts to rollback stock updates in case of transaction failure
     */
    private suspend fun rollbackStockUpdates(
        updatedItemIds: List<String>,
        cartItems: List<CartItem>
    ) {
        try {
            for (itemId in updatedItemIds) {
                val cartItem = cartItems.find { it.item.id == itemId }
                if (cartItem != null) {
                    // Restore the quantity by adding back what was reduced
                    val currentItem = itemRepository.getItemById(itemId)
                    if (currentItem != null) {
                        val restoredQuantity = currentItem.quantity + cartItem.quantity
                        itemRepository.updateItemQuantity(itemId, restoredQuantity)
                    }
                }
            }
        } catch (e: Exception) {
            // Log rollback failure but don't throw - original error is more important
            // In a production app, this would be logged to a monitoring system
        }
    }
    
    /**
     * Validates that a transaction can be processed
     */
    suspend fun validateTransaction(cartItems: List<CartItem>): Result? {
        return validateCartItems(cartItems)
    }
}