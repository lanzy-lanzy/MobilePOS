package com.ml.mobilepos.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.WriterException
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility class for generating QR codes for items using ZXing library
 */
@Singleton
class QrCodeGenerator @Inject constructor() {

    companion object {
        private const val QR_CODE_SIZE = 512
        private const val QR_CODE_PREFIX = "JETZL_ITEM_"
    }

    /**
     * Generates a unique QR code string for an item
     * @param itemId The unique identifier for the item
     * @return A unique QR code string
     */
    fun generateUniqueQrCodeData(itemId: String): String {
        return "$QR_CODE_PREFIX$itemId"
    }

    /**
     * Generates a unique QR code string using UUID
     * @return A unique QR code string
     */
    fun generateUniqueQrCodeData(): String {
        val uniqueId = UUID.randomUUID().toString()
        return "$QR_CODE_PREFIX$uniqueId"
    }

    /**
     * Creates a QR code bitmap from the given data
     * @param qrCodeData The data to encode in the QR code
     * @param size The size of the QR code bitmap (default: 512px)
     * @return Bitmap representation of the QR code
     * @throws QrCodeGenerationException if QR code generation fails
     */
    @Throws(QrCodeGenerationException::class)
    fun generateQrCodeBitmap(
        qrCodeData: String,
        size: Int = QR_CODE_SIZE
    ): Bitmap {
        try {
            val writer = QRCodeWriter()
            val hints = hashMapOf<EncodeHintType, Any>().apply {
                put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M)
                put(EncodeHintType.CHARACTER_SET, "UTF-8")
                put(EncodeHintType.MARGIN, 1)
            }

            val bitMatrix: BitMatrix = writer.encode(
                qrCodeData,
                BarcodeFormat.QR_CODE,
                size,
                size,
                hints
            )

            return createBitmapFromBitMatrix(bitMatrix)
        } catch (e: WriterException) {
            throw QrCodeGenerationException("Failed to generate QR code: ${e.message}", e)
        } catch (e: Exception) {
            throw QrCodeGenerationException("Unexpected error during QR code generation: ${e.message}", e)
        }
    }

    /**
     * Creates a bitmap from a BitMatrix
     * @param bitMatrix The BitMatrix to convert
     * @return Bitmap representation
     */
    private fun createBitmapFromBitMatrix(bitMatrix: BitMatrix): Bitmap {
        val width = bitMatrix.width
        val height = bitMatrix.height
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)

        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(
                    x, y,
                    if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
                )
            }
        }

        return bitmap
    }

    /**
     * Validates if a QR code data string is a valid Jetzl item QR code
     * @param qrCodeData The QR code data to validate
     * @return true if valid, false otherwise
     */
    fun isValidJetzlItemQrCode(qrCodeData: String): Boolean {
        return qrCodeData.startsWith(QR_CODE_PREFIX) && 
               qrCodeData.length > QR_CODE_PREFIX.length
    }

    /**
     * Extracts the item ID from a Jetzl QR code data string
     * @param qrCodeData The QR code data
     * @return The item ID or null if invalid
     */
    fun extractItemIdFromQrCode(qrCodeData: String): String? {
        return if (isValidJetzlItemQrCode(qrCodeData)) {
            qrCodeData.removePrefix(QR_CODE_PREFIX)
        } else {
            null
        }
    }
}

/**
 * Exception thrown when QR code generation fails
 */
class QrCodeGenerationException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)