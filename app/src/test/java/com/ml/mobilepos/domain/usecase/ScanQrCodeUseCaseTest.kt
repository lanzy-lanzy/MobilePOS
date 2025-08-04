package com.ml.mobilepos.domain.usecase

import com.ml.mobilepos.data.database.entities.Item
import com.ml.mobilepos.domain.repository.ItemRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class ScanQrCodeUseCaseTest {
    
    private lateinit var itemRepository: ItemRepository
    private lateinit var scanQrCodeUseCase: ScanQrCodeUseCase
    
    @Before
    fun setup() {
        itemRepository = mockk()
        scanQrCodeUseCase = ScanQrCodeUseCase(itemRepository)
    }
    
    @Test
    fun `invoke with valid QR code returns success with item`() = runTest {
        // Given
        val qrCode = "QR_TEST123"
        val expectedItem = Item(
            id = "item1",
            name = "Test Item",
            category = "Test Category",
            price = 10.0,
            quantity = 5,
            qrCode = qrCode
        )
        
        coEvery { itemRepository.getItemByQrCode(qrCode) } returns expectedItem
        
        // When
        val result = scanQrCodeUseCase(qrCode)
        
        // Then
        assertTrue(result is ScanQrCodeUseCase.Result.Success)
        assertEquals(expectedItem, (result as ScanQrCodeUseCase.Result.Success).item)
        
        coVerify { itemRepository.getItemByQrCode(qrCode) }
    }
    
    @Test
    fun `invoke with unrecognized QR code returns QrCodeNotRecognized`() = runTest {
        // Given
        val qrCode = "UNKNOWN_QR_CODE"
        
        coEvery { itemRepository.getItemByQrCode(qrCode) } returns null
        
        // When
        val result = scanQrCodeUseCase(qrCode)
        
        // Then
        assertTrue(result is ScanQrCodeUseCase.Result.QrCodeNotRecognized)
        
        coVerify { itemRepository.getItemByQrCode(qrCode) }
    }
    
    @Test
    fun `invoke with blank QR code returns QrCodeNotRecognized`() = runTest {
        // Given
        val blankQrCode = "   "
        
        // When
        val result = scanQrCodeUseCase(blankQrCode)
        
        // Then
        assertTrue(result is ScanQrCodeUseCase.Result.QrCodeNotRecognized)
        
        coVerify(exactly = 0) { itemRepository.getItemByQrCode(any()) }
    }
    
    @Test
    fun `invoke with empty QR code returns QrCodeNotRecognized`() = runTest {
        // Given
        val emptyQrCode = ""
        
        // When
        val result = scanQrCodeUseCase(emptyQrCode)
        
        // Then
        assertTrue(result is ScanQrCodeUseCase.Result.QrCodeNotRecognized)
        
        coVerify(exactly = 0) { itemRepository.getItemByQrCode(any()) }
    }
    
    @Test
    fun `invoke with QR code containing whitespace trims and processes correctly`() = runTest {
        // Given
        val qrCodeWithWhitespace = "  QR_TEST123  "
        val trimmedQrCode = "QR_TEST123"
        val expectedItem = Item(
            id = "item1",
            name = "Test Item",
            category = "Test Category",
            price = 10.0,
            quantity = 5,
            qrCode = trimmedQrCode
        )
        
        coEvery { itemRepository.getItemByQrCode(trimmedQrCode) } returns expectedItem
        
        // When
        val result = scanQrCodeUseCase(qrCodeWithWhitespace)
        
        // Then
        assertTrue(result is ScanQrCodeUseCase.Result.Success)
        assertEquals(expectedItem, (result as ScanQrCodeUseCase.Result.Success).item)
        
        coVerify { itemRepository.getItemByQrCode(trimmedQrCode) }
    }
    
    @Test
    fun `validateQrCode returns true for valid QR code`() = runTest {
        // Given
        val qrCode = "QR_TEST123"
        val item = Item(
            id = "item1",
            name = "Test Item",
            category = "Test Category",
            price = 10.0,
            quantity = 5,
            qrCode = qrCode
        )
        
        coEvery { itemRepository.getItemByQrCode(qrCode) } returns item
        
        // When
        val isValid = scanQrCodeUseCase.validateQrCode(qrCode)
        
        // Then
        assertTrue(isValid)
    }
    
    @Test
    fun `validateQrCode returns false for invalid QR code`() = runTest {
        // Given
        val qrCode = "INVALID_QR"
        
        coEvery { itemRepository.getItemByQrCode(qrCode) } returns null
        
        // When
        val isValid = scanQrCodeUseCase.validateQrCode(qrCode)
        
        // Then
        assertFalse(isValid)
    }
    
    @Test
    fun `validateQrCode returns false for blank QR code`() = runTest {
        // Given
        val blankQrCode = "   "
        
        // When
        val isValid = scanQrCodeUseCase.validateQrCode(blankQrCode)
        
        // Then
        assertFalse(isValid)
    }
}