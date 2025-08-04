package com.ml.mobilepos.domain.usecase

import com.ml.mobilepos.data.database.entities.CartItem
import com.ml.mobilepos.data.database.entities.Item
import com.ml.mobilepos.domain.repository.ItemRepository
import com.ml.mobilepos.domain.repository.TransactionRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class ProcessSaleUseCaseTest {
    
    private lateinit var itemRepository: ItemRepository
    private lateinit var transactionRepository: TransactionRepository
    private lateinit var processSaleUseCase: ProcessSaleUseCase
    
    @Before
    fun setup() {
        itemRepository = mockk()
        transactionRepository = mockk()
        processSaleUseCase = ProcessSaleUseCase(itemRepository, transactionRepository)
    }
    
    @Test
    fun `invoke with empty cart returns error`() = runTest {
        // Given
        val emptyCart = emptyList<CartItem>()
        
        // When
        val result = processSaleUseCase(emptyCart)
        
        // Then
        assertTrue(result is ProcessSaleUseCase.Result.Error)
        assertEquals("Cart is empty", (result as ProcessSaleUseCase.Result.Error).message)
    }
    
    @Test
    fun `invoke with valid cart items processes sale successfully`() = runTest {
        // Given
        val item1 = Item(
            id = "item1",
            name = "Test Item 1",
            category = "Category 1",
            price = 10.0,
            quantity = 5,
            qrCode = "QR1"
        )
        
        val item2 = Item(
            id = "item2",
            name = "Test Item 2",
            category = "Category 2",
            price = 15.0,
            quantity = 3,
            qrCode = "QR2"
        )
        
        val cartItems = listOf(
            CartItem(
                item = item1,
                quantity = 2
            ),
            CartItem(
                item = item2,
                quantity = 1
            )
        )
        
        coEvery { itemRepository.getItemById("item1") } returns item1
        coEvery { itemRepository.getItemById("item2") } returns item2
        coEvery { itemRepository.reduceItemQuantity("item1", 2) } returns true
        coEvery { itemRepository.reduceItemQuantity("item2", 1) } returns true
        coEvery { transactionRepository.insertTransaction(any()) } just Runs
        
        // When
        val result = processSaleUseCase(cartItems)
        
        // Then
        assertTrue(result is ProcessSaleUseCase.Result.Success)
        val transaction = (result as ProcessSaleUseCase.Result.Success).transaction
        assertEquals(35.0, transaction.totalAmount) // (2 * 10.0) + (1 * 15.0)
        assertEquals(2, transaction.items.size)
        
        coVerify { itemRepository.reduceItemQuantity("item1", 2) }
        coVerify { itemRepository.reduceItemQuantity("item2", 1) }
        coVerify { transactionRepository.insertTransaction(any()) }
    }
    
    @Test
    fun `invoke with insufficient stock returns insufficient stock error`() = runTest {
        // Given
        val item1 = Item(
            id = "item1",
            name = "Test Item 1",
            category = "Category 1",
            price = 10.0,
            quantity = 5, // Less than requested
            qrCode = "QR1"
        )
        
        val cartItems = listOf(
            CartItem(
                item = item1,
                quantity = 10
            )
        )
        
        coEvery { itemRepository.getItemById("item1") } returns item1
        
        // When
        val result = processSaleUseCase(cartItems)
        
        // Then
        assertTrue(result is ProcessSaleUseCase.Result.InsufficientStock)
        val insufficientStock = result as ProcessSaleUseCase.Result.InsufficientStock
        assertEquals("Test Item 1", insufficientStock.itemName)
        assertEquals(5, insufficientStock.available)
        assertEquals(10, insufficientStock.requested)
    }
    
    @Test
    fun `invoke with non-existent item returns item not found error`() = runTest {
        // Given
        val nonExistentItem = Item(
            id = "nonexistent",
            name = "Non-existent Item",
            category = "Category",
            price = 10.0,
            quantity = 1,
            qrCode = "QR"
        )
        
        val cartItems = listOf(
            CartItem(
                item = nonExistentItem,
                quantity = 1
            )
        )
        
        coEvery { itemRepository.getItemById("nonexistent") } returns null
        
        // When
        val result = processSaleUseCase(cartItems)
        
        // Then
        assertTrue(result is ProcessSaleUseCase.Result.ItemNotFound)
        assertEquals("nonexistent", (result as ProcessSaleUseCase.Result.ItemNotFound).itemId)
    }
}