package com.ml.mobilepos.util

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Integration utility that combines QR code scanning and management functionality
 */
@Singleton
class QrCodeIntegration @Inject constructor(
    private val qrCodeManager: QrCodeManager,
    private val qrCodeGenerator: QrCodeGenerator
) {

    /**
     * Processes a scanned QR code and extracts item information
     * @param scannedData The raw QR code data from scanner
     * @return QrCodeProcessResult containing the processing result
     */
    suspend fun processScannedQrCode(scannedData: String): QrCodeProcessResult {
        return try {
            // Validate if it's a valid Jetzl item QR code
            if (!qrCodeManager.isValidQrCode(scannedData)) {
                return QrCodeProcessResult.InvalidQrCode("QR code is not a valid Jetzl item code")
            }

            // Extract item ID from QR code
            val itemId = qrCodeManager.extractItemId(scannedData)
                ?: return QrCodeProcessResult.InvalidQrCode("Could not extract item ID from QR code")

            QrCodeProcessResult.Success(
                itemId = itemId,
                qrCodeData = scannedData
            )
        } catch (e: Exception) {
            QrCodeProcessResult.Error("Failed to process QR code: ${e.message}")
        }
    }

    /**
     * Validates if a QR code string is a valid Jetzl item QR code
     * @param qrCodeData The QR code data to validate
     * @return true if valid, false otherwise
     */
    fun isValidJetzlQrCode(qrCodeData: String): Boolean {
        return qrCodeManager.isValidQrCode(qrCodeData)
    }

    /**
     * Extracts item ID from a valid QR code
     * @param qrCodeData The QR code data
     * @return The item ID or null if invalid
     */
    fun extractItemIdFromQrCode(qrCodeData: String): String? {
        return qrCodeManager.extractItemId(qrCodeData)
    }

    /**
     * Generates a QR code for an item and stores it
     * @param itemId The item ID
     * @return QrCodeResult containing the generated QR code information
     */
    suspend fun generateQrCodeForItem(itemId: String): QrCodeResult {
        return qrCodeManager.generateAndStoreQrCode(itemId)
    }

    /**
     * Retrieves a stored QR code bitmap for an item
     * @param itemId The item ID
     * @return The QR code bitmap or null if not found
     */
    suspend fun getQrCodeBitmap(itemId: String) = qrCodeManager.getQrCodeBitmap(itemId)

    /**
     * Checks if a QR code exists for an item
     * @param itemId The item ID
     * @return true if QR code exists, false otherwise
     */
    suspend fun qrCodeExists(itemId: String) = qrCodeManager.qrCodeExists(itemId)
}

/**
 * Sealed class representing QR code processing results
 */
sealed class QrCodeProcessResult {
    data class Success(
        val itemId: String,
        val qrCodeData: String
    ) : QrCodeProcessResult()
    
    data class InvalidQrCode(val reason: String) : QrCodeProcessResult()
    data class Error(val message: String) : QrCodeProcessResult()
}

/**
 * Data class containing QR code scan information
 */
data class QrCodeScanInfo(
    val rawData: String,
    val itemId: String?,
    val isValid: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)