package com.ml.mobilepos.util

import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.util.UUID

class QrCodeGeneratorTest {

    private lateinit var qrCodeGenerator: QrCodeGenerator

    @Before
    fun setUp() {
        qrCodeGenerator = QrCodeGenerator()
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `generateUniqueQrCodeData with itemId should return prefixed string`() {
        // Given
        val itemId = "test-item-123"
        
        // When
        val result = qrCodeGenerator.generateUniqueQrCodeData(itemId)
        
        // Then
        assertEquals("JETZL_ITEM_test-item-123", result)
    }

    @Test
    fun `generateUniqueQrCodeData without itemId should return prefixed UUID`() {
        // When
        val result = qrCodeGenerator.generateUniqueQrCodeData()
        
        // Then
        assertTrue(result.startsWith("JETZL_ITEM_"))
        assertTrue(result.length > "JETZL_ITEM_".length)
        
        // Verify it's a valid UUID format after prefix
        val uuidPart = result.removePrefix("JETZL_ITEM_")
        assertDoesNotThrow {
            UUID.fromString(uuidPart)
        }
    }

    @Test
    fun `isValidJetzlItemQrCode should return true for valid QR code`() {
        // Given
        val validQrCode = "JETZL_ITEM_test-123"
        
        // When
        val result = qrCodeGenerator.isValidJetzlItemQrCode(validQrCode)
        
        // Then
        assertTrue(result)
    }

    @Test
    fun `isValidJetzlItemQrCode should return false for invalid QR code`() {
        // Given
        val invalidQrCodes = listOf(
            "INVALID_PREFIX_test-123",
            "JETZL_ITEM_",
            "",
            "random-string"
        )
        
        // When & Then
        invalidQrCodes.forEach { invalidQrCode ->
            val result = qrCodeGenerator.isValidJetzlItemQrCode(invalidQrCode)
            assertFalse("Should be invalid: $invalidQrCode", result)
        }
    }

    @Test
    fun `extractItemIdFromQrCode should return item ID for valid QR code`() {
        // Given
        val qrCodeData = "JETZL_ITEM_test-item-456"
        
        // When
        val result = qrCodeGenerator.extractItemIdFromQrCode(qrCodeData)
        
        // Then
        assertEquals("test-item-456", result)
    }

    @Test
    fun `extractItemIdFromQrCode should return null for invalid QR code`() {
        // Given
        val invalidQrCode = "INVALID_PREFIX_test-123"
        
        // When
        val result = qrCodeGenerator.extractItemIdFromQrCode(invalidQrCode)
        
        // Then
        assertNull(result)
    }

    @Test
    fun `generateQrCodeBitmap should create bitmap successfully`() {
        // Given
        val qrCodeData = "JETZL_ITEM_test-123"
        val size = 256
        
        // Mock the QRCodeWriter and BitMatrix
        mockkConstructor(QRCodeWriter::class)
        val mockBitMatrix = mockk<com.google.zxing.common.BitMatrix>()
        
        every { mockBitMatrix.width } returns size
        every { mockBitMatrix.height } returns size
        every { mockBitMatrix[any(), any()] } returns true
        
        every { 
            anyConstructed<QRCodeWriter>().encode(
                qrCodeData,
                BarcodeFormat.QR_CODE,
                size,
                size,
                any<Map<EncodeHintType, Any>>()
            )
        } returns mockBitMatrix
        
        // When
        val result = qrCodeGenerator.generateQrCodeBitmap(qrCodeData, size)
        
        // Then
        assertNotNull(result)
        assertTrue(result is Bitmap)
    }

    @Test
    fun `generateQrCodeBitmap should throw QrCodeGenerationException on WriterException`() {
        // Given
        val qrCodeData = "JETZL_ITEM_test-123"
        
        // Mock QRCodeWriter to throw WriterException
        mockkConstructor(QRCodeWriter::class)
        every { 
            anyConstructed<QRCodeWriter>().encode(any(), any(), any(), any(), any<Map<EncodeHintType, Any>>())
        } throws WriterException("Test exception")
        
        // When & Then
        try {
            qrCodeGenerator.generateQrCodeBitmap(qrCodeData)
            fail("Expected QrCodeGenerationException")
        } catch (e: QrCodeGenerationException) {
            // Expected exception
            assertTrue(e.message?.contains("Test exception") == true)
        }
    }

    @Test
    fun `generateQrCodeBitmap should use default size when not specified`() {
        // Given
        val qrCodeData = "JETZL_ITEM_test-123"
        val defaultSize = 512
        
        // Mock the QRCodeWriter and BitMatrix
        mockkConstructor(QRCodeWriter::class)
        val mockBitMatrix = mockk<com.google.zxing.common.BitMatrix>()
        
        every { mockBitMatrix.width } returns defaultSize
        every { mockBitMatrix.height } returns defaultSize
        every { mockBitMatrix[any(), any()] } returns false
        
        every { 
            anyConstructed<QRCodeWriter>().encode(
                qrCodeData,
                BarcodeFormat.QR_CODE,
                defaultSize,
                defaultSize,
                any<Map<EncodeHintType, Any>>()
            )
        } returns mockBitMatrix
        
        // When
        val result = qrCodeGenerator.generateQrCodeBitmap(qrCodeData)
        
        // Then
        assertNotNull(result)
        assertTrue(result is Bitmap)
    }

    @Test
    fun `multiple generateUniqueQrCodeData calls should return different values`() {
        // When
        val result1 = qrCodeGenerator.generateUniqueQrCodeData()
        val result2 = qrCodeGenerator.generateUniqueQrCodeData()
        
        // Then
        assertNotEquals(result1, result2)
        assertTrue(result1.startsWith("JETZL_ITEM_"))
        assertTrue(result2.startsWith("JETZL_ITEM_"))
    }

    private fun assertDoesNotThrow(block: () -> Unit) {
        try {
            block()
        } catch (e: Exception) {
            fail("Expected no exception, but got: ${e.message}")
        }
    }
}