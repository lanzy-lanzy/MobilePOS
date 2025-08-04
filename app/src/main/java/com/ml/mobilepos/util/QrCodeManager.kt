package com.ml.mobilepos.util

import android.graphics.Bitmap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager class that combines QR code generation and storage functionality
 */
@Singleton
class QrCodeManager @Inject constructor(
    private val qrCodeGenerator: QrCodeGenerator,
    private val qrCodeStorage: QrCodeStorage
) {

    /**
     * Generates and stores a QR code for an item
     * @param itemId The unique identifier for the item
     * @param size The size of the QR code bitmap (optional)
     * @return QrCodeResult containing the QR code data and file path
     * @throws QrCodeException if generation or storage fails
     */
    @Throws(QrCodeException::class)
    suspend fun generateAndStoreQrCode(
        itemId: String,
        size: Int = 512
    ): QrCodeResult {
        try {
            // Generate unique QR code data
            val qrCodeData = qrCodeGenerator.generateUniqueQrCodeData(itemId)
            
            // Generate bitmap
            val bitmap = qrCodeGenerator.generateQrCodeBitmap(qrCodeData, size)
            
            // Store bitmap
            val filePath = qrCodeStorage.saveQrCodeBitmap(itemId, bitmap)
            
            return QrCodeResult(
                qrCodeData = qrCodeData,
                bitmap = bitmap,
                filePath = filePath
            )
        } catch (e: QrCodeGenerationException) {
            throw QrCodeException("Failed to generate QR code for item $itemId", e)
        } catch (e: QrCodeStorageException) {
            throw QrCodeException("Failed to store QR code for item $itemId", e)
        }
    }

    /**
     * Retrieves a stored QR code bitmap for an item
     * @param itemId The unique identifier for the item
     * @return The QR code bitmap or null if not found
     * @throws QrCodeException if retrieval fails
     */
    @Throws(QrCodeException::class)
    suspend fun getQrCodeBitmap(itemId: String): Bitmap? {
        try {
            return qrCodeStorage.getQrCodeBitmap(itemId)
        } catch (e: QrCodeStorageException) {
            throw QrCodeException("Failed to retrieve QR code for item $itemId", e)
        }
    }

    /**
     * Checks if a QR code exists for the given item
     * @param itemId The unique identifier for the item
     * @return true if QR code exists, false otherwise
     */
    suspend fun qrCodeExists(itemId: String): Boolean {
        return qrCodeStorage.qrCodeBitmapExists(itemId)
    }

    /**
     * Deletes a QR code for an item
     * @param itemId The unique identifier for the item
     * @return true if deleted successfully, false if didn't exist
     * @throws QrCodeException if deletion fails
     */
    @Throws(QrCodeException::class)
    suspend fun deleteQrCode(itemId: String): Boolean {
        try {
            return qrCodeStorage.deleteQrCodeBitmap(itemId)
        } catch (e: QrCodeStorageException) {
            throw QrCodeException("Failed to delete QR code for item $itemId", e)
        }
    }

    /**
     * Validates if a QR code data string is valid for this system
     * @param qrCodeData The QR code data to validate
     * @return true if valid, false otherwise
     */
    fun isValidQrCode(qrCodeData: String): Boolean {
        return qrCodeGenerator.isValidJetzlItemQrCode(qrCodeData)
    }

    /**
     * Extracts item ID from QR code data
     * @param qrCodeData The QR code data
     * @return The item ID or null if invalid
     */
    fun extractItemId(qrCodeData: String): String? {
        return qrCodeGenerator.extractItemIdFromQrCode(qrCodeData)
    }

    /**
     * Gets the file path for a stored QR code
     * @param itemId The unique identifier for the item
     * @return The file path or null if not found
     */
    suspend fun getQrCodeFilePath(itemId: String): String? {
        return qrCodeStorage.getQrCodeFilePath(itemId)
    }

    /**
     * Regenerates a QR code for an existing item
     * @param itemId The unique identifier for the item
     * @param size The size of the QR code bitmap (optional)
     * @return QrCodeResult containing the new QR code data and file path
     * @throws QrCodeException if regeneration fails
     */
    @Throws(QrCodeException::class)
    suspend fun regenerateQrCode(
        itemId: String,
        size: Int = 512
    ): QrCodeResult {
        // Delete existing QR code if it exists
        if (qrCodeExists(itemId)) {
            deleteQrCode(itemId)
        }
        
        // Generate new QR code
        return generateAndStoreQrCode(itemId, size)
    }
}

/**
 * Data class representing the result of QR code generation
 */
data class QrCodeResult(
    val qrCodeData: String,
    val bitmap: Bitmap,
    val filePath: String
)

/**
 * General exception for QR code operations
 */
class QrCodeException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)