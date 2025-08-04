package com.ml.mobilepos.domain.usecase

import com.ml.mobilepos.data.database.entities.Item
import com.ml.mobilepos.domain.repository.ItemRepository
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class ManageInventoryUseCaseTest {
    
    private lateinit var itemRepository: ItemRepository
    private lateinit var manageInventoryUseCase: ManageInventoryUseCase
    
    @Before
    fun setup() {
        itemRepository = mockk()
        manageInventoryUseCase = ManageInventoryUseCase(itemRepository)
    }
    
    @Test
    fun `createItem with valid request creates item successfully`() = runTest {
        // Given
        val request = ManageInventoryUseCase.ItemRequest(
            name = "Test Item",
            category = "Test Category",
            price = 10.0,
            quantity = 5
        )
        
        coEvery { itemRepository.insertItem(any()) } just Runs
        
        // When
        val result = manageInventoryUseCase.createItem(request)
        
        // Then
        assertTrue(result is ManageInventoryUseCase.Result.Success)
        val item = (result as ManageInventoryUseCase.Result.Success).item
        assertEquals("Test Item", item.name)
        assertEquals("Test Category", item.category)
        assertEquals(10.0, item.price)
        assertEquals(5, item.quantity)
        assertNotNull(item.qrCode)
        assertTrue(item.qrCode.startsWith("QR_"))
        
        coVerify { itemRepository.insertItem(any()) }
    }
    
    @Test
    fun `createItem with custom QR code uses provided QR code`() = runTest {
        // Given
        val customQrCode = "CUSTOM_QR_123"
        val request = ManageInventoryUseCase.ItemRequest(
            name = "Test Item",
            category = "Test Category",
            price = 10.0,
            quantity = 5,
            qrCode = customQrCode
        )
        
        coEvery { itemRepository.insertItem(any()) } just Runs
        
        // When
        val result = manageInventoryUseCase.createItem(request)
        
        // Then
        assertTrue(result is ManageInventoryUseCase.Result.Success)
        val item = (result as ManageInventoryUseCase.Result.Success).item
        assertEquals(customQrCode, item.qrCode)
    }
    
    @Test
    fun `createItem with blank name returns ValidationError`() = runTest {
        // Given
        val request = ManageInventoryUseCase.ItemRequest(
            name = "",
            category = "Test Category",
            price = 10.0,
            quantity = 5
        )
        
        // When
        val result = manageInventoryUseCase.createItem(request)
        
        // Then
        assertTrue(result is ManageInventoryUseCase.Result.ValidationError)
        val error = result as ManageInventoryUseCase.Result.ValidationError
        assertEquals("name", error.field)
        assertEquals("Item name is required", error.message)
    }
    
    @Test
    fun `createItem with negative price returns ValidationError`() = runTest {
        // Given
        val request = ManageInventoryUseCase.ItemRequest(
            name = "Test Item",
            category = "Test Category",
            price = -5.0,
            quantity = 5
        )
        
        // When
        val result = manageInventoryUseCase.createItem(request)
        
        // Then
        assertTrue(result is ManageInventoryUseCase.Result.ValidationError)
        val error = result as ManageInventoryUseCase.Result.ValidationError
        assertEquals("price", error.field)
        assertEquals("Price must be greater than 0", error.message)
    }
    
    @Test
    fun `updateItem with valid request updates item successfully`() = runTest {
        // Given
        val itemId = "item1"
        val existingItem = Item(
            id = itemId,
            name = "Old Name",
            category = "Old Category",
            price = 5.0,
            quantity = 3,
            qrCode = "OLD_QR"
        )
        
        val request = ManageInventoryUseCase.ItemRequest(
            name = "New Name",
            category = "New Category",
            price = 15.0,
            quantity = 10
        )
        
        coEvery { itemRepository.getItemById(itemId) } returns existingItem
        coEvery { itemRepository.updateItem(any()) } just Runs
        
        // When
        val result = manageInventoryUseCase.updateItem(itemId, request)
        
        // Then
        assertTrue(result is ManageInventoryUseCase.Result.Success)
        val updatedItem = (result as ManageInventoryUseCase.Result.Success).item
        assertEquals("New Name", updatedItem.name)
        assertEquals("New Category", updatedItem.category)
        assertEquals(15.0, updatedItem.price)
        assertEquals(10, updatedItem.quantity)
        assertEquals("OLD_QR", updatedItem.qrCode) // QR code should remain the same
        
        coVerify { itemRepository.updateItem(any()) }
    }
    
    @Test
    fun `updateItem with non-existent item returns ItemNotFound`() = runTest {
        // Given
        val itemId = "nonexistent"
        val request = ManageInventoryUseCase.ItemRequest(
            name = "Test Item",
            category = "Test Category",
            price = 10.0,
            quantity = 5
        )
        
        coEvery { itemRepository.getItemById(itemId) } returns null
        
        // When
        val result = manageInventoryUseCase.updateItem(itemId, request)
        
        // Then
        assertTrue(result is ManageInventoryUseCase.Result.ItemNotFound)
        assertEquals(itemId, (result as ManageInventoryUseCase.Result.ItemNotFound).itemId)
    }
    
    @Test
    fun `deleteItem with existing item deletes successfully`() = runTest {
        // Given
        val itemId = "item1"
        val existingItem = Item(
            id = itemId,
            name = "Test Item",
            category = "Test Category",
            price = 10.0,
            quantity = 5,
            qrCode = "QR_123"
        )
        
        coEvery { itemRepository.getItemById(itemId) } returns existingItem
        coEvery { itemRepository.deleteItem(existingItem) } just Runs
        
        // When
        val result = manageInventoryUseCase.deleteItem(itemId)
        
        // Then
        assertTrue(result is ManageInventoryUseCase.Result.Success)
        assertEquals(existingItem, (result as ManageInventoryUseCase.Result.Success).item)
        
        coVerify { itemRepository.deleteItem(existingItem) }
    }
    
    @Test
    fun `deleteItem with non-existent item returns ItemNotFound`() = runTest {
        // Given
        val itemId = "nonexistent"
        
        coEvery { itemRepository.getItemById(itemId) } returns null
        
        // When
        val result = manageInventoryUseCase.deleteItem(itemId)
        
        // Then
        assertTrue(result is ManageInventoryUseCase.Result.ItemNotFound)
        assertEquals(itemId, (result as ManageInventoryUseCase.Result.ItemNotFound).itemId)
    }
    
    @Test
    fun `updateItemQuantity with valid quantity updates successfully`() = runTest {
        // Given
        val itemId = "item1"
        val newQuantity = 10
        val updatedItem = Item(
            id = itemId,
            name = "Test Item",
            category = "Test Category",
            price = 10.0,
            quantity = newQuantity,
            qrCode = "QR_123"
        )
        
        coEvery { itemRepository.updateItemQuantity(itemId, newQuantity) } returns true
        coEvery { itemRepository.getItemById(itemId) } returns updatedItem
        
        // When
        val result = manageInventoryUseCase.updateItemQuantity(itemId, newQuantity)
        
        // Then
        assertTrue(result is ManageInventoryUseCase.Result.Success)
        val item = (result as ManageInventoryUseCase.Result.Success).item
        assertEquals(newQuantity, item.quantity)
        
        coVerify { itemRepository.updateItemQuantity(itemId, newQuantity) }
    }
    
    @Test
    fun `updateItemQuantity with negative quantity returns ValidationError`() = runTest {
        // Given
        val itemId = "item1"
        val negativeQuantity = -5
        
        // When
        val result = manageInventoryUseCase.updateItemQuantity(itemId, negativeQuantity)
        
        // Then
        assertTrue(result is ManageInventoryUseCase.Result.ValidationError)
        val error = result as ManageInventoryUseCase.Result.ValidationError
        assertEquals("quantity", error.field)
        assertEquals("Quantity cannot be negative", error.message)
    }
    
    @Test
    fun `getAllItems returns flow of items`() = runTest {
        // Given
        val items = listOf(
            Item(id = "1", name = "Item 1", category = "Cat 1", price = 10.0, quantity = 5, qrCode = "QR1"),
            Item(id = "2", name = "Item 2", category = "Cat 2", price = 15.0, quantity = 3, qrCode = "QR2")
        )
        
        every { itemRepository.getAllItems() } returns flowOf(items)
        
        // When
        val result = manageInventoryUseCase.getAllItems()
        
        // Then
        verify { itemRepository.getAllItems() }
    }
    
    @Test
    fun `getLowStockItems returns flow of low stock items`() = runTest {
        // Given
        val lowStockItems = listOf(
            Item(id = "1", name = "Low Stock Item", category = "Cat 1", price = 10.0, quantity = 2, qrCode = "QR1")
        )
        val threshold = 5
        
        every { itemRepository.getLowStockItems(threshold) } returns flowOf(lowStockItems)
        
        // When
        val result = manageInventoryUseCase.getLowStockItems(threshold)
        
        // Then
        verify { itemRepository.getLowStockItems(threshold) }
    }
    
    @Test
    fun `searchItems returns flow of matching items`() = runTest {
        // Given
        val query = "test"
        val matchingItems = listOf(
            Item(id = "1", name = "Test Item", category = "Cat 1", price = 10.0, quantity = 5, qrCode = "QR1")
        )
        
        every { itemRepository.searchItems(query) } returns flowOf(matchingItems)
        
        // When
        val result = manageInventoryUseCase.searchItems(query)
        
        // Then
        verify { itemRepository.searchItems(query) }
    }
}