package com.ml.mobilepos.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class QrCodeStorageTest {

    private lateinit var qrCodeStorage: QrCodeStorage
    private val mockContext = mockk<Context>()
    private val mockFilesDir = mockk<File>()

    @Before
    fun setUp() {
        // Mock context and file system
        every { mockContext.filesDir } returns mockFilesDir
        every { mockFilesDir.absolutePath } returns "/mock/files"
        
        // Mock File constructor for QR code directory
        mockkConstructor(File::class)
        every { anyConstructed<File>().exists() } returns true
        every { anyConstructed<File>().mkdirs() } returns true
        
        qrCodeStorage = QrCodeStorage(mockContext)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `qrCodeBitmapExists should return true when file exists`() = runTest {
        // Given
        val itemId = "test-item-123"
        
        mockkConstructor(File::class)
        every { anyConstructed<File>().exists() } returns true
        
        // When
        val result = qrCodeStorage.qrCodeBitmapExists(itemId)
        
        // Then
        assertTrue(result)
    }

    @Test
    fun `qrCodeBitmapExists should return false when file does not exist`() = runTest {
        // Given
        val itemId = "test-item-123"
        
        mockkConstructor(File::class)
        every { anyConstructed<File>().exists() } returns false
        
        // When
        val result = qrCodeStorage.qrCodeBitmapExists(itemId)
        
        // Then
        assertFalse(result)
    }

    @Test
    fun `getQrCodeBitmap should return null when file does not exist`() = runTest {
        // Given
        val itemId = "test-item-123"
        
        mockkConstructor(File::class)
        every { anyConstructed<File>().exists() } returns false
        
        // When
        val result = qrCodeStorage.getQrCodeBitmap(itemId)
        
        // Then
        assertNull(result)
    }

    @Test
    fun `deleteQrCodeBitmap should delete file successfully`() = runTest {
        // Given
        val itemId = "test-item-123"
        
        mockkConstructor(File::class)
        every { anyConstructed<File>().exists() } returns true
        every { anyConstructed<File>().delete() } returns true
        
        // When
        val result = qrCodeStorage.deleteQrCodeBitmap(itemId)
        
        // Then
        assertTrue(result)
        verify { anyConstructed<File>().delete() }
    }

    @Test
    fun `deleteQrCodeBitmap should return false when file does not exist`() = runTest {
        // Given
        val itemId = "test-item-123"
        
        mockkConstructor(File::class)
        every { anyConstructed<File>().exists() } returns false
        
        // When
        val result = qrCodeStorage.deleteQrCodeBitmap(itemId)
        
        // Then
        assertFalse(result)
        verify(exactly = 0) { anyConstructed<File>().delete() }
    }

    @Test
    fun `getQrCodeFilePath should return path when file exists`() = runTest {
        // Given
        val itemId = "test-item-123"
        val expectedPath = "/mock/files/qr_codes/qr_test-item-123.png"
        
        mockkConstructor(File::class)
        every { anyConstructed<File>().exists() } returns true
        every { anyConstructed<File>().absolutePath } returns expectedPath
        
        // When
        val result = qrCodeStorage.getQrCodeFilePath(itemId)
        
        // Then
        assertEquals(expectedPath, result)
    }

    @Test
    fun `getQrCodeFilePath should return null when file does not exist`() = runTest {
        // Given
        val itemId = "test-item-123"
        
        mockkConstructor(File::class)
        every { anyConstructed<File>().exists() } returns false
        
        // When
        val result = qrCodeStorage.getQrCodeFilePath(itemId)
        
        // Then
        assertNull(result)
    }
}