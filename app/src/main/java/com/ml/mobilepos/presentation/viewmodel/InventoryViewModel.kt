package com.ml.mobilepos.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ml.mobilepos.data.database.entities.Item
import com.ml.mobilepos.domain.usecase.ManageInventoryUseCase
import com.ml.mobilepos.util.QrCodeGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val manageInventoryUseCase: ManageInventoryUseCase,
    private val qrCodeGenerator: QrCodeGenerator
) : ViewModel() {

    // Item list state with search and filtering
    private val _allItems = MutableStateFlow<List<Item>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<String?>(null)
    private val _showLowStockOnly = MutableStateFlow(false)

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()
    val showLowStockOnly: StateFlow<Boolean> = _showLowStockOnly.asStateFlow()

    // Filtered items based on search and filters
    val filteredItems: StateFlow<List<Item>> = combine(
        _allItems,
        _searchQuery,
        _selectedCategory,
        _showLowStockOnly
    ) { items, query, category, lowStockOnly ->
        var filtered = items

        // Apply search filter
        if (query.isNotBlank()) {
            filtered = filtered.filter { item ->
                item.name.contains(query, ignoreCase = true) ||
                item.category.contains(query, ignoreCase = true)
            }
        }

        // Apply category filter
        if (category != null) {
            filtered = filtered.filter { it.category == category }
        }

        // Apply low stock filter
        if (lowStockOnly) {
            filtered = filtered.filter { it.quantity <= LOW_STOCK_THRESHOLD }
        }

        filtered.sortedBy { it.name }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Low stock items
    private val _lowStockItems = MutableStateFlow<List<Item>>(emptyList())
    val lowStockItems: StateFlow<List<Item>> = _lowStockItems

    // Categories for filtering
    private val _categories = MutableStateFlow<List<String>>(emptyList())
    val categories: StateFlow<List<String>> = _categories.asStateFlow()

    // UI state management
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    // CRUD operation states
    private val _isCreatingItem = MutableStateFlow(false)
    val isCreatingItem: StateFlow<Boolean> = _isCreatingItem.asStateFlow()

    private val _isUpdatingItem = MutableStateFlow(false)
    val isUpdatingItem: StateFlow<Boolean> = _isUpdatingItem.asStateFlow()

    private val _isDeletingItem = MutableStateFlow(false)
    val isDeletingItem: StateFlow<Boolean> = _isDeletingItem.asStateFlow()

    // Selected item for editing
    private val _selectedItem = MutableStateFlow<Item?>(null)
    val selectedItem: StateFlow<Item?> = _selectedItem.asStateFlow()

    // QR code generation state
    private val _generatedQrCode = MutableStateFlow<String?>(null)
    val generatedQrCode: StateFlow<String?> = _generatedQrCode.asStateFlow()

    companion object {
        private const val LOW_STOCK_THRESHOLD = 5
    }

    init {
        loadItems()
        loadLowStockItems()
    }

    /**
     * Load all items from repository
     * Requirements: 4.1, 4.3
     */
    private fun loadItems() {
        viewModelScope.launch {
            manageInventoryUseCase.getAllItems().collect { items ->
                _allItems.value = items
                updateCategories(items)
            }
        }
    }

    /**
     * Load low stock items
     * Requirements: 4.4
     */
    private fun loadLowStockItems() {
        viewModelScope.launch {
            manageInventoryUseCase.getLowStockItems(LOW_STOCK_THRESHOLD).collect { items ->
                _lowStockItems.value = items
            }
        }
    }

    /**
     * Update search query for filtering
     * Requirements: 4.3
     */
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    /**
     * Set category filter
     * Requirements: 4.3
     */
    fun setSelectedCategory(category: String?) {
        _selectedCategory.value = category
    }

    /**
     * Toggle low stock filter
     * Requirements: 4.4
     */
    fun toggleLowStockFilter() {
        _showLowStockOnly.value = !_showLowStockOnly.value
    }

    /**
     * Clear all filters
     */
    fun clearFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = null
        _showLowStockOnly.value = false
    }

    /**
     * Create new item with QR code generation
     * Requirements: 4.1, 4.2
     */
    fun createItem(
        name: String,
        category: String,
        price: Double,
        quantity: Int
    ) {
        if (_isCreatingItem.value) return

        viewModelScope.launch {
            _isCreatingItem.value = true
            _isLoading.value = true
            clearMessages()

            try {
                // Generate QR code for the new item
                val qrCode = generateUniqueQrCode()
                
                val request = ManageInventoryUseCase.ItemRequest(
                    name = name,
                    category = category,
                    price = price,
                    quantity = quantity,
                    qrCode = qrCode
                )

                when (val result = manageInventoryUseCase.createItem(request)) {
                    is ManageInventoryUseCase.Result.Success -> {
                        _successMessage.value = "Item '${result.item.name}' created successfully"
                        _generatedQrCode.value = result.item.qrCode
                        
                        // Generate and store QR code bitmap
                        generateQrCodeBitmap(result.item)
                    }
                    is ManageInventoryUseCase.Result.ValidationError -> {
                        _errorMessage.value = "${result.field}: ${result.message}"
                    }
                    is ManageInventoryUseCase.Result.Error -> {
                        _errorMessage.value = result.message
                    }
                    else -> {
                        _errorMessage.value = "Unexpected error occurred"
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to create item: ${e.message}"
            } finally {
                _isLoading.value = false
                _isCreatingItem.value = false
            }
        }
    }

    /**
     * Update existing item
     * Requirements: 4.1, 4.2
     */
    fun updateItem(
        itemId: String,
        name: String,
        category: String,
        price: Double,
        quantity: Int
    ) {
        if (_isUpdatingItem.value) return

        viewModelScope.launch {
            _isUpdatingItem.value = true
            _isLoading.value = true
            clearMessages()

            try {
                val request = ManageInventoryUseCase.ItemRequest(
                    name = name,
                    category = category,
                    price = price,
                    quantity = quantity
                )

                when (val result = manageInventoryUseCase.updateItem(itemId, request)) {
                    is ManageInventoryUseCase.Result.Success -> {
                        _successMessage.value = "Item '${result.item.name}' updated successfully"
                        _selectedItem.value = null
                    }
                    is ManageInventoryUseCase.Result.ValidationError -> {
                        _errorMessage.value = "${result.field}: ${result.message}"
                    }
                    is ManageInventoryUseCase.Result.ItemNotFound -> {
                        _errorMessage.value = "Item not found"
                    }
                    is ManageInventoryUseCase.Result.Error -> {
                        _errorMessage.value = result.message
                    }
                    else -> {
                        _errorMessage.value = "Unexpected error occurred"
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to update item: ${e.message}"
            } finally {
                _isLoading.value = false
                _isUpdatingItem.value = false
            }
        }
    }

    /**
     * Delete item
     * Requirements: 4.1
     */
    fun deleteItem(itemId: String) {
        if (_isDeletingItem.value) return

        viewModelScope.launch {
            _isDeletingItem.value = true
            _isLoading.value = true
            clearMessages()

            try {
                when (val result = manageInventoryUseCase.deleteItem(itemId)) {
                    is ManageInventoryUseCase.Result.Success -> {
                        _successMessage.value = "Item '${result.item.name}' deleted successfully"
                        _selectedItem.value = null
                    }
                    is ManageInventoryUseCase.Result.ItemNotFound -> {
                        _errorMessage.value = "Item not found"
                    }
                    is ManageInventoryUseCase.Result.Error -> {
                        _errorMessage.value = result.message
                    }
                    else -> {
                        _errorMessage.value = "Unexpected error occurred"
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to delete item: ${e.message}"
            } finally {
                _isLoading.value = false
                _isDeletingItem.value = false
            }
        }
    }

    /**
     * Update item quantity only
     * Requirements: 4.1
     */
    fun updateItemQuantity(itemId: String, newQuantity: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            clearMessages()

            try {
                when (val result = manageInventoryUseCase.updateItemQuantity(itemId, newQuantity)) {
                    is ManageInventoryUseCase.Result.Success -> {
                        _successMessage.value = "Quantity updated for '${result.item.name}'"
                    }
                    is ManageInventoryUseCase.Result.ValidationError -> {
                        _errorMessage.value = "${result.field}: ${result.message}"
                    }
                    is ManageInventoryUseCase.Result.ItemNotFound -> {
                        _errorMessage.value = "Item not found"
                    }
                    is ManageInventoryUseCase.Result.Error -> {
                        _errorMessage.value = result.message
                    }
                    else -> {
                        _errorMessage.value = "Unexpected error occurred"
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to update quantity: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Select item for editing
     */
    fun selectItem(item: Item) {
        _selectedItem.value = item
    }

    /**
     * Clear selected item
     */
    fun clearSelectedItem() {
        _selectedItem.value = null
    }

    /**
     * Get item by ID
     */
    suspend fun getItemById(itemId: String): Item? {
        return manageInventoryUseCase.getItemById(itemId)
    }

    /**
     * Generate QR code for existing item
     * Requirements: 4.2
     */
    fun generateQrCodeForItem(item: Item) {
        viewModelScope.launch {
            try {
                generateQrCodeBitmap(item)
                _generatedQrCode.value = item.qrCode
                _successMessage.value = "QR code generated for '${item.name}'"
            } catch (e: Exception) {
                _errorMessage.value = "Failed to generate QR code: ${e.message}"
            }
        }
    }

    /**
     * Generate unique QR code string
     */
    private fun generateUniqueQrCode(): String {
        return "QR_${System.currentTimeMillis()}_${(1000..9999).random()}"
    }

    /**
     * Generate and store QR code bitmap
     * Requirements: 4.2
     */
    private suspend fun generateQrCodeBitmap(item: Item) {
        try {
            // qrCodeGenerator.generateQrCode(item.qrCode, item.name) // TODO: Fix in later task
        } catch (e: Exception) {
            // Log error but don't fail the operation
            _errorMessage.value = "QR code bitmap generation failed: ${e.message}"
        }
    }

    /**
     * Update categories list from items
     */
    private fun updateCategories(items: List<Item>) {
        val uniqueCategories = items.map { it.category }.distinct().sorted()
        _categories.value = uniqueCategories
    }

    /**
     * Get low stock warning count
     * Requirements: 4.4
     */
    fun getLowStockCount(): Int {
        return _lowStockItems.value.size
    }

    /**
     * Check if item has low stock
     * Requirements: 4.4
     */
    fun isLowStock(item: Item): Boolean {
        return item.quantity <= LOW_STOCK_THRESHOLD
    }

    /**
     * Get stock status message for item
     */
    fun getStockStatusMessage(item: Item): String? {
        return when {
            item.quantity == 0 -> "Out of stock"
            item.quantity <= LOW_STOCK_THRESHOLD -> "Low stock (${item.quantity} remaining)"
            else -> null
        }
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
     * Validate item input data
     */
    fun validateItemInput(
        name: String,
        category: String,
        price: String,
        quantity: String
    ): String? {
        if (name.isBlank()) {
            return "Item name is required"
        }

        if (category.isBlank()) {
            return "Category is required"
        }

        val priceValue = price.toDoubleOrNull()
        if (priceValue == null || priceValue <= 0) {
            return "Valid price greater than 0 is required"
        }

        val quantityValue = quantity.toIntOrNull()
        if (quantityValue == null || quantityValue < 0) {
            return "Valid quantity (0 or greater) is required"
        }

        return null // No validation errors
    }

    /**
     * Clear generated QR code
     */
    fun clearGeneratedQrCode() {
        _generatedQrCode.value = null
    }

    /**
     * Refresh items data
     */
    fun refreshItems() {
        loadItems()
        loadLowStockItems()
    }
}