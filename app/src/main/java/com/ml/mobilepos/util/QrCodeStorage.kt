package com.ml.mobilepos.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility class for storing and retrieving QR code bitmaps locally
 */
@Singleton
class QrCodeStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private const val QR_CODE_DIRECTORY = "qr_codes"
        private const val QR_CODE_FILE_EXTENSION = ".png"
        private const val BITMAP_QUALITY = 90
    }

    private val qrCodeDirectory: File by lazy {
        File(context.filesDir, QR_CODE_DIRECTORY).apply {
            if (!exists()) {
                mkdirs()
            }
        }
    }

    /**
     * Saves a QR code bitmap to local storage
     * @param itemId The unique identifier for the item
     * @param bitmap The QR code bitmap to save
     * @return The file path where the bitmap was saved
     * @throws QrCodeStorageException if saving fails
     */
    @Throws(QrCodeStorageException::class)
    suspend fun saveQrCodeBitmap(itemId: String, bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        try {
            val fileName = generateFileName(itemId)
            val file = File(qrCodeDirectory, fileName)
            
            FileOutputStream(file).use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, BITMAP_QUALITY, outputStream)
            }
            
            file.absolutePath
        } catch (e: IOException) {
            throw QrCodeStorageException("Failed to save QR code bitmap for item $itemId: ${e.message}", e)
        } catch (e: Exception) {
            throw QrCodeStorageException("Unexpected error saving QR code bitmap: ${e.message}", e)
        }
    }

    /**
     * Retrieves a QR code bitmap from local storage
     * @param itemId The unique identifier for the item
     * @return The QR code bitmap or null if not found
     * @throws QrCodeStorageException if loading fails
     */
    @Throws(QrCodeStorageException::class)
    suspend fun getQrCodeBitmap(itemId: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val fileName = generateFileName(itemId)
            val file = File(qrCodeDirectory, fileName)
            
            if (!file.exists()) {
                return@withContext null
            }
            
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (e: Exception) {
            throw QrCodeStorageException("Failed to load QR code bitmap for item $itemId: ${e.message}", e)
        }
    }

    /**
     * Checks if a QR code bitmap exists for the given item
     * @param itemId The unique identifier for the item
     * @return true if the bitmap exists, false otherwise
     */
    suspend fun qrCodeBitmapExists(itemId: String): Boolean = withContext(Dispatchers.IO) {
        val fileName = generateFileName(itemId)
        val file = File(qrCodeDirectory, fileName)
        file.exists()
    }

    /**
     * Deletes a QR code bitmap from local storage
     * @param itemId The unique identifier for the item
     * @return true if deleted successfully, false if file didn't exist
     * @throws QrCodeStorageException if deletion fails
     */
    @Throws(QrCodeStorageException::class)
    suspend fun deleteQrCodeBitmap(itemId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val fileName = generateFileName(itemId)
            val file = File(qrCodeDirectory, fileName)
            
            if (!file.exists()) {
                return@withContext false
            }
            
            file.delete()
        } catch (e: Exception) {
            throw QrCodeStorageException("Failed to delete QR code bitmap for item $itemId: ${e.message}", e)
        }
    }

    /**
     * Gets the file path for a QR code bitmap
     * @param itemId The unique identifier for the item
     * @return The file path or null if the file doesn't exist
     */
    suspend fun getQrCodeFilePath(itemId: String): String? = withContext(Dispatchers.IO) {
        val fileName = generateFileName(itemId)
        val file = File(qrCodeDirectory, fileName)
        
        if (file.exists()) {
            file.absolutePath
        } else {
            null
        }
    }

    /**
     * Clears all QR code bitmaps from storage
     * @throws QrCodeStorageException if clearing fails
     */
    @Throws(QrCodeStorageException::class)
    suspend fun clearAllQrCodes(): Unit = withContext(Dispatchers.IO) {
        try {
            qrCodeDirectory.listFiles()?.forEach { file ->
                if (file.isFile && file.name.endsWith(QR_CODE_FILE_EXTENSION)) {
                    file.delete()
                }
            }
        } catch (e: Exception) {
            throw QrCodeStorageException("Failed to clear QR code storage: ${e.message}", e)
        }
    }

    /**
     * Gets the total number of stored QR code bitmaps
     * @return The count of stored QR codes
     */
    suspend fun getStoredQrCodeCount(): Int = withContext(Dispatchers.IO) {
        qrCodeDirectory.listFiles()?.count { file ->
            file.isFile && file.name.endsWith(QR_CODE_FILE_EXTENSION)
        } ?: 0
    }

    /**
     * Generates a filename for the QR code bitmap
     * @param itemId The item identifier
     * @return The filename
     */
    private fun generateFileName(itemId: String): String {
        return "qr_$itemId$QR_CODE_FILE_EXTENSION"
    }
}

/**
 * Exception thrown when QR code storage operations fail
 */
class QrCodeStorageException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)