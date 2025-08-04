package com.ml.mobilepos.util

import android.graphics.Bitmap
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class QrCodeManagerTest {

    private lateinit var qrCodeManager: QrCodeManager
    private val mockQrCodeGenerator = mockk<QrCodeGenerator>()
    private val mockQrCodeStorage = mockk<QrCodeStorage>()

    @Before
    fun setUp() {
        qrCodeManager = QrCodeManager(mockQrCodeGenerator, mockQrCodeStorage)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `generateAndStoreQrCode should generate and store QR code successfully`() = runTest {
        // Given
        val itemId = "test-item-123"
        val qrCodeData = "JETZL_ITEM_test-item-123"
        val mockBitmap = mockk<Bitmap>()
        val filePath = "/mock/path/qr_test-item-123.png"
        val size = 256

        every { mockQrCodeGenerator.generateUniqueQrCodeData(itemId) } returns qrCodeData
        every { mockQrCodeGenerator.generateQrCodeBitmap(qrCodeData, size) } returns mockBitmap
        coEvery { mockQrCodeStorage.saveQrCodeBitmap(itemId, mockBitmap) } returns filePath

        // When
        val result = qrCodeManager.generateAndStoreQrCode(itemId, size)

        // Then
        assertEquals(qrCodeData, result.qrCodeData)
        assertEquals(mockBitmap, result.bitmap)
        assertEquals(filePath, result.filePath)

        verify { mockQrCodeGenerator.generateUniqueQrCodeData(itemId) }
        verify { mockQrCodeGenerator.generateQrCodeBitmap(qrCodeData, size) }
        coVerify { mockQrCodeStorage.saveQrCodeBitmap(itemId, mockBitmap) }
    }

    @Test
    fun `generateAndStoreQrCode should use default size when not specified`() = runTest {
        // Given
        val itemId = "test-item-123"
        val qrCodeData = "JETZL_ITEM_test-item-123"
        val mockBitmap = mockk<Bitmap>()
        val filePath = "/mock/path/qr_test-item-123.png"
        val defaultSize = 512

        every { mockQrCodeGenerator.generateUniqueQrCodeData(itemId) } returns qrCodeData
        every { mockQrCodeGenerator.generateQrCodeBitmap(qrCodeData, defaultSize) } returns mockBitmap
        coEvery { mockQrCodeStorage.saveQrCodeBitmap(itemId, mockBitmap) } returns filePath

        // When
        val result = qrCodeManager.generateAndStoreQrCode(itemId)

        // Then
        assertNotNull(result)
        verify { mockQrCodeGenerator.generateQrCodeBitmap(qrCodeData, defaultSize) }
    }

    @Test
    fun `generateAndStoreQrCode should throw QrCodeException on generation failure`() = runTest {
        // Given
        val itemId = "test-item-123"
        val qrCodeData = "JETZL_ITEM_test-item-123"

        every { mockQrCodeGenerator.generateUniqueQrCodeData(itemId) } returns qrCodeData
        every { mockQrCodeGenerator.generateQrCodeBitmap(any(), any()) } throws QrCodeGenerationException("Generation failed")

        // When & Then
        try {
            qrCodeManager.generateAndStoreQrCode(itemId)
            fail("Expected QrCodeException")
        } catch (e: QrCodeException) {
            // Expected exception
            assertTrue(e.message?.contains("Generation failed") == true)
        }
    }

    @Test
    fun `generateAndStoreQrCode should throw QrCodeException on storage failure`() = runTest {
        // Given
        val itemId = "test-item-123"
        val qrCodeData = "JETZL_ITEM_test-item-123"
        val mockBitmap = mockk<Bitmap>()

        every { mockQrCodeGenerator.generateUniqueQrCodeData(itemId) } returns qrCodeData
        every { mockQrCodeGenerator.generateQrCodeBitmap(any(), any()) } returns mockBitmap
        coEvery { mockQrCodeStorage.saveQrCodeBitmap(any(), any()) } throws QrCodeStorageException("Storage failed")

        // When & Then
        try {
            qrCodeManager.generateAndStoreQrCode(itemId)
            fail("Expected QrCodeException")
        } catch (e: QrCodeException) {
            // Expected exception
            assertTrue(e.message?.contains("Storage failed") == true)
        }
    }

    @Test
    fun `getQrCodeBitmap should return bitmap from storage`() = runTest {
        // Given
        val itemId = "test-item-123"
        val mockBitmap = mockk<Bitmap>()

        coEvery { mockQrCodeStorage.getQrCodeBitmap(itemId) } returns mockBitmap

        // When
        val result = qrCodeManager.getQrCodeBitmap(itemId)

        // Then
        assertEquals(mockBitmap, result)
        coVerify { mockQrCodeStorage.getQrCodeBitmap(itemId) }
    }

    @Test
    fun `getQrCodeBitmap should return null when not found`() = runTest {
        // Given
        val itemId = "test-item-123"

        coEvery { mockQrCodeStorage.getQrCodeBitmap(itemId) } returns null

        // When
        val result = qrCodeManager.getQrCodeBitmap(itemId)

        // Then
        assertNull(result)
    }

    @Test
    fun `getQrCodeBitmap should throw QrCodeException on storage failure`() = runTest {
        // Given
        val itemId = "test-item-123"

        coEvery { mockQrCodeStorage.getQrCodeBitmap(itemId) } throws QrCodeStorageException("Storage error")

        // When & Then
        try {
            qrCodeManager.getQrCodeBitmap(itemId)
            fail("Expected QrCodeException")
        } catch (e: QrCodeException) {
            // Expected exception
            assertTrue(e.message?.contains("Storage error") == true)
        }
    }

    @Test
    fun `qrCodeExists should return true when QR code exists`() = runTest {
        // Given
        val itemId = "test-item-123"

        coEvery { mockQrCodeStorage.qrCodeBitmapExists(itemId) } returns true

        // When
        val result = qrCodeManager.qrCodeExists(itemId)

        // Then
        assertTrue(result)
        coVerify { mockQrCodeStorage.qrCodeBitmapExists(itemId) }
    }

    @Test
    fun `qrCodeExists should return false when QR code does not exist`() = runTest {
        // Given
        val itemId = "test-item-123"

        coEvery { mockQrCodeStorage.qrCodeBitmapExists(itemId) } returns false

        // When
        val result = qrCodeManager.qrCodeExists(itemId)

        // Then
        assertFalse(result)
    }

    @Test
    fun `deleteQrCode should delete QR code successfully`() = runTest {
        // Given
        val itemId = "test-item-123"

        coEvery { mockQrCodeStorage.deleteQrCodeBitmap(itemId) } returns true

        // When
        val result = qrCodeManager.deleteQrCode(itemId)

        // Then
        assertTrue(result)
        coVerify { mockQrCodeStorage.deleteQrCodeBitmap(itemId) }
    }

    @Test
    fun `deleteQrCode should return false when QR code does not exist`() = runTest {
        // Given
        val itemId = "test-item-123"

        coEvery { mockQrCodeStorage.deleteQrCodeBitmap(itemId) } returns false

        // When
        val result = qrCodeManager.deleteQrCode(itemId)

        // Then
        assertFalse(result)
    }

    @Test
    fun `deleteQrCode should throw QrCodeException on storage failure`() = runTest {
        // Given
        val itemId = "test-item-123"

        coEvery { mockQrCodeStorage.deleteQrCodeBitmap(itemId) } throws QrCodeStorageException("Delete failed")

        // When & Then
        try {
            qrCodeManager.deleteQrCode(itemId)
            fail("Expected QrCodeException")
        } catch (e: QrCodeException) {
            // Expected exception
            assertTrue(e.message?.contains("Delete failed") == true)
        }
    }

    @Test
    fun `isValidQrCode should delegate to generator`() {
        // Given
        val qrCodeData = "JETZL_ITEM_test-123"

        every { mockQrCodeGenerator.isValidJetzlItemQrCode(qrCodeData) } returns true

        // When
        val result = qrCodeManager.isValidQrCode(qrCodeData)

        // Then
        assertTrue(result)
        verify { mockQrCodeGenerator.isValidJetzlItemQrCode(qrCodeData) }
    }

    @Test
    fun `extractItemId should delegate to generator`() {
        // Given
        val qrCodeData = "JETZL_ITEM_test-123"
        val expectedItemId = "test-123"

        every { mockQrCodeGenerator.extractItemIdFromQrCode(qrCodeData) } returns expectedItemId

        // When
        val result = qrCodeManager.extractItemId(qrCodeData)

        // Then
        assertEquals(expectedItemId, result)
        verify { mockQrCodeGenerator.extractItemIdFromQrCode(qrCodeData) }
    }

    @Test
    fun `getQrCodeFilePath should delegate to storage`() = runTest {
        // Given
        val itemId = "test-item-123"
        val expectedPath = "/mock/path/qr_test-item-123.png"

        coEvery { mockQrCodeStorage.getQrCodeFilePath(itemId) } returns expectedPath

        // When
        val result = qrCodeManager.getQrCodeFilePath(itemId)

        // Then
        assertEquals(expectedPath, result)
        coVerify { mockQrCodeStorage.getQrCodeFilePath(itemId) }
    }

    @Test
    fun `regenerateQrCode should delete existing and generate new QR code`() = runTest {
        // Given
        val itemId = "test-item-123"
        val qrCodeData = "JETZL_ITEM_test-item-123"
        val mockBitmap = mockk<Bitmap>()
        val filePath = "/mock/path/qr_test-item-123.png"

        coEvery { mockQrCodeStorage.qrCodeBitmapExists(itemId) } returns true
        coEvery { mockQrCodeStorage.deleteQrCodeBitmap(itemId) } returns true
        every { mockQrCodeGenerator.generateUniqueQrCodeData(itemId) } returns qrCodeData
        every { mockQrCodeGenerator.generateQrCodeBitmap(qrCodeData, 512) } returns mockBitmap
        coEvery { mockQrCodeStorage.saveQrCodeBitmap(itemId, mockBitmap) } returns filePath

        // When
        val result = qrCodeManager.regenerateQrCode(itemId)

        // Then
        assertEquals(qrCodeData, result.qrCodeData)
        assertEquals(mockBitmap, result.bitmap)
        assertEquals(filePath, result.filePath)

        coVerify { mockQrCodeStorage.deleteQrCodeBitmap(itemId) }
        verify { mockQrCodeGenerator.generateUniqueQrCodeData(itemId) }
        verify { mockQrCodeGenerator.generateQrCodeBitmap(qrCodeData, 512) }
        coVerify { mockQrCodeStorage.saveQrCodeBitmap(itemId, mockBitmap) }
    }

    @Test
    fun `regenerateQrCode should generate new QR code when none exists`() = runTest {
        // Given
        val itemId = "test-item-123"
        val qrCodeData = "JETZL_ITEM_test-item-123"
        val mockBitmap = mockk<Bitmap>()
        val filePath = "/mock/path/qr_test-item-123.png"

        coEvery { mockQrCodeStorage.qrCodeBitmapExists(itemId) } returns false
        every { mockQrCodeGenerator.generateUniqueQrCodeData(itemId) } returns qrCodeData
        every { mockQrCodeGenerator.generateQrCodeBitmap(qrCodeData, 512) } returns mockBitmap
        coEvery { mockQrCodeStorage.saveQrCodeBitmap(itemId, mockBitmap) } returns filePath

        // When
        val result = qrCodeManager.regenerateQrCode(itemId)

        // Then
        assertEquals(qrCodeData, result.qrCodeData)
        coVerify(exactly = 0) { mockQrCodeStorage.deleteQrCodeBitmap(itemId) }
    }
}