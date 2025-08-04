package com.ml.mobilepos.domain.usecase

import com.ml.mobilepos.data.database.entities.Item
import com.ml.mobilepos.domain.repository.ItemRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ScanQrCodeUseCase @Inject constructor(
    private val itemRepository: ItemRepository
) {
    
    sealed class Result {
        data class Success(val item: Item) : Result()
        object QrCodeNotRecognized : Result()
        data class Error(val message: String) : Result()
    }
    
    suspend operator fun invoke(qrCodeData: String): Result = withContext(Dispatchers.IO) {
        try {
            // Validate QR code data is not empty
            if (qrCodeData.isBlank()) {
                return@withContext Result.QrCodeNotRecognized
            }
            
            // Try to find item by QR code
            val item = itemRepository.getItemByQrCode(qrCodeData.trim())
            
            if (item != null) {
                Result.Success(item)
            } else {
                Result.QrCodeNotRecognized
            }
            
        } catch (e: Exception) {
            Result.Error("Failed to process QR code: ${e.message}")
        }
    }
    
    suspend fun validateQrCode(qrCodeData: String): Boolean {
        return try {
            if (qrCodeData.isBlank()) return false
            val item = itemRepository.getItemByQrCode(qrCodeData.trim())
            item != null
        } catch (e: Exception) {
            false
        }
    }
}