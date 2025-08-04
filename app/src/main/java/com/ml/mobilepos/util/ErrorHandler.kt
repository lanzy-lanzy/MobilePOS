package com.ml.mobilepos.util

import com.ml.mobilepos.domain.usecase.ProcessSaleUseCase

/**
 * Centralized error handling utility for the POS system
 */
object ErrorHandler {
    
    /**
     * Converts ProcessSaleUseCase.Result to user-friendly error messages
     */
    fun getErrorMessage(result: ProcessSaleUseCase.Result): String? {
        return when (result) {
            is ProcessSaleUseCase.Result.Success -> null
            is ProcessSaleUseCase.Result.InsufficientStock -> {
                "Insufficient stock for ${result.itemName}.\nAvailable: ${result.available}, Requested: ${result.requested}"
            }
            is ProcessSaleUseCase.Result.ItemNotFound -> {
                "Item not found. Please refresh and try again."
            }
            is ProcessSaleUseCase.Result.Error -> {
                result.message
            }
        }
    }
    
    /**
     * Gets user-friendly error message for common POS operations
     */
    fun getOperationErrorMessage(operation: String, error: Throwable): String {
        return when (operation) {
            "checkout" -> "Checkout failed: ${error.message ?: "Unknown error"}"
            "qr_scan" -> "QR scan failed: ${error.message ?: "Unknown error"}"
            "add_to_cart" -> "Failed to add item to cart: ${error.message ?: "Unknown error"}"
            "update_quantity" -> "Failed to update quantity: ${error.message ?: "Unknown error"}"
            "remove_from_cart" -> "Failed to remove item: ${error.message ?: "Unknown error"}"
            else -> "Operation failed: ${error.message ?: "Unknown error"}"
        }
    }
    
    /**
     * Determines if an error is recoverable (user can retry)
     */
    fun isRecoverableError(result: ProcessSaleUseCase.Result): Boolean {
        return when (result) {
            is ProcessSaleUseCase.Result.Success -> true
            is ProcessSaleUseCase.Result.InsufficientStock -> true // User can adjust quantity
            is ProcessSaleUseCase.Result.ItemNotFound -> false // Requires refresh/rescan
            is ProcessSaleUseCase.Result.Error -> {
                // Check if error message indicates a recoverable issue
                val message = result.message.lowercase()
                when {
                    message.contains("network") -> true
                    message.contains("timeout") -> true
                    message.contains("connection") -> true
                    message.contains("price mismatch") -> true
                    else -> false
                }
            }
        }
    }
    
    /**
     * Gets suggested action for error recovery
     */
    fun getSuggestedAction(result: ProcessSaleUseCase.Result): String? {
        return when (result) {
            is ProcessSaleUseCase.Result.Success -> null
            is ProcessSaleUseCase.Result.InsufficientStock -> {
                "Adjust quantity to ${result.available} or less"
            }
            is ProcessSaleUseCase.Result.ItemNotFound -> {
                "Scan the item again or select manually"
            }
            is ProcessSaleUseCase.Result.Error -> {
                val message = result.message.lowercase()
                when {
                    message.contains("price mismatch") -> "Refresh item prices and try again"
                    message.contains("network") || message.contains("connection") -> "Check connection and retry"
                    message.contains("timeout") -> "Try again"
                    else -> "Contact support if problem persists"
                }
            }
        }
    }
}