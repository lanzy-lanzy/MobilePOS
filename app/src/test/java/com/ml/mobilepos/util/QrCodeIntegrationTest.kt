package com.ml.mobilepos.util

import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class QrCodeIntegrationTest {

    private lateinit var qrCodeIntegration: QrCodeIntegration
    private val mockQrCodeManager = mockk<QrCodeManager>()
    private val mockQrCodeGenerator = mockk<QrCodeGenerator>()

    @Before
    fun setUp() {
        qrCodeIntegration = QrCodeIntegration(mockQrCodeManager, mockQrCodeGenerator)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `processScannedQrCode should return success for valid QR code`() = runTest {
        // Given
        val scannedData = "JETZL_ITEM_test-123"
        val itemId = "test-123"

        every { mockQrCodeManager.isValidQrCode(scannedData) } returns true
        every { mockQrCodeManager.extractItemId(scannedData) } returns itemId

        // When
        val result = qrCodeIntegration.processScannedQrCode(scannedData)

        // Then
        assertTrue(result is QrCodeProcessResult.Success)
        val successResult = result as QrCodeProcessResult.Success
        assertEquals(itemId, successResult.itemId)
        assertEquals(scannedData, successResult.qrCodeData)

        verify { mockQrCodeManager.isValidQrCode(scannedData) }
        verify { mockQrCodeManager.extractItemId(scannedData) }
    }

    @Test
    fun `processScannedQrCode should return invalid for non-Jetzl QR code`() = runTest {
        // Given
        val scannedData = "INVALID_QR_CODE_DATA"

        every { mockQrCodeManager.isValidQrCode(scannedData) } returns false

        // When
        val result = qrCodeIntegration.processScannedQrCode(scannedData)

        // Then
        assertTrue(result is QrCodeProcessResult.InvalidQrCode)
        val invalidResult = result as QrCodeProcessResult.InvalidQrCode
        assertEquals("QR code is not a valid Jetzl item code", invalidResult.reason)

        verify { mockQrCodeManager.isValidQrCode(scannedData) }
        verify(exactly = 0) { mockQrCodeManager.extractItemId(any()) }
    }

    @Test
    fun `processScannedQrCode should return invalid when item ID extraction fails`() = runTest {
        // Given
        val scannedData = "JETZL_ITEM_"

        every { mockQrCodeManager.isValidQrCode(scannedData) } returns true
        every { mockQrCodeManager.extractItemId(scannedData) } returns null

        // When
        val result = qrCodeIntegration.processScannedQrCode(scannedData)

        // Then
        assertTrue(result is QrCodeProcessResult.InvalidQrCode)
        val invalidResult = result as QrCodeProcessResult.InvalidQrCode
        assertEquals("Could not extract item ID from QR code", invalidResult.reason)

        verify { mockQrCodeManager.isValidQrCode(scannedData) }
        verify { mockQrCodeManager.extractItemId(scannedData) }
    }

    @Test
    fun `processScannedQrCode should return error when exception occurs`() = runTest {
        // Given
        val scannedData = "JETZL_ITEM_test-123"

        every { mockQrCodeManager.isValidQrCode(scannedData) } throws RuntimeException("Test exception")

        // When
        val result = qrCodeIntegration.processScannedQrCode(scannedData)

        // Then
        assertTrue(result is QrCodeProcessResult.Error)
        val errorResult = result as QrCodeProcessResult.Error
        assertTrue(errorResult.message.contains("Test exception"))
    }

    @Test
    fun `isValidJetzlQrCode should delegate to manager`() {
        // Given
        val qrCodeData = "JETZL_ITEM_test-123"

        every { mockQrCodeManager.isValidQrCode(qrCodeData) } returns true

        // When
        val result = qrCodeIntegration.isValidJetzlQrCode(qrCodeData)

        // Then
        assertTrue(result)
        verify { mockQrCodeManager.isValidQrCode(qrCodeData) }
    }

    @Test
    fun `extractItemIdFromQrCode should delegate to manager`() {
        // Given
        val qrCodeData = "JETZL_ITEM_test-123"
        val expectedItemId = "test-123"

        every { mockQrCodeManager.extractItemId(qrCodeData) } returns expectedItemId

        // When
        val result = qrCodeIntegration.extractItemIdFromQrCode(qrCodeData)

        // Then
        assertEquals(expectedItemId, result)
        verify { mockQrCodeManager.extractItemId(qrCodeData) }
    }

    @Test
    fun `generateQrCodeForItem should delegate to manager`() = runTest {
        // Given
        val itemId = "test-123"
        val mockQrCodeResult = mockk<QrCodeResult>()

        coEvery { mockQrCodeManager.generateAndStoreQrCode(itemId) } returns mockQrCodeResult

        // When
        val result = qrCodeIntegration.generateQrCodeForItem(itemId)

        // Then
        assertEquals(mockQrCodeResult, result)
        coVerify { mockQrCodeManager.generateAndStoreQrCode(itemId) }
    }

    @Test
    fun `getQrCodeBitmap should delegate to manager`() = runTest {
        // Given
        val itemId = "test-123"
        val mockBitmap = mockk<android.graphics.Bitmap>()

        coEvery { mockQrCodeManager.getQrCodeBitmap(itemId) } returns mockBitmap

        // When
        val result = qrCodeIntegration.getQrCodeBitmap(itemId)

        // Then
        assertEquals(mockBitmap, result)
        coVerify { mockQrCodeManager.getQrCodeBitmap(itemId) }
    }

    @Test
    fun `qrCodeExists should delegate to manager`() = runTest {
        // Given
        val itemId = "test-123"

        coEvery { mockQrCodeManager.qrCodeExists(itemId) } returns true

        // When
        val result = qrCodeIntegration.qrCodeExists(itemId)

        // Then
        assertTrue(result)
        coVerify { mockQrCodeManager.qrCodeExists(itemId) }
    }
}