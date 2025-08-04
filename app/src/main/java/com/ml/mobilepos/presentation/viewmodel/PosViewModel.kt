package com.ml.mobilepos.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ml.mobilepos.data.database.entities.CartItem
import com.ml.mobilepos.data.database.entities.Item
import com.ml.mobilepos.data.database.entities.Transaction
import com.ml.mobilepos.domain.usecase.ProcessSaleUseCase
import com.ml.mobilepos.domain.usecase.ScanQrCodeUseCase
import com.ml.mobilepos.util.ErrorHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PosViewModel @Inject constructor(
    private val processSaleUseCase: ProcessSaleUseCase,
    private val scanQrCodeUseCase: ScanQrCodeUseCase
) : ViewModel() {

    // Cart state management
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _totalAmount = MutableStateFlow(0.0)
    val totalAmount: StateFlow<Double> = _totalAmount.asStateFlow()

    private val _cartItemCount = MutableStateFlow(0)
    val cartItemCount: StateFlow<Int> = _cartItemCount.asStateFlow()

    // UI state management
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    // Checkout state
    private val _isCheckoutInProgress = MutableStateFlow(false)
    val isCheckoutInProgress: StateFlow<Boolean> = _isCheckoutInProgress.asStateFlow()

    private val _lastTransaction = MutableStateFlow<Transaction?>(null)
    val lastTransaction: StateFlow<Transaction?> = _lastTransaction.asStateFlow()
    
    // Navigation events
    private val _navigateToReceipt = MutableStateFlow<String?>(null)
    val navigateToReceipt: StateFlow<String?> = _navigateToReceipt.asStateFlow()

    // QR scanning state
    private val _isQrScannerActive = MutableStateFlow(false)
    val isQrScannerActive: StateFlow<Boolean> = _isQrScannerActive.asStateFlow()

    private val _scannedItem = MutableStateFlow<Item?>(null)
    val scannedItem: StateFlow<Item?> = _scannedItem.asStateFlow()

    /**
     * Add item to cart or update quantity if item already exists
     * Requirements: 1.2, 1.3
     */
    fun addItemToCart(item: Item, quantity: Int = 1) {
        if (quantity <= 0) {
            _errorMessage.value = "Quantity must be greater than 0"
            return
        }

        if (item.quantity < quantity) {
            _errorMessage.value = "Insufficient stock. Available: ${item.quantity}"
            return
        }

        val currentCart = _cartItems.value.toMutableList()
        val existingItemIndex = currentCart.indexOfFirst { it.item.id == item.id }

        if (existingItemIndex != -1) {
            // Update existing item quantity
            val existingCartItem = currentCart[existingItemIndex]
            val newQuantity = existingCartItem.quantity + quantity

            if (item.quantity < newQuantity) {
                _errorMessage.value = "Insufficient stock. Available: ${item.quantity}, Requested: $newQuantity"
                return
            }

            currentCart[existingItemIndex] = existingCartItem.copy(
                quantity = newQuantity,
                subtotal = item.price * newQuantity
            )
        } else {
            // Add new item to cart
            currentCart.add(
                CartItem(
                    item = item,
                    quantity = quantity,
                    subtotal = item.price * quantity
                )
            )
        }

        _cartItems.value = currentCart
        updateCartTotals()
        _successMessage.value = "${item.name} added to cart"
        clearErrorMessage()
    }

    /**
     * Remove item from cart completely
     * Requirements: 1.3
     */
    fun removeItemFromCart(itemId: String) {
        val currentCart = _cartItems.value.toMutableList()
        val removedItem = currentCart.find { it.item.id == itemId }
        
        if (removedItem != null) {
            currentCart.removeAll { it.item.id == itemId }
            _cartItems.value = currentCart
            updateCartTotals()
            _successMessage.value = "${removedItem.item.name} removed from cart"
        }
    }

    /**
     * Update quantity of specific item in cart
     * Requirements: 1.3
     */
    fun updateItemQuantity(itemId: String, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeItemFromCart(itemId)
            return
        }

        val currentCart = _cartItems.value.toMutableList()
        val itemIndex = currentCart.indexOfFirst { it.item.id == itemId }

        if (itemIndex != -1) {
            val cartItem = currentCart[itemIndex]
            
            // Check stock availability
            if (cartItem.item.quantity < newQuantity) {
                _errorMessage.value = "Insufficient stock. Available: ${cartItem.item.quantity}"
                return
            }

            currentCart[itemIndex] = cartItem.copy(
                quantity = newQuantity,
                subtotal = cartItem.item.price * newQuantity
            )

            _cartItems.value = currentCart
            updateCartTotals()
            clearErrorMessage()
        }
    }

    /**
     * Clear all items from cart
     */
    fun clearCart() {
        _cartItems.value = emptyList()
        updateCartTotals()
        _successMessage.value = "Cart cleared"
    }

    /**
     * Process checkout and complete transaction
     * Requirements: 1.4, 1.5
     */
    fun processCheckout() {
        if (_cartItems.value.isEmpty()) {
            _errorMessage.value = "Cart is empty"
            return
        }

        if (_isCheckoutInProgress.value) {
            return // Prevent multiple simultaneous checkouts
        }

        viewModelScope.launch {
            _isCheckoutInProgress.value = true
            _isLoading.value = true
            clearMessages()

            try {
                val result = processSaleUseCase(_cartItems.value)
                when (result) {
                    is ProcessSaleUseCase.Result.Success -> {
                        _lastTransaction.value = result.transaction
                        _cartItems.value = emptyList()
                        updateCartTotals()
                        _successMessage.value = "Transaction completed successfully!"
                        // Trigger navigation to receipt screen
                        _navigateToReceipt.value = result.transaction.id
                    }
                    else -> {
                        val errorMessage = ErrorHandler.getErrorMessage(result)
                        _errorMessage.value = errorMessage ?: "Unknown error occurred"
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorHandler.getOperationErrorMessage("checkout", e)
            } finally {
                _isLoading.value = false
                _isCheckoutInProgress.value = false
            }
        }
    }

    /**
     * Handle QR code scanning integration
     * Requirements: 1.1, 3.2
     */
    fun handleQrCodeScan(qrCodeData: String) {
        viewModelScope.launch {
            _isLoading.value = true
            clearMessages()

            try {
                when (val result = scanQrCodeUseCase(qrCodeData)) {
                    is ScanQrCodeUseCase.Result.Success -> {
                        _scannedItem.value = result.item
                        addItemToCart(result.item, 1)
                        _successMessage.value = "Item scanned and added to cart: ${result.item.name}"
                    }
                    is ScanQrCodeUseCase.Result.QrCodeNotRecognized -> {
                        _errorMessage.value = "QR code not recognized. Please try manual selection."
                    }
                    is ScanQrCodeUseCase.Result.Error -> {
                        _errorMessage.value = result.message
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "QR scan failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Toggle QR scanner active state
     */
    fun toggleQrScanner() {
        _isQrScannerActive.value = !_isQrScannerActive.value
        if (!_isQrScannerActive.value) {
            _scannedItem.value = null
        }
    }

    /**
     * Get receipt data for the last transaction
     * Requirements: 1.5
     */
    fun getReceiptData(): Transaction? {
        return _lastTransaction.value
    }

    /**
     * Clear the last transaction (after receipt is handled)
     */
    fun clearLastTransaction() {
        _lastTransaction.value = null
    }
    
    /**
     * Clear navigation to receipt (after navigation is handled)
     */
    fun clearNavigateToReceipt() {
        _navigateToReceipt.value = null
    }

    /**
     * Update cart totals (total amount and item count)
     */
    private fun updateCartTotals() {
        val items = _cartItems.value
        _totalAmount.value = items.sumOf { it.subtotal }
        _cartItemCount.value = items.sumOf { it.quantity }
    }

    /**
     * Clear error message
     */
    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    /**
     * Clear success message
     */
    fun clearSuccessMessage() {
        _successMessage.value = null
    }

    /**
     * Clear all messages
     */
    private fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    /**
     * Check if cart has items
     */
    fun hasItemsInCart(): Boolean {
        return _cartItems.value.isNotEmpty()
    }

    /**
     * Get cart item by item ID
     */
    fun getCartItemById(itemId: String): CartItem? {
        return _cartItems.value.find { it.item.id == itemId }
    }

    /**
     * Validate cart before checkout
     */
    fun validateCart(): String? {
        if (_cartItems.value.isEmpty()) {
            return "Cart is empty"
        }

        // Check for any stock issues
        _cartItems.value.forEach { cartItem ->
            if (cartItem.item.quantity < cartItem.quantity) {
                return "Insufficient stock for ${cartItem.item.name}. Available: ${cartItem.item.quantity}, In cart: ${cartItem.quantity}"
            }
        }

        return null // No validation errors
    }
}